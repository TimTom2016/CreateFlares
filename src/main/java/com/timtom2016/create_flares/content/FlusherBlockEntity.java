package com.timtom2016.create_flares.content;

import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.gui.AllIcons;
import com.timtom2016.create_flares.AdvancementHelper;
import com.timtom2016.create_flares.CreateFlares;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FlusherBlockEntity extends SmartBlockEntity {

    private static final float POP_CHANCE = 0.25f;
    private final Map<Direction, VoidItemHandler> voidHandlers = new EnumMap<>(Direction.class);

    static final int FALL_TIME = 8;
    static final int BURN_TIME = 36;
    private static final int MAX_SHOWN = 8;

    private record ItemToShow(ItemStack stack, Direction from) {
    }

    private final List<ItemToShow> itemsToShow = new ArrayList<>();
    final List<BurningItem> burningItems = new ArrayList<>();
    private int nextSpot;
    private ScrollOptionBehaviour<AnimationMode> animation;

    public enum AnimationMode implements INamedIconOptions {
        ON(AllIcons.I_PLAY),
        OFF(AllIcons.I_STOP);

        private final AllIcons icon;

        AnimationMode(AllIcons icon) {
            this.icon = icon;
        }

        @Override
        public AllIcons getIcon() {
            return icon;
        }

        @Override
        public String getTranslationKey() {
            return "create_flares.flusher.animation." + name().toLowerCase(Locale.ROOT);
        }
    }

    static class BurningItem {
        final ItemStack stack;
        final Direction from;
        final double x, z;
        final float angle;
        int age;

        BurningItem(ItemStack stack, Direction from, int spot, RandomSource random) {
            this.stack = stack;
            this.from = from;
            double direction = spot * 2.4;
            x = 0.5 + Math.cos(direction) * 0.12;
            z = 0.5 + Math.sin(direction) * 0.12;
            angle = random.nextFloat() * 360;
        }
    }

    public FlusherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this).allowingBeltFunnels()
                .onlyInsertWhen(movement -> movement.getAxis().isVertical() || isOpenSide(movement))
                .setInsertionHandler(this::insertFromBelt));

        animation = new ScrollOptionBehaviour<>(AnimationMode.class,
                Component.translatable("create_flares.flusher.animation"), this,
                new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal() && !isOpenSide(side)));
        behaviours.add(animation);
    }

    private ItemStack insertFromBelt(TransportedItemStack item, Direction movement, boolean simulate) {
        Direction from = movement.getAxis().isVertical() ? Direction.UP : movement.getOpposite();
        VoidItemHandler handler = getVoidHandler(from);
        return handler == null ? item.stack : handler.insertItem(0, item.stack, simulate);
    }

    @Nullable
    public VoidItemHandler getVoidHandler(@Nullable Direction side) {
        Direction from = side == null ? Direction.UP : side;
        if (from != Direction.UP && !isOpenSide(from))
            return null;
        return voidHandlers.computeIfAbsent(from, s -> new VoidItemHandler(stack -> onItemVoided(stack, s)));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        tag.put("Burning", NBTHelper.writeCompoundList(itemsToShow, item -> {
            CompoundTag itemTag = new CompoundTag();
            itemTag.put("Item", item.stack.saveOptional(registries));
            itemTag.putInt("From", item.from.get3DDataValue());
            return itemTag;
        }));
        itemsToShow.clear();
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        NBTHelper.iterateCompoundList(tag.getList("Burning", Tag.TAG_COMPOUND), item -> {
            showBurning(ItemStack.parseOptional(registries, item.getCompound("Item")), Direction.from3DDataValue(item.getInt("From")));
        });
    }

    private void showBurning(ItemStack stack, Direction from) {
        if (burningItems.size() < MAX_SHOWN)
            burningItems.add(new BurningItem(stack, from, nextSpot++, RandomSource.create()));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        burningItems.forEach(this::spawnBurnParticles);
        burningItems.removeIf(item -> ++item.age >= BURN_TIME);
    }

    private void spawnBurnParticles(BurningItem item) {
        RandomSource random = level.random;
        double x = worldPosition.getX() + item.x;
        double y = worldPosition.getY() + FlusherBlock.LAVA_HEIGHT + 0.05;
        double z = worldPosition.getZ() + item.z;

        if (item.age == FALL_TIME) {
            for (int i = 0; i < 2; i++) {
                level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
            }
        }
        if (item.age > FALL_TIME && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, x + (random.nextDouble() - 0.5) * 0.25, y,
                    z + (random.nextDouble() - 0.5) * 0.25, 0, 0.01, 0);
        }
        if (item.age == BURN_TIME - 1) {
            for (int i = 0; i < 3; i++)
                level.addParticle(ParticleTypes.SMOKE, x + (random.nextDouble() - 0.5) * 0.15, y,
                        z + (random.nextDouble() - 0.5) * 0.15, 0, 0.03, 0);
        }
    }

    private boolean isOpenSide(Direction side) {
        return side.getAxis() == getBlockState().getValue(FlusherBlock.AXIS);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void setBlockState(@NotNull BlockState state) {
        super.setBlockState(state);
        invalidateCapabilities();
    }

    private void onItemVoided(ItemStack stack, Direction from) {
        if (isVirtual())
            showBurning(stack.copyWithCount(1), from);
        if (!(level instanceof ServerLevel serverLevel))
            return;
        AdvancementHelper.forNearbyPlayers(level, worldPosition, player -> CreateFlares.ITEM_FLUSHED.get().trigger(player, stack));

        if (level.getBlockEntity(getBlockPos().below()) instanceof ResidueTrayBlockEntity tray) {
            tray.addBurnedItems(stack.getCount());
        }
        if (animation.get() == AnimationMode.ON && itemsToShow.size() < MAX_SHOWN) {
            itemsToShow.add(new ItemToShow(stack.copyWithCount(1), from));
            sendData();
        }

        RandomSource random = serverLevel.random;
        if (random.nextFloat() >= POP_CHANCE)
            return;

        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + FlusherBlock.LAVA_HEIGHT;
        double z = worldPosition.getZ() + 0.5;
        serverLevel.playSound(null, x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS,
                0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f);
    }
}
