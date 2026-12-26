package com.timtom2016.create_flares.content;

import net.createmod.catnip.levelWrappers.WrappedClientLevel;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

public class GravityWellParticle extends TextureSheetParticle {
    private static final int PER_TICK = 2;
    private static final double VISIBLE_DISTANCE = 16;
    private static final float TURN = Mth.PI * 1.5f;

    private final Vec3 center;
    private final double fluidHeight;
    private final double radius;
    private final float startAngle;
    private final boolean towardsCore;
    private final int fluidLight;
    private final float u;
    private final float v;

    private GravityWellParticle(ClientLevel level, Vec3 center, double fluidHeight, FluidStack fluid, boolean towardsCore) {
        super(level, center.x, center.y, center.z);
        this.center = center;
        this.fluidHeight = fluidHeight;
        this.towardsCore = towardsCore;
        radius = 0.1 + random.nextDouble() * 0.22;
        startAngle = random.nextFloat() * Mth.TWO_PI;
        u = random.nextInt(4) / 4f;
        v = random.nextInt(4) / 4f;

        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
        setSprite(Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture(fluid)));
        int tint = look.getTintColor(fluid);
        setColor((tint >> 16 & 0xFF) / 255f, (tint >> 8 & 0xFF) / 255f, (tint & 0xFF) / 255f);
        fluidLight = fluid.getFluidType().getLightLevel(fluid);

        lifetime = 14 + random.nextInt(8);
        quadSize = 0.03f + random.nextFloat() * 0.02f;
        hasPhysics = false;
        moveAlongPath();
        xo = x;
        yo = y;
        zo = z;
    }

    static void spawn(GravityWellBlockEntity be, boolean towardsCore) {
        Minecraft mc = Minecraft.getInstance();
        FluidStack fluid = be.getInputTank().getRenderedFluid();
        if (fluid.isEmpty() || mc.options.particles().get() == ParticleStatus.MINIMAL)
            return;
        BlockPos pos = be.getBlockPos();
        PonderLevel ponder = be.getLevel() instanceof PonderLevel p ? p : null;
        if (ponder == null && !pos.closerToCenterThan(mc.gameRenderer.getMainCamera().getPosition(), VISIBLE_DISTANCE))
            return;
        ClientLevel level = ponder == null ? mc.level : WrappedClientLevel.of(ponder);
        Vec3 center = Vec3.atLowerCornerWithOffset(pos, 0.5, GravityWellRenderer.CORE_HEIGHT, 0.5);
        double fluidHeight = pos.getY() + GravityWellRenderer.fluidTop(be.getInputTank().getFluidLevel().getValue());
        for (int i = 0; i < PER_TICK; i++) {
            GravityWellParticle particle = new GravityWellParticle(level, center, fluidHeight, fluid, towardsCore);
            if (ponder == null)
                mc.particleEngine.add(particle);
            else
                ponder.addParticle(particle);
        }
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime)
            remove();
        else
            moveAlongPath();
    }

    private void moveAlongPath() {
        float progress = (float) age / lifetime;
        float fall = progress * progress;
        float distance = towardsCore ? 1 - fall : fall;
        float angle = startAngle + progress * TURN;
        setPos(center.x + Mth.cos(angle) * radius * distance,
                Mth.lerp(distance, center.y, fluidHeight),
                center.z + Mth.sin(angle) * radius * distance);
    }

    @Override
    protected int getLightColor(float partialTick) {
        int light = super.getLightColor(partialTick);
        return LightTexture.pack(Math.max(LightTexture.block(light), fluidLight), LightTexture.sky(light));
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }

    @Override
    protected float getU0() {
        return sprite.getU(u);
    }

    @Override
    protected float getU1() {
        return sprite.getU(u + 0.25f);
    }

    @Override
    protected float getV0() {
        return sprite.getV(v);
    }

    @Override
    protected float getV1() {
        return sprite.getV(v + 0.25f);
    }
}
