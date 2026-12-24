package com.timtom2016.create_flares.content;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.function.Consumer;

public class VoidItemHandler implements IItemHandler {
    private final Consumer<ItemStack> onVoided;

    public VoidItemHandler(Consumer<ItemStack> onVoided) {
        this.onVoided = onVoided;

    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStack.EMPTY; // always looks empty
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!simulate && !stack.isEmpty())
            onVoided.accept(stack);
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }
}
