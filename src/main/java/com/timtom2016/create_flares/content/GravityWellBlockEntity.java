package com.timtom2016.create_flares.content;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.ModTags;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

public class GravityWellBlockEntity extends SmartBlockEntity {
    private SmartFluidTankBehaviour inputTank;
    private SmartFluidTankBehaviour outputTank;
    private CombinedTankWrapper fluidHandler;
    private static final int REGENERATE_INTERVAL = 20;
    private static final int PARTICLE_TIME = 16;

    private boolean synced;
    private int insertedTicks;
    private int extractedTicks;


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
        inputTank.getPrimaryHandler().setValidator(GravityWellBlockEntity::isAllowed);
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

    private static boolean isAllowed(FluidStack stack) {
        return switch (Config.GRAVITY_WELL_FLUID_MODE.get()) {
            case ALLOW_ALL -> true;
            case DENY_ALL -> false;
            case ALLOW_BY_TAG -> stack.is(ModTags.GRAVITY_WELL_ALLOW);
            case DENY_BY_TAG -> !stack.is(ModTags.GRAVITY_WELL_DENY);
        };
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
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        int inputBefore = inputTank.getPrimaryHandler().getFluidAmount();
        int outputBefore = outputTank.getPrimaryHandler().getFluidAmount();
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        if (synced && inputTank.getPrimaryHandler().getFluidAmount() > inputBefore)
            insertedTicks = PARTICLE_TIME;
        if (synced && outputTank.getPrimaryHandler().getFluidAmount() < outputBefore)
            extractedTicks = PARTICLE_TIME;
        synced = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        if (insertedTicks > 0) {
            insertedTicks--;
            GravityWellParticle.spawn(this, true);
        }
        if (extractedTicks > 0) {
            extractedTicks--;
            GravityWellParticle.spawn(this, false);
        }
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0);
    }
}
