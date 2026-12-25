package com.timtom2016.create_flares.content;

import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;

import javax.annotation.Nullable;

public class RedstoneValveBlock extends RotatedPillarBlock
        implements IAxisPipe, IWrenchable, IBE<RedstoneValveBlockEntity>, ProperWaterloggedBlock {

    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;
    public static final BooleanProperty ROLLED = BooleanProperty.create("rolled");

    public RedstoneValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ENABLED, false)
                .setValue(ROLLED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return AllShapes.FLUID_VALVE.get(getAxis(state));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ENABLED, ROLLED, WATERLOGGED));
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        boolean blockTypeChanged = !state.is(newState.getBlock());
        if (blockTypeChanged && !world.isClientSide)
            FluidPropagator.propagateChangedPipe(world, pos, state);
        super.onRemove(state, world, pos, newState, isMoving);
    }

    @Override
    public boolean canSurvive(BlockState p_196260_1_, LevelReader p_196260_2_, BlockPos p_196260_3_) {
        return true;
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, world, pos, oldState, isMoving);
        if (world.isClientSide)
            return;
        if (state != oldState)
            world.scheduleTick(pos, this, 1, TickPriority.HIGH);
    }

    @Override
    public void neighborChanged(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Block otherBlock, @NotNull BlockPos neighborPos,
                                boolean isMoving) {
        if (level.isClientSide)
            return;
        DebugPackets.sendNeighborsUpdatePacket(level, pos);

        boolean signal = level.hasNeighborSignal(pos);
        if (signal != state.getValue(ENABLED)) {
            level.setBlock(pos, state.setValue(ENABLED, signal), Block.UPDATE_CLIENTS);
            return;
        }

        Direction side = FluidPropagator.validateNeighbourChange(state, level, pos, otherBlock, neighborPos, isMoving);
        if (side != null && side.getAxis() == getAxis(state))
            level.scheduleTick(pos, this, 1, TickPriority.HIGH);
    }


    @Override
    public void tick(@NotNull BlockState state, @NotNull ServerLevel world, @NotNull BlockPos pos, @NotNull RandomSource r) {
        FluidPropagator.propagateChangedPipe(world, pos, state);
    }

    @Override
    protected boolean isPathfindable(@NotNull BlockState state, @NotNull PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public Class<RedstoneValveBlockEntity> getBlockEntityClass() {
        return RedstoneValveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RedstoneValveBlockEntity> getBlockEntityType() {
        return CreateFlares.REDSTONE_VALVE_BE.get();
    }

    @Override
    public @NotNull BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        Direction.Axis axis = getAxisForPlacement(context);
        BlockState state = defaultBlockState()
                .setValue(AXIS, axis)
                .setValue(ROLLED, isRolledForPlacement(context, axis))
                .setValue(ENABLED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withWater(state, context);
    }

    private static Direction.Axis getAxisForPlacement(BlockPlaceContext context) {
        Direction.Axis sideways = context.getHorizontalDirection().getClockWise().getAxis();
        Direction.Axis connected = null;
        for (Direction side : Direction.values()) {
            BlockPos neighbour = context.getClickedPos().relative(side);
            if (!FluidPipeBlock.canConnectTo(context.getLevel(), neighbour, context.getLevel().getBlockState(neighbour), side))
                continue;
            if (side.getAxis() == sideways)
                return sideways;
            if (connected == null)
                connected = side.getAxis();
        }
        return connected == null ? sideways : connected;
    }

    private static boolean isRolledForPlacement(BlockPlaceContext context, Direction.Axis pipeAxis) {
        Direction.Axis dialAxis = context.getNearestLookingDirection().getAxis();
        if (dialAxis == pipeAxis)
            dialAxis = pipeAxis.isVertical() ? context.getHorizontalDirection().getAxis() : Direction.Axis.Y;
        return isRolled(pipeAxis, dialAxis);
    }

    private static boolean isRolled(Direction.Axis pipeAxis, Direction.Axis dialAxis) {
        return dialAxis == (pipeAxis.isVertical() ? Direction.Axis.Z : Direction.Axis.Y);
    }

    private static Direction.Axis getDialAxis(BlockState state) {
        Direction.Axis pipeAxis = state.getValue(AXIS);
        for (Direction.Axis axis : Direction.Axis.values())
            if (axis != pipeAxis && isRolled(pipeAxis, axis) == state.getValue(ROLLED))
                return axis;
        throw new IllegalStateException("Impossible axis.");
    }

    @Override
    public BlockState getRotatedBlockState(BlockState state, Direction clickedFace) {
        Direction.Axis pipeAxis = turn(state.getValue(AXIS), clickedFace.getAxis());
        Direction.Axis dialAxis = turn(getDialAxis(state), clickedFace.getAxis());
        return state.setValue(AXIS, pipeAxis).setValue(ROLLED, isRolled(pipeAxis, dialAxis));
    }

    private static Direction.Axis turn(Direction.Axis axis, Direction.Axis around) {
        return axis == around ? axis : Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE).getClockWise(around).getAxis();
    }

    @Override
    protected @NotNull BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        boolean quarterTurn = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        if (quarterTurn && getAxis(state).isVertical())
            return state.cycle(ROLLED);
        return super.rotate(state, rotation);
    }

    @Override
    public @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction direction, @NotNull BlockState neighbourState, @NotNull LevelAccessor world,
                                           @NotNull BlockPos pos, @NotNull BlockPos neighbourPos) {
        updateWater(world, state, pos);
        return state;
    }

    @Override
    public boolean canConnectRedstone(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @Nullable Direction direction) {
        return direction != null && direction.getAxis() != getAxis(state);
    }

    @Override
    public FluidState getFluidState(@NotNull BlockState state) {
        return fluidState(state);
    }

    @Override
    public Direction.Axis getAxis(BlockState state) {
        return state.getValue(AXIS);
    }
}