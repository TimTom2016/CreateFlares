package com.timtom2016.create_flares;

import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

public class GoggleHelper {
    public static void addItems(List<Component> tooltip, IItemHandler items) {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            CreateLang.itemName(stack)
                    .style(ChatFormatting.GRAY)
                    .add(CreateLang.text(" x" + stack.getCount()).style(ChatFormatting.GREEN))
                    .forGoggles(tooltip, 1);
        }
    }
}
