package com.timtom2016.create_flares.content;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.GoggleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.ForwardingItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class SootCollectorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            notifyUpdate();
        }
    };

    // I need to expose an item capability so jade shows what items are inside the block, but I don't want other blocks to be able to extract items, so the solution is a readOnlyHandler
    private final IItemHandler readOnlyItems = new ForwardingItemHandler(items) {
        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };

    public boolean hasItems() {
        return !items.getStackInSlot(0).isEmpty();
    }

    public ItemStack takeItem() {
        ItemStack stack = items.getStackInSlot(0);
        items.setStackInSlot(0, ItemStack.EMPTY);
        return stack;
    }

    public void addSoot(int amount) {
        assert level != null;
        int total = amount * Config.SOOT_RESIDUE_CHANCE.get();
        int residue = total / 100_000;
        if (level.random.nextInt(100_000) < total % 100_000)
            residue++;

        ItemStack soot = CreateFlares.SOOT.asStack();
        int stored = items.getStackInSlot(0).getCount();
        int count = Math.min(stored + residue, soot.getMaxStackSize());
        if (count > stored)
            items.setStackInSlot(0, soot.copyWithCount(count));
    }


    public IItemHandler getItemHandler() {
        return items;
    }

    public IItemHandler getReadOnlyItems() {
        return readOnlyItems;
    }

    public SootCollectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, items);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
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
