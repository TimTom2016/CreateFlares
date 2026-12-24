package com.timtom2016.create_flares.content;

import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;

public class FlusherBlockEntity extends SmartBlockEntity {

    private static final float POP_CHANCE = 0.25f;
    public final VoidItemHandler voidHandler = new VoidItemHandler(this::onItemVoided);

    public FlusherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this).allowingBeltFunnels());
    }

    private void onItemVoided() {
        if (!(level instanceof ServerLevel serverLevel))
            return;
        RandomSource random = serverLevel.random;
        if (random.nextFloat() >= POP_CHANCE)
            return;

        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + FlusherBlock.LAVA_HEIGHT;
        double z = worldPosition.getZ() + 0.5;
        serverLevel.playSound(null, x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS,
                0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f);
        serverLevel.sendParticles(ParticleTypes.LAVA, x, y, z, 1, 0.2, 0, 0.2, 0);
    }
}
