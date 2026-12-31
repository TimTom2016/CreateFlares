package com.timtom2016.create_flares.content;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint.Mode;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;

public class MechanicalRetrieverItem extends BlockItem {
    public MechanicalRetrieverItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (context.isSecondaryUseActive() || RetrieverStorage.findPoint(level, pos) == null)
            return InteractionResult.PASS;

        CompoundTag tag = new CompoundTag();
        tag.put("Storage", NbtUtils.writeBlockPos(pos));
        BlockItem.setBlockEntityData(stack, CreateFlares.MECHANICAL_RETRIEVER_BE.get(), tag);
        if (!level.isClientSide && context.getPlayer() != null)
            CreateLang.translate(Mode.DEPOSIT.getTranslationKey(), CreateLang.blockName(level.getBlockState(pos)).style(ChatFormatting.WHITE))
                    .color(Mode.DEPOSIT.getColor())
                    .sendStatus(context.getPlayer());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        BlockPos storage = getStorage(stack);
        if (storage != null && !storage.closerThan(context.getClickedPos(), MechanicalRetrieverBlockEntity.STORAGE_RANGE)) {
            stack.remove(DataComponents.BLOCK_ENTITY_DATA);
            showMessage(context.getLevel(), context.getPlayer(), "create_flares.mechanical_retriever.target_too_far");
        }
        return super.place(context);
    }

    static @Nullable BlockPos getStorage(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
        return NbtUtils.readBlockPos(tag, "Storage").orElse(null);
    }

    private static void showMessage(Level level, @Nullable Player player, String key) {
        if (!level.isClientSide && player != null)
            player.displayClientMessage(Component.translatable(key), true);
    }
}
