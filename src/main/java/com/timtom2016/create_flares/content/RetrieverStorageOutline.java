package com.timtom2016.create_flares.content;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint.Mode;
import com.timtom2016.create_flares.CreateFlares;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RetrieverStorageOutline {
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null)
            return;
        BlockPos storage = getShownStorage(mc);
        if (storage == null || RetrieverStorage.findPoint(mc.level, storage) == null)
            return;
        VoxelShape shape = mc.level.getBlockState(storage).getShape(mc.level, storage);
        if (shape.isEmpty())
            return;
        Outliner.getInstance().showAABB("retriever_storage", shape.bounds().move(storage))
                .colored(Mode.DEPOSIT.getColor())
                .lineWidth(1 / 16f);
    }

    private static @Nullable BlockPos getShownStorage(Minecraft mc) {
        ItemStack held = mc.player.getMainHandItem();
        if (held.is(CreateFlares.MECHANICAL_RETRIEVER.asItem()))
            return MechanicalRetrieverItem.getStorage(held);
        if (AllItems.WRENCH.isIn(held) && mc.hitResult instanceof BlockHitResult hit
                && mc.level.getBlockEntity(hit.getBlockPos()) instanceof MechanicalRetrieverBlockEntity retriever)
            return retriever.getStorage().getPos();
        return null;
    }
}
