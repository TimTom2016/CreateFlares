package com.timtom2016.create_flares.content;

import com.simibubi.create.foundation.block.IBE;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlareStackBlock extends Block implements IBE<FlareStackBlockEntity> {
    private static final VoxelShape SHAPE = Shapes.or(
            box(2, 0, 2, 14, 8, 14),    // base
            box(5, 8, 5, 11, 20, 11),   // body
            box(6, 20, 6, 10, 23, 10),  // neck
            box(4, 23, 4, 12, 32, 12)); // cage

    public FlareStackBlock(Block.Properties properties) {
        super(properties);
    }


    @Override
    public Class<FlareStackBlockEntity> getBlockEntityClass() {
        return FlareStackBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlareStackBlockEntity> getBlockEntityType() {
        return CreateFlares.FLARESTACK_BE.get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
