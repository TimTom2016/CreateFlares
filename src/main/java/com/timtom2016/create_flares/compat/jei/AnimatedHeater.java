package com.timtom2016.create_flares.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.compat.jei.category.animations.AnimatedBlazeBurner;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.client.gui.GuiGraphics;

public class AnimatedHeater extends AnimatedBlazeBurner {
    private static final int SCALE = 23;

    private HeatLevel heat = HeatLevel.NONE;

    @Override
    public AnimatedHeater withHeat(HeatLevel heat) {
        super.withHeat(heat);
        this.heat = heat;
        return this;
    }

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        if (heat == HeatLevel.NONE)
            return;
        if (heat != HeatLevel.SMOULDERING) {
            super.draw(graphics, xOffset, yOffset);
            return;
        }

        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));
        blockElement(AllBlocks.BLAZE_BURNER.getDefaultState())
                .atLocal(0, 1.65, 0)
                .scale(SCALE)
                .render(graphics);
        blockElement(AllPartialModels.BLAZE_INERT)
                .atLocal(1, 1.8, 1)
                .rotate(0, 180, 0)
                .scale(SCALE)
                .render(graphics);
        ms.popPose();
    }
}
