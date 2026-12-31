package com.timtom2016.create_flares.content;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.item.ItemHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.ForwardingItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MechanicalRetrieverBlockEntity extends KineticBlockEntity implements Clearable {
    private static final int RANGE = 5;
    private static final double GROUP_RADIUS = 3.5;
    private static final double SUCK_SPEED = 0.35;
    private static final int EXPIRING_TIME = 200;
    static final double STORAGE_RANGE = 5;
    private static final int THROW_TIME = 8;
    private static final int SEARCH_INTERVAL = 10;

    private enum Phase {
        IDLE, MOVE_TO_ITEM, SUCKUP_ITEM, RETURN_TO_ITEM_STORAGE
    }

    private final ItemStackHandler inventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler readOnlyItems = new ForwardingItemHandler(inventory) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };

    private final RetrieverArm arm = new RetrieverArm(worldPosition);
    private final RetrieverStorage storage = new RetrieverStorage(this);
    private FilteringBehaviour filtering;
    private ScrollOptionBehaviour<PickupMode> pickupMode;

    private Phase phase = Phase.IDLE;
    private int searchCooldown;
    private final List<SuckedItem> suckedItems = new ArrayList<>();
    private int thrownSlot = -1;
    private int flightTime;

    public MechanicalRetrieverBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        filtering = new FilteringBehaviour(this, new SideSlot(4));
        pickupMode = new ScrollOptionBehaviour<>(PickupMode.class,
                Component.translatable("create_flares.mechanical_retriever.pickup"), this, new SideSlot(12));
        behaviours.add(filtering);
        behaviours.add(pickupMode);
    }

    @Override
    public void tick() {
        super.tick();
        if (getSpeed() == 0)
            return;
        flightTime++;
        if (level.isClientSide)
            spawnWind();
        else
            tickPhase();
        arm.tick(getSpeed());
    }

    private void tickPhase() {
        switch (phase) {
            case IDLE -> waitForWork();
            case MOVE_TO_ITEM -> moveToItems();
            case SUCKUP_ITEM -> suckUpItems();
            case RETURN_TO_ITEM_STORAGE -> throwItems();
        }
    }

    private void waitForWork() {
        if (--searchCooldown > 0)
            return;
        searchCooldown = SEARCH_INTERVAL;
        startNextJob();
    }

    private void moveToItems() {
        if (!arm.isAboveTarget())
            return;
        List<ItemEntity> group = findGroup();
        if (group.isEmpty()) {
            setPhase(Phase.IDLE, null);
            return;
        }
        Vec3 center = getCenter(group);
        if (center.distanceToSqr(arm.getTarget()) > 0.25 * 0.25) {
            setPhase(Phase.MOVE_TO_ITEM, center);
            return;
        }
        group.forEach(this::collect);
        flightTime = 0;
        setPhase(Phase.SUCKUP_ITEM, arm.getTarget());
    }

    private void suckUpItems() {
        if (suckedItems.stream().anyMatch(item -> getSuckProgress(item, 0) < 1))
            return;
        suckedItems.clear();
        startNextJob();
    }

    private void throwItems() {
        if (!arm.isAboveTarget())
            return;
        if (thrownSlot != -1) {
            if (flightTime < THROW_TIME)
                return;
            store(thrownSlot);
        }
        thrownSlot = findSlotToStore();
        flightTime = 0;
        if (thrownSlot == -1)
            startNextJob();
        else
            notifyUpdate();
    }

    private void startNextJob() {
        if (findSlotToStore() != -1) {
            setPhase(Phase.RETURN_TO_ITEM_STORAGE, storage.getTarget());
            return;
        }
        List<ItemEntity> group = findGroup();
        if (!group.isEmpty())
            setPhase(Phase.MOVE_TO_ITEM, getCenter(group));
        else if (phase != Phase.IDLE)
            setPhase(Phase.IDLE, null);
    }

    private void setPhase(Phase phase, @Nullable Vec3 target) {
        this.phase = phase;
        arm.aimAt(target);
        notifyUpdate();
    }

    private int findSlotToStore() {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && storage.insert(stack, true).getCount() < stack.getCount())
                return slot;
        }
        return -1;
    }

    private void store(int slot) {
        inventory.setStackInSlot(slot, storage.insert(inventory.getStackInSlot(slot), false));
    }

    private void collect(ItemEntity item) {
        ItemStack stack = item.getItem();
        ItemStack rest = ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), false);
        if (rest.getCount() == stack.getCount())
            return;
        suckedItems.add(new SuckedItem(stack.copyWithCount(stack.getCount() - rest.getCount()), item.position()));
        if (rest.isEmpty())
            item.discard();
        else
            item.setItem(rest);
    }

    private List<ItemEntity> findGroup() {
        AABB area = new AABB(worldPosition).inflate(RANGE, 0, RANGE)
                .expandTowards(0, RANGE, 0)
                .expandTowards(0, -1, 0);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, area, this::shouldPickUp);
        if (items.isEmpty())
            return items;
        ItemEntity oldest = Collections.min(items, Comparator.comparingInt(MechanicalRetrieverBlockEntity::getTicksLeft));
        items.removeIf(item -> item.distanceToSqr(oldest) > GROUP_RADIUS * GROUP_RADIUS);
        return items;
    }

    private boolean shouldPickUp(ItemEntity item) {
        if (pickupMode.get() == PickupMode.EXPIRING && getTicksLeft(item) > EXPIRING_TIME)
            return false;
        return filtering.test(item.getItem()) && hasRoomFor(item.getItem());
    }

    private boolean hasRoomFor(ItemStack stack) {
        return ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), true).getCount() < stack.getCount();
    }

    private static int getTicksLeft(ItemEntity item) {
        if (item.getAge() == -32768)
            return Integer.MAX_VALUE;
        return item.lifespan - item.getAge();
    }

    private static Vec3 getCenter(List<ItemEntity> items) {
        Vec3 sum = Vec3.ZERO;
        for (ItemEntity item : items)
            sum = sum.add(item.position());
        return sum.scale(1.0 / items.size());
    }

    public IItemHandler getInventory() {
        return readOnlyItems;
    }

    RetrieverArm getArm() {
        return arm;
    }

    RetrieverStorage getStorage() {
        return storage;
    }

    List<SuckedItem> getSuckedItems() {
        return suckedItems;
    }

    double getSuckProgress(SuckedItem item, float partialTicks) {
        double distance = item.start().distanceTo(arm.getNozzle(partialTicks));
        return Math.min((flightTime + partialTicks) * SUCK_SPEED / distance, 1);
    }

    Vec3 getSuckedItemPosition(SuckedItem item, float partialTicks) {
        return item.start().lerp(arm.getNozzle(partialTicks), getSuckProgress(item, partialTicks));
    }

    ItemStack getThrownItem() {
        return thrownSlot == -1 || arm.getTarget() == null ? ItemStack.EMPTY : inventory.getStackInSlot(thrownSlot);
    }

    Vec3 getThrownItemPosition(float partialTicks) {
        return arm.getNozzle(partialTicks).lerp(arm.getTarget(), Math.min((flightTime + partialTicks) / THROW_TIME, 1));
    }

    private void spawnWind() {
        if (suckedItems.isEmpty())
            return;
        Vec3 nozzle = arm.getNozzle(1);
        Vec3 start = VecHelper.offsetRandomly(nozzle.subtract(0, 1, 0), level.random, 1);
        Vec3 motion = nozzle.subtract(start).scale(0.1);
        level.addParticle(ParticleTypes.POOF, start.x, start.y, start.z, motion.x, motion.y, motion.z);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(STORAGE_RANGE);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
        if (storage.getPos() != null)
            tag.put("Storage", NbtUtils.writeBlockPos(storage.getPos()));
        if (!clientPacket)
            return;
        if (arm.getTarget() != null)
            tag.put("Target", VecHelper.writeNBT(arm.getTarget()));
        ListTag sucked = new ListTag();
        for (SuckedItem item : suckedItems)
            sucked.add(item.write(registries));
        tag.put("SuckedItems", sucked);
        tag.putInt("ThrownSlot", thrownSlot);
        tag.putInt("FlightTime", flightTime);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        storage.setPos(NbtUtils.readBlockPos(tag, "Storage").orElse(null));
        if (!clientPacket)
            return;
        arm.aimAt(tag.contains("Target") ? VecHelper.readNBT(tag.getList("Target", Tag.TAG_DOUBLE)) : null);
        suckedItems.clear();
        for (Tag item : tag.getList("SuckedItems", Tag.TAG_COMPOUND))
            suckedItems.add(SuckedItem.read((CompoundTag) item, registries));
        thrownSlot = tag.getInt("ThrownSlot");
        flightTime = tag.getInt("FlightTime");
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inventory);
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
    }

    record SuckedItem(ItemStack stack, Vec3 start) {
        private CompoundTag write(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.put("Stack", stack.save(registries));
            tag.put("Start", VecHelper.writeNBT(start));
            return tag;
        }

        private static SuckedItem read(CompoundTag tag, HolderLookup.Provider registries) {
            return new SuckedItem(ItemStack.parseOptional(registries, tag.getCompound("Stack")),
                    VecHelper.readNBT(tag.getList("Start", Tag.TAG_DOUBLE)));
        }
    }

    public enum PickupMode implements INamedIconOptions {
        ALL(AllIcons.I_WHITELIST_OR),
        EXPIRING(AllIcons.I_ACTIVE);

        private final AllIcons icon;

        PickupMode(AllIcons icon) {
            this.icon = icon;
        }

        @Override
        public AllIcons getIcon() {
            return icon;
        }

        @Override
        public String getTranslationKey() {
            return "create_flares.mechanical_retriever.pickup." + name().toLowerCase(Locale.ROOT);
        }
    }

    private static class SideSlot extends ValueBoxTransform.Sided {
        private final double x;

        SideSlot(double x) {
            this.x = x;
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(x, 3, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction.getAxis().isHorizontal();
        }
    }
}
