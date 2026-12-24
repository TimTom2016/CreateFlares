package com.timtom2016.create_flares.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public class FlusherRenderer extends SafeBlockEntityRenderer<FlusherBlockEntity> {
    private static final float DROP_HEIGHT = 0.45f;
    private static final float SIDE_HEIGHT = 0.28f;
    private static final float SIDE_HOP = 0.2f;
    private static final float SINK_DEPTH = 0.28f;
    private static final float TILT = 25;
    private static final float ITEM_SCALE = 0.36f;
    private static final float BLOCK_SCALE = 0.5f;

    private final ItemRenderer itemRenderer;

    public FlusherRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    protected void renderSafe(FlusherBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffers, int light, int overlay) {
        for (FlusherBlockEntity.BurningItem item : be.burningItems) {
            float time = item.age + partialTicks;
            double x = item.x;
            double z = item.z;
            float height;
            float yaw;
            float tilt;
            float brightness;

            if (time < FlusherBlockEntity.FALL_TIME) {
                float fall = time / FlusherBlockEntity.FALL_TIME;
                if (item.from == Direction.UP) {
                    height = DROP_HEIGHT * (1 - fall * fall);
                } else {
                    x = Mth.lerp(fall, 0.5 + item.from.getStepX() * 0.5, item.x);
                    z = Mth.lerp(fall, 0.5 + item.from.getStepZ() * 0.5, item.z);
                    height = SIDE_HEIGHT * (1 - fall) + SIDE_HOP * 4 * fall * (1 - fall);
                }
                yaw = (1 - fall) * 90;
                tilt = TILT + (1 - fall) * 50;
                brightness = 1;
            } else {
                float floating = time - FlusherBlockEntity.FALL_TIME;
                float burnt = Math.min(1, floating / (FlusherBlockEntity.BURN_TIME - FlusherBlockEntity.FALL_TIME));
                float bob = 0.07f * (float) Math.exp(-floating * 0.35f) * Mth.sin(floating * 0.9f);
                height = -bob - SINK_DEPTH * (float) Math.pow(burnt, 2.2);
                yaw = burnt * 25;
                tilt = TILT + 6 * Mth.sin(floating * 0.45f) * (1 - burnt);
                brightness = Math.max(0.1f, 1 - 1.15f * burnt);
            }

            boolean isBlock = itemRenderer.getModel(item.stack, be.getLevel(), null, 0).isGui3d();
            float scale = isBlock ? BLOCK_SCALE : ITEM_SCALE;

            ms.pushPose();
            ms.translate(x, FlusherBlock.LAVA_HEIGHT + 0.03 + height, z);
            ms.mulPose(Axis.YP.rotationDegrees(item.angle + yaw));
            ms.mulPose(Axis.XP.rotationDegrees(90 + tilt));
            ms.scale(scale, scale, scale);
            itemRenderer.renderStatic(item.stack, ItemDisplayContext.FIXED, LightTexture.pack(Math.round(15 * brightness), 0),
                    overlay, ms, buffers, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
