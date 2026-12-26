package com.timtom2016.create_flares.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;
import java.util.stream.IntStream;

public class EvaporatorRenderer extends SafeBlockEntityRenderer<EvaporatorBlockEntity> {
    private static final float GAUGE_SCALE = 0.65f;
    private static final float GAUGE_HEIGHT = 6.5f / 16;
    private static final float DIAL_Y = 6 / 16f;
    private static final float DIAL_Z = 8 / 16f;

    private static final float FLUID_MIN = 2 / 16f;
    private static final float FLUID_MAX = 14 / 16f;
    private static final float FLUID_BOTTOM = 5 / 16f;
    private static final float ITEM_LOWEST = 6.5f / 16;

    public EvaporatorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(EvaporatorBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffers, int light, int overlay) {
        SmartFluidTankBehaviour.TankSegment tank = be.getInputTank();
        if (!tank.isEmpty(partialTicks))
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(tank.getRenderedFluid(),
                    FLUID_MIN, FLUID_BOTTOM, FLUID_MIN, FLUID_MAX, be.getFluidSurface(partialTicks), FLUID_MAX, buffers, ms, light, false, false);

        renderItems(be, partialTicks, ms, buffers, light, overlay);
        renderDials(be.getBlockState(), be.getGauge(partialTicks), ms, buffers, light);
    }

    private static void renderItems(EvaporatorBlockEntity be, float partialTicks, PoseStack ms,
                                    MultiBufferSource buffers, int light, int overlay) {
        IItemHandler items = be.getItemHandler();
        List<ItemStack> stacks = IntStream.range(0, items.getSlots())
                .mapToObj(items::getStackInSlot)
                .filter(stack -> !stack.isEmpty())
                .toList();
        boolean floating = !be.getInputTank().isEmpty(partialTicks);
        float height = Math.max(ITEM_LOWEST, be.getFluidSurface(partialTicks) - 0.1f);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        RandomSource random = RandomSource.create(be.getBlockPos().hashCode());

        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            float angle = 360f / stacks.size() * i;
            float bob = floating ? (Mth.sin(time / 12 + angle) + 1.5f) / 32 : 0;

            ms.pushPose();
            ms.translate(0.5f, height + bob, 0.5f);
            ms.mulPose(Axis.YP.rotationDegrees(angle));
            ms.translate(stacks.size() == 1 ? 0 : 0.15f, 0, 0);
            ms.mulPose(Axis.YP.rotationDegrees(35));
            ms.mulPose(Axis.XP.rotationDegrees(65));
            for (int copy = 0; copy <= stack.getCount() / 8; copy++) {
                Vec3 offset = VecHelper.offsetRandomly(Vec3.ZERO, random, 1 / 16f);
                ms.pushPose();
                ms.translate(offset.x, offset.y, offset.z);
                Minecraft.getInstance().getItemRenderer()
                        .renderStatic(stack, ItemDisplayContext.GROUND, light, overlay, ms, buffers, be.getLevel(), 0);
                ms.popPose();
            }
            ms.popPose();
        }
    }

    public static void renderDials(BlockState state, float progress, PoseStack ms, MultiBufferSource buffers, int light) {
        VertexConsumer buffer = buffers.getBuffer(RenderType.cutout());
        Direction facing = state.getValue(EvaporatorBlock.FACING);
        for (Direction side : new Direction[]{facing, facing.getOpposite()})
            CachedBuffers.partial(AllPartialModels.BOILER_GAUGE_DIAL, state)
                    .translate(0.5f, GAUGE_HEIGHT, 0.5f)
                    .rotateYDegrees(-side.toYRot() - 90)
                    .translate(0.5f, 0, 0)
                    .scale(GAUGE_SCALE)
                    .translate(-14 / 16f, DIAL_Y - 0.5f, DIAL_Z - 0.5f)
                    .rotateXDegrees(-145 * progress + 90)
                    .translate(0, -DIAL_Y, -DIAL_Z)
                    .light(light)
                    .renderInto(ms, buffer);
    }
}
