package com.timtom2016.create_flares.content;

import com.timtom2016.create_flares.CreateFlares;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MechanicalRetrieverBlock extends KineticBlock implements IBE<MechanicalRetrieverBlockEntity>, ICogWheel {
    public MechanicalRetrieverBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.MECHANICAL_ARM;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<MechanicalRetrieverBlockEntity> getBlockEntityClass() {
        return MechanicalRetrieverBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalRetrieverBlockEntity> getBlockEntityType() {
        return CreateFlares.MECHANICAL_RETRIEVER_BE.get();
    }
}
