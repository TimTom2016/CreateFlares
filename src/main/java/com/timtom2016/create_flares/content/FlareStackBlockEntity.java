package com.timtom2016.create_flares.content;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

public class FlareStackBlockEntity extends SmartBlockEntity {
    private static final int BURN_PER_TICK = 50;
    private static final int BURN_INTERVAL = 20;
    public SmartFluidTankBehaviour tank;

    public FlareStackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(BURN_INTERVAL - 1);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, 5000).forbidExtraction();
        behaviours.add(tank);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide && isBurning())
            tank.getPrimaryHandler().drain(BURN_PER_TICK * BURN_INTERVAL, IFluidHandler.FluidAction.EXECUTE);
    }

    public boolean isBurning() {
        return !tank.getPrimaryHandler().isEmpty();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide && isBurning()) {
            spawnParticles();
            playSounds();
        }
    }

    private void spawnParticles() {
        RandomSource random = level.random;
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + 2;
        double z = worldPosition.getZ() + 0.5;

        if (random.nextInt(4) == 0) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = 0.125 + random.nextDouble() * 0.125;
            level.addParticle(ParticleTypes.FLAME,
                    x + Math.cos(angle) * radius, y + (random.nextDouble() - 0.5) * 0.125, z + Math.sin(angle) * radius,
                    0, 0.03125, 0);
        }

        if (random.nextFloat() < 0.11f) {
            int count = random.nextInt(2) + 2;
            for (int i = 0; i < count; i++)
                level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                        x + (random.nextDouble() - 0.5) * 0.3, y + 0.1 + random.nextDouble() * 0.5, z + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.07, 0);
        }
    }

    private void playSounds() {
        RandomSource random = level.random;
        if (random.nextInt(40) == 0) // about every 2 seconds
            level.playLocalSound(worldPosition.above(), CreateFlares.FLARE_ROAR.get(), SoundSource.BLOCKS,
                    0.5f + random.nextFloat(), random.nextFloat() * 0.7f + 0.6f, false);
    }


}
