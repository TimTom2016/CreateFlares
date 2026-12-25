package com.timtom2016.create_flares.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class FlareStackRenderer extends SafeBlockEntityRenderer<FlareStackBlockEntity> {
    public FlareStackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected void renderSafe(FlareStackBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffers, int light, int overlay) {
        Vec3 toCamera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                .subtract(Vec3.atCenterOf(be.getBlockPos()));
        float angle = be.getLevel() instanceof PonderLevel ? Mth.PI / 4 : (float) Math.atan2(-toCamera.x, -toCamera.z);

        float time = AnimationTickHolder.getRenderTime(be.getLevel()) + (be.hashCode() % 13) * 16f;
        float bob = Mth.sin((time / 16f) % Mth.TWO_PI) / 32f;

        boolean burning = be.isBurning();

        ms.pushPose();
        ms.translate(0.5, 28.5 / 16 + bob, 0.5);
        ms.mulPose(Axis.YP.rotation(angle));
        ms.scale(0.65f, 0.65f, 0.65f);
        ms.translate(-0.5, (burning ? -10.0 : -9.0) / 16, -0.5);
        CachedBuffers.partial(burning ? AllPartialModels.BLAZE_ACTIVE : AllPartialModels.BLAZE_INERT, be.getBlockState())
                .light(LightTexture.FULL_BRIGHT)
                .renderInto(ms, buffers.getBuffer(RenderType.solid()));
        ms.popPose();
    }
}
