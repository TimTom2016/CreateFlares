package com.timtom2016.create_flares.content;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;
import com.timtom2016.create_flares.CreateFlaresPartialModels;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;

public class MechanicalRetrieverRenderer extends KineticBlockEntityRenderer<MechanicalRetrieverBlockEntity> {
    public MechanicalRetrieverRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MechanicalRetrieverBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        for (var item : be.getSuckedItems())
            if (be.getSuckProgress(item, partialTicks) < 1)
                renderItem(be, item.stack(), be.getSuckedItemPosition(item, partialTicks), ms, buffer, light, overlay);
        if (!be.getThrownItem().isEmpty())
            renderItem(be, be.getThrownItem(), be.getThrownItemPosition(partialTicks), ms, buffer, light, overlay);

        BlockState state = be.getBlockState();
        ArmAngles angles = be.getArm().getAngles(partialTicks);
        VertexConsumer solid = buffer.getBuffer(RenderType.solid());
        renderRotatingBuffer(be, CachedBuffers.partial(AllPartialModels.ARM_COG, state), ms, solid, light);

        ms.pushPose();
        var msr = TransformStack.of(ms);
        msr.center();
        ArmRenderer.transformBase(msr, angles.base());
        render(AllPartialModels.ARM_BASE, state, ms, solid, light);
        ArmRenderer.transformLowerArm(msr, angles.lower() - 135);
        render(AllPartialModels.ARM_LOWER_BODY, state, ms, solid, light);
        ArmRenderer.transformUpperArm(msr, angles.upper() - 90);
        render(AllPartialModels.ARM_UPPER_BODY, state, ms, solid, light);
        ArmRenderer.transformHead(msr, angles.head());
        render(AllPartialModels.ARM_CLAW_BASE, state, ms, solid, light);
        ms.translate(0, 0, -12.5f / 16f);
        msr.rotateXDegrees(90);
        ms.scale(0.5f, 0.5f, 0.5f);
        ms.translate(-0.5, 0, -0.5);
        render(CreateFlaresPartialModels.RETRIEVER_NOZZLE, state, ms, buffer.getBuffer(RenderType.cutout()), light);
        ms.popPose();
    }

    private static void renderItem(MechanicalRetrieverBlockEntity be, ItemStack stack, Vec3 position, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Vec3 offset = position.subtract(Vec3.atLowerCornerOf(be.getBlockPos()));
        ms.pushPose();
        ms.translate(offset.x, offset.y, offset.z);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, light, overlay, ms, buffer, be.getLevel(), 0);
        ms.popPose();
    }

    private static void render(PartialModel model, BlockState state, PoseStack ms, VertexConsumer buffer, int light) {
        CachedBuffers.partial(model, state).light(light).renderInto(ms, buffer);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalRetrieverBlockEntity be) {
        return true;
    }
}
