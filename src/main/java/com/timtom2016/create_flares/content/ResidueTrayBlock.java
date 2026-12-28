package com.timtom2016.create_flares.content;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;

public class ResidueTrayBlock extends Block implements IBE<ResidueTrayBlockEntity>, IWrenchable {
    private static final VoxelShape SHAPE = Shapes.join(Shapes.block(), Shapes.or(
            box(2, 2, 2, 14, 16, 14),
            box(0, 4, 2, 16, 14, 14),
            box(2, 4, 0, 14, 14, 16)), BooleanOp.ONLY_FIRST);

    public static final IntegerProperty ASH = IntegerProperty.create("ash", 0, 3);

    public ResidueTrayBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ASH, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ASH));
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<ResidueTrayBlockEntity> getBlockEntityClass() {
        return ResidueTrayBlockEntity.class;
    }


    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        return onBlockEntityUse(level, pos, be -> {
            if (!be.hasItems())
                return InteractionResult.PASS;
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(be.takeItem());
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2f, 1);
            }
            return InteractionResult.SUCCESS;
        });
    }

    @Override
    protected boolean hasAnalogOutputSignal(@NotNull BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        ResidueTrayBlockEntity be = getBlockEntity(level, pos);
        if (be != null) {
            return ItemHandlerHelper.calcRedstoneFromInventory(be.getItemHandler());
        }
        return 0;
    }

    @Override
    public BlockEntityType<? extends ResidueTrayBlockEntity> getBlockEntityType() {
        return CreateFlares.RESIDUE_TRAY_BE.get();
    }
}
