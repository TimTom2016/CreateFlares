package com.timtom2016.create_flares.content;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.timtom2016.create_flares.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

public class GravityWellBlockEntity extends SmartBlockEntity {
    private SmartFluidTankBehaviour inputTank;
    private SmartFluidTankBehaviour outputTank;
    private CombinedTankWrapper fluidHandler;
    private static final int REGENERATE_INTERVAL = 20;


    public GravityWellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(REGENERATE_INTERVAL - 1);

    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        inputTank = new SmartFluidTankBehaviour(
                SmartFluidTankBehaviour.INPUT,
                this,
                1,
                Config.GRAVITY_WELL_BUCKET_THRESHOLD.get() * 1000,
                false
        ).forbidExtraction();
        behaviours.add(inputTank);
        outputTank = new SmartFluidTankBehaviour(
                SmartFluidTankBehaviour.OUTPUT,
                this,
                1,
                Config.GRAVITY_WELL_OUTPUT_PER_TICK.get() * REGENERATE_INTERVAL,
                false
        ).forbidInsertion();
        behaviours.add(outputTank);

        fluidHandler = new CombinedTankWrapper(
                inputTank.getCapability(),
                outputTank.getCapability()
        );
    }

    public SmartFluidTankBehaviour.TankSegment getInputTank() {
        return inputTank.getPrimaryTank();
    }

    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        SmartFluidTank input = inputTank.getPrimaryHandler();
        SmartFluidTank output = outputTank.getPrimaryHandler();
        if (input.getSpace() == 0 && output.getSpace() > 0)
            output.setFluid(input.getFluid().copyWithAmount(Config.GRAVITY_WELL_OUTPUT_PER_TICK.get() * REGENERATE_INTERVAL));
    }


    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0);
    }
}
