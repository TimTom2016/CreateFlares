package com.timtom2016.create_flares.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.timtom2016.create_flares.CreateFlaresPartialModels;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class GravityWellRenderer extends SafeBlockEntityRenderer<GravityWellBlockEntity> {
    static final float CORE_HEIGHT = 19.5f / 16;
    private static final float CORE_MIN_SCALE = 0.01f;
    private static final float CORE_SCALE = 0.7f;

    private static final float FLUID_MIN = 2 / 16f;
    private static final float FLUID_MAX = 14 / 16f;
    private static final float FLUID_BOTTOM = 2 / 16f;
    private static final float FLUID_LOWEST = 2.5f / 16;
    private static final float FLUID_HIGHEST = 12 / 16f;

    public GravityWellRenderer(BlockEntityRendererProvider.Context context) {
    }

    static float fluidTop(float fluidLevel) {
        return Mth.lerp(fluidLevel, FLUID_LOWEST, FLUID_HIGHEST);
    }

    @Override
    protected void renderSafe(GravityWellBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffers, int light, int overlay) {
        SmartFluidTankBehaviour.TankSegment tank = be.getInputTank();
        if (tank.isEmpty(partialTicks))
            return;
        float fluidLevel = tank.getFluidLevel().getValue(partialTicks);
        float top = fluidTop(fluidLevel);
        NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(tank.getRenderedFluid(),
                FLUID_MIN, FLUID_BOTTOM, FLUID_MIN, FLUID_MAX, top, FLUID_MAX, buffers, ms, light, false, false);
        float coreScale = Mth.lerp(fluidLevel, CORE_MIN_SCALE, CORE_SCALE);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float bob = Mth.sin(time / 16) / 64;
        ms.pushPose();
        ms.translate(0.5, CORE_HEIGHT + bob, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(time * 3 % 360));
        ms.mulPose(Axis.XP.rotationDegrees(time * 2 % 360));
        ms.scale(coreScale, coreScale, coreScale);
        ms.translate(-0.25, -0.25, -0.25);
        CachedBuffers.partial(CreateFlaresPartialModels.GRAVITY_WELL_CORE, be.getBlockState())
                .light(light)
                .renderInto(ms, buffers.getBuffer(RenderType.solid()));
        ms.popPose();
    }

}
