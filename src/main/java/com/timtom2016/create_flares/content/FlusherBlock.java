package com.timtom2016.create_flares.content;

import com.simibubi.create.foundation.block.IBE;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class FlusherBlock extends Block implements IBE<FlusherBlockEntity> {
    private static final VoxelShape SHAPE = Shapes.or(
            box(0, 0, 0, 16, 2, 16),
            box(0, 2, 0, 16, 16, 2),
            box(0, 2, 14, 16, 16, 16),
            box(0, 2, 2, 2, 14, 14),
            box(14, 2, 2, 16, 14, 14));
    public static final double LAVA_HEIGHT = 10 / 16.0;

    public FlusherBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<FlusherBlockEntity> getBlockEntityClass() {
        return FlusherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlusherBlockEntity> getBlockEntityType() {
        return CreateFlares.FLUSHER_BE.get();
    }

    @Override
    protected void entityInside(@NotNull BlockState state, @NotNull Level level, BlockPos pos, Entity entity) {
        if (entity.getY() < pos.getY() + LAVA_HEIGHT)
            entity.lavaHurt();
    }
}
