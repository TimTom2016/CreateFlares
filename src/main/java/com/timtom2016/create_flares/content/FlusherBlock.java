package com.timtom2016.create_flares.content;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class FlusherBlock extends Block implements IBE<FlusherBlockEntity>, IWrenchable {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    private static final VoxelShape SHAPE_X = Shapes.or(
            box(0, 0, 0, 16, 2, 16),
            box(0, 2, 0, 16, 16, 2),
            box(0, 2, 14, 16, 16, 16),
            box(0, 2, 2, 2, 14, 14),
            box(14, 2, 2, 16, 14, 14));
    private static final VoxelShape SHAPE_Z = Shapes.or(
            box(0, 0, 0, 16, 2, 16),
            box(0, 2, 0, 2, 16, 16),
            box(14, 2, 0, 16, 16, 16),
            box(2, 2, 0, 14, 14, 2),
            box(2, 2, 14, 14, 14, 16));
    public static final double LAVA_HEIGHT = 12 / 16.0;

    public FlusherBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState.cycle(AXIS);
    }

    @Override
    protected @NotNull BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90 ? state.cycle(AXIS) : state;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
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
