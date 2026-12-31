package com.timtom2016.create_flares.content;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes.TopFaceArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint.Mode;
import com.timtom2016.create_flares.mixin.ArmInteractionPointAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

public class RetrieverStorage {
    private final BlockEntity retriever;
    private @Nullable BlockPos pos;
    private @Nullable ArmInteractionPoint point;
    private @Nullable BlockState pointState;
    private @Nullable ArmBlockEntity fakeArm;

    public RetrieverStorage(BlockEntity retriever) {
        this.retriever = retriever;
    }

    public static @Nullable ArmInteractionPoint findPoint(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        ArmInteractionPoint point = ArmInteractionPoint.create(level, pos, state);
        if (point != null)
            return point.getMode() == Mode.DEPOSIT ? point : null;
        if (level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP) == null)
            return null;
        return new TopFaceArmInteractionPoint(null, level, pos, state);
    }

    public @Nullable BlockPos getPos() {
        return pos;
    }

    public void setPos(@Nullable BlockPos pos) {
        this.pos = pos;
        point = null;
    }

    public @Nullable Vec3 getTarget() {
        return getPoint() instanceof ArmInteractionPointAccessor accessor ? accessor.create_flares$getPosition() : null;
    }

    public ItemStack insert(ItemStack stack, boolean simulate) {
        ArmInteractionPoint point = getPoint();
        return point == null ? stack : point.insert(getFakeArm(), stack.copy(), simulate);
    }

    private @Nullable ArmInteractionPoint getPoint() {
        Level level = retriever.getLevel();
        if (pos == null || !level.isLoaded(pos))
            return null;
        BlockState state = level.getBlockState(pos);
        if (point == null || state != pointState) {
            pointState = state;
            point = findPoint(level, pos);
        }
        return point;
    }

    // Create's interaction points only accept a Mechanical Arm
    private ArmBlockEntity getFakeArm() {
        if (fakeArm == null) {
            fakeArm = new ArmBlockEntity(AllBlockEntityTypes.MECHANICAL_ARM.get(), retriever.getBlockPos(), AllBlocks.MECHANICAL_ARM.getDefaultState());
            fakeArm.setLevel(retriever.getLevel());
        }
        return fakeArm;
    }
}
