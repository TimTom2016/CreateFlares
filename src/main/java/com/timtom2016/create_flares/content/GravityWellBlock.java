package com.timtom2016.create_flares.content;

import com.simibubi.create.foundation.block.IBE;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class GravityWellBlock extends Block implements IBE<GravityWellBlockEntity> {
    private static final VoxelShape SHAPE = Shapes.join(
            box(0, 0, 0, 16, 13, 16),
            box(2, 2, 2, 14, 13, 14),
            BooleanOp.ONLY_FIRST);

    public GravityWellBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<GravityWellBlockEntity> getBlockEntityClass() {
        return GravityWellBlockEntity.class;
    }

    @Override
    protected boolean hasAnalogOutputSignal(@NotNull BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        GravityWellBlockEntity be = getBlockEntity(level, pos);
        if (be != null) {
            return be.getComparatorLevel();
        }
        return 0;
    }

    @Override
    public BlockEntityType<? extends GravityWellBlockEntity> getBlockEntityType() {
        return CreateFlares.GRAVITY_WELL_BE.get();
    }
}
