package com.timtom2016.create_flares.content;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.ComparatorUtil;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;
import com.timtom2016.create_flares.AdvancementHelper;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.ModTags;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.lang.LangNumberFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

public class GravityWellBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private SmartFluidTankBehaviour inputTank;
    private SmartFluidTankBehaviour outputTank;
    private CombinedTankWrapper fluidHandler;
    private static final int REGENERATE_INTERVAL = 20;
    private static final int PARTICLE_TIME = 16;
    private static final int HUM_INTERVAL = 100;

    private int lastInput = -1;
    private int lastOutput;
    private int insertedTicks;
    private int extractedTicks;
    private int humCooldown;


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
        if (level == null || level.isClientSide && !isVirtual())
            return;
        SmartFluidTank input = inputTank.getPrimaryHandler();
        SmartFluidTank output = outputTank.getPrimaryHandler();
        if (input.getSpace() == 0 && output.getSpace() > 0) {
            output.setFluid(input.getFluid().copyWithAmount(Config.GRAVITY_WELL_OUTPUT_PER_TICK.get() * REGENERATE_INTERVAL));
            AdvancementHelper.forNearbyPlayers(level, worldPosition, player -> CreateFlares.GRAVITY_WELL_FILLED.get().trigger(player));
        }
    }


    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        int input = inputTank.getPrimaryHandler().getFluidAmount();
        int output = outputTank.getPrimaryHandler().getFluidAmount();
        if (lastInput >= 0 && input > lastInput)
            insertedTicks = PARTICLE_TIME;
        if (output < lastOutput)
            extractedTicks = PARTICLE_TIME;
        int capacity = inputTank.getPrimaryHandler().getCapacity();
        if (lastInput >= 0 && lastInput < capacity && input == capacity)
            level.playLocalSound(worldPosition, CreateFlares.GRAVITY_WELL_FULL.get(), SoundSource.BLOCKS, 1, 0.8f, false);
        lastInput = input;
        lastOutput = output;
        tickHum();

        if (insertedTicks-- > 0)
            GravityWellParticle.spawn(this, true);
        if (extractedTicks-- > 0)
            GravityWellParticle.spawn(this, false);
    }

    private void tickHum() {
        if (humCooldown > 0) {
            humCooldown--;
            return;
        }
        if (insertedTicks <= 0 && extractedTicks <= 0)
            return;
        humCooldown = HUM_INTERVAL;
        level.playLocalSound(worldPosition, CreateFlares.GRAVITY_WELL_HUM.get(), SoundSource.BLOCKS,
                0.5f, insertedTicks > 0 ? 0.8f : 1.2f, false);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        SmartFluidTank input = inputTank.getPrimaryHandler();
        CreateLang.blockName(getBlockState())
                .text(":")
                .forGoggles(tooltip);
        if (!input.isEmpty())
            Lang.builder(CreateFlares.MODID)
                    .add(input.getFluid().getHoverName())
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);

        if (input.getSpace() == 0) {
            Lang.builder(CreateFlares.MODID)
                    .translate("goggles.gravity_well.endless")
                    .style(ChatFormatting.AQUA)
                    .forGoggles(tooltip, 1);
            Lang.builder(CreateFlares.MODID)
                    .translate("goggles.gravity_well.output", LangNumberFormat.format(Config.GRAVITY_WELL_OUTPUT_PER_TICK.get()))
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, 1);
            return true;
        }

        long percent = input.getFluidAmount() * 100L / input.getCapacity();
        Lang.builder(CreateFlares.MODID)
                .translate("goggles.gravity_well.filled", LangNumberFormat.format((double) input.getFluidAmount() / 1000),
                        LangNumberFormat.format((double) input.getCapacity() / 1000), percent)
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip, 1);
        return true;
    }

    public int getComparatorLevel() {
        SmartFluidTank tank = inputTank.getPrimaryHandler();
        return ComparatorUtil.fractionToRedstoneLevel((double) tank.getFluidAmount() / tank.getCapacity());
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0);
    }
}
