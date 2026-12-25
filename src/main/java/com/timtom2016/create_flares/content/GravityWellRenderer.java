package com.timtom2016.create_flares.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.timtom2016.create_flares.CreateFlaresPartialModels;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class GravityWellRenderer extends SafeBlockEntityRenderer<GravityWellBlockEntity> {
    private static final float CORE_HEIGHT = 19.5f / 16;
    private static final float CORE_SCALE = 0.8f;

    public GravityWellRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(GravityWellBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffers, int light, int overlay) {
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float bob = Mth.sin(time / 16) / 64;

        ms.pushPose();
        ms.translate(0.5, CORE_HEIGHT + bob, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(time * 3 % 360));
        ms.mulPose(Axis.XP.rotationDegrees(time * 2 % 360));
        ms.scale(CORE_SCALE, CORE_SCALE, CORE_SCALE);
        ms.translate(-0.25, -0.25, -0.25);
        CachedBuffers.partial(CreateFlaresPartialModels.GRAVITY_WELL_CORE, be.getBlockState())
                .light(light)
                .renderInto(ms, buffers.getBuffer(RenderType.solid()));
        ms.popPose();
    }
}
