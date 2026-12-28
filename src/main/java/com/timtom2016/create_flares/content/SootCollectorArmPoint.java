package com.timtom2016.create_flares.content;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;

public class SootCollectorArmPoint extends ArmInteractionPoint {
    public SootCollectorArmPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
        super(type, level, pos, state);
        mode = Mode.TAKE;
    }

    @Override
    public void cycleMode() {
    }

    @Override
    protected Vec3 getInteractionPositionVector() {
        return Vec3.atLowerCornerWithOffset(pos, 0.5, 0.75, 0.5);
    }

    @Override
    protected @Nullable IItemHandler getHandler(ArmBlockEntity arm) {
        return level.getBlockEntity(pos) instanceof SootCollectorBlockEntity collector ? collector.getItemHandler() : null;
    }

    public static class Type extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return state.is(CreateFlares.SOOT_COLLECTOR.get());
        }

        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new SootCollectorArmPoint(this, level, pos, state);
        }
    }
}