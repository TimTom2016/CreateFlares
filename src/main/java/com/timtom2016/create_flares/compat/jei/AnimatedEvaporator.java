package com.timtom2016.create_flares.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.content.EvaporatorRenderer;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public class AnimatedEvaporator extends AnimatedKinetics {
    private static final int SCALE = 23;

    private FluidStack fluid = FluidStack.EMPTY;
    private float gauge;

    public AnimatedEvaporator withGauge(float gauge) {
        this.gauge = gauge;
        return this;
    }

    public AnimatedEvaporator withFluid(FluidStack fluid) {
        this.fluid = fluid;
        return this;
    }

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        BlockState state = CreateFlares.EVAPORATOR.getDefaultState();
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        blockElement(state)
                .scale(SCALE)
                .render(graphics);

        UIRenderHelper.flipForGuiRender(ms);
        ms.scale(SCALE, SCALE, SCALE);
        EvaporatorRenderer.renderDials(state, gauge, ms, graphics.bufferSource(), LightTexture.FULL_BRIGHT);
        if (!fluid.isEmpty())
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, 2 / 16f, 5 / 16f, 2 / 16f, 14 / 16f, 12 / 16f, 14 / 16f,
                    graphics.bufferSource(), ms, LightTexture.FULL_BRIGHT, false, true);
        graphics.flush();
        ms.popPose();
    }
}
