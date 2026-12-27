package com.timtom2016.create_flares.content;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.GoggleHelper;
import net.createmod.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ResidueTrayBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final ItemStackHandler items = new ItemStackHandler(1) {

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            updateAshLevel();
            notifyUpdate();
        }
    };

    private void updateAshLevel() {
        if (level == null || level.isClientSide)
            return;
        int ash = Mth.ceil(items.getStackInSlot(0).getCount() * 3 / 64f);
        if (getBlockState().getValue(ResidueTrayBlock.ASH) != ash)
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(ResidueTrayBlock.ASH, ash));
    }

    public boolean hasItems() {
        return !items.getStackInSlot(0).isEmpty();
    }

    public ItemStack takeItem() {
        ItemStack stack = items.getStackInSlot(0);
        items.setStackInSlot(0, ItemStack.EMPTY);
        return stack;
    }

    public IItemHandler getItemHandler() {
        return items;
    }

    public ResidueTrayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void addBurnedItems(int amount) {
        assert level != null;
        int total = amount * Config.RESIDUE_CHANCE.get();
        int residue = total / 100;
        if (level.random.nextInt(100) < total % 100)
            residue++;

        ItemStack ash = CreateFlares.ASH.asStack();
        int stored = items.getStackInSlot(0).getCount();
        int count = Math.min(stored + residue, ash.getMaxStackSize());
        if (count > stored) {
            items.setStackInSlot(0, ash.copyWithCount(count));
            spawnFallingAsh();
        }
    }

    private void spawnFallingAsh() {
        if (!(level instanceof ServerLevel serverLevel))
            return;
        for (Block dust : List.of(Blocks.GRAY_CONCRETE_POWDER, Blocks.BLACK_CONCRETE_POWDER))
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, dust.defaultBlockState()),
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5,
                    4, 0.15, 0.05, 0.15, 0);
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, items);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        ItemStack ash = items.getStackInSlot(0);
        if (ash.isEmpty())
            return false;

        GoggleHelper.addItems(tooltip, items);
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Items", items.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        items.deserializeNBT(registries, tag.getCompound("Items"));
    }


    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }
}
