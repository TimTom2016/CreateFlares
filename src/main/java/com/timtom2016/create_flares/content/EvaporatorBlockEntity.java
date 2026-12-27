package com.timtom2016.create_flares.content;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.item.ItemHelper;
import com.timtom2016.create_flares.CreateFlares;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.lang.LangNumberFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class EvaporatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private static final int TANK_CAPACITY = 4000;
    private static final int PROCESS_INTERVAL = 5;
    private static final float STEAM_CHANCE = 0.5f;
    private static final int BUBBLE_INTERVAL = 40;
    private static final float FLUID_LOWEST = 5.5f / 16;
    private static final float FLUID_HIGHEST = 12 / 16f;
    public static final int CATALYST = 0;
    public static final int RESULT = 1;

    private final LerpedFloat gauge = LerpedFloat.linear();
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == CATALYST && anyRecipe(recipe -> recipe.hasCatalyst() && recipe.getCatalyst().test(stack));
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == RESULT ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            notifyUpdate();
        }
    };

    private SmartFluidTankBehaviour inputTank;
    private SmartFluidTankBehaviour outputTank;
    private IFluidHandler fluids;

    private ResourceLocation recipeId;
    private float progress;
    private int duration;
    private int bubbleCooldown;

    public EvaporatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(PROCESS_INTERVAL - 1);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        inputTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, this, 1, TANK_CAPACITY, false).forbidExtraction();
        inputTank.getPrimaryHandler().setValidator(stack -> anyRecipe(recipe -> recipe.getFluid().ingredient().test(stack)));
        outputTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.OUTPUT, this, 1, TANK_CAPACITY, false).forbidInsertion();
        fluids = new CombinedTankWrapper(inputTank.getCapability(), outputTank.getCapability());
        behaviours.add(new DirectBeltInputBehaviour(this)
                .setInsertionHandler((item, side, simulate) -> ItemHandlerHelper.insertItem(items, item.stack, simulate)));
        behaviours.add(inputTank);
        behaviours.add(outputTank);
    }

    public IFluidHandler getFluidHandler() {
        return fluids;
    }

    public IFluidHandler getResultFluidHandler() {
        return outputTank.getCapability();
    }

    public IItemHandler getItemHandler() {
        return items;
    }

    public boolean hasItems() {
        return !items.getStackInSlot(RESULT).isEmpty() || !items.getStackInSlot(CATALYST).isEmpty();
    }

    public ItemStack takeItem() {
        int slot = items.getStackInSlot(RESULT).isEmpty() ? CATALYST : RESULT;
        ItemStack stack = items.getStackInSlot(slot);
        items.setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }

    public SmartFluidTankBehaviour.TankSegment getInputTank() {
        return inputTank.getPrimaryTank();
    }

    public float getFluidSurface(float partialTicks) {
        return Mth.lerp(getInputTank().getFluidLevel().getValue(partialTicks), FLUID_LOWEST, FLUID_HIGHEST);
    }

    private boolean anyRecipe(Predicate<EvaporationRecipe> test) {
        return level != null && level.getRecipeManager().getAllRecipesFor(CreateFlares.EVAPORATION.get())
                .stream()
                .anyMatch(holder -> test.test(holder.value()));
    }

    @Override
    public void tick() {
        super.tick();
        assert level != null;
        if (level.isClientSide)
            tickClient();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (isWorking())
                progress = Math.min(1, progress + (float) PROCESS_INTERVAL / duration);
            return;
        }
        int oldDuration = duration;
        duration = process();
        if (duration != oldDuration)
            notifyUpdate();
    }

    public boolean isWorking() {
        return duration > 0;
    }

    private int process() {
        FluidStack fluid = inputTank.getPrimaryHandler().getFluid();
        if (fluid.isEmpty())
            return 0;

        HeatLevel heat = getHeat();
        Optional<RecipeHolder<EvaporationRecipe>> found = EvaporationRecipe.find(level, fluid, items.getStackInSlot(CATALYST), heat);
        if (found.isEmpty())
            return 0;

        EvaporationRecipe recipe = found.get().value();
        if (!found.get().id().equals(recipeId)) {
            recipeId = found.get().id();
            progress = 0;
        }
        if (!hasRoomFor(recipe))
            return 0;

        int time = recipe.getDuration(heat);
        progress += (float) PROCESS_INTERVAL / time;
        if (progress >= 0.9999f) {
            progress = 0;
            finish(recipe);
        }
        return time;
    }

    private boolean hasRoomFor(EvaporationRecipe recipe) {
        FluidStack fluid = recipe.getResultFluid();
        if (!fluid.isEmpty() && outputTank.getPrimaryHandler().fill(fluid, FluidAction.SIMULATE) < fluid.getAmount())
            return false;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (!fits(output.getStack()))
                return false;
        return true;
    }

    private boolean fits(ItemStack stack) {
        ItemStack stored = items.getStackInSlot(RESULT);
        return stored.isEmpty() || ItemStack.isSameItemSameComponents(stored, stack)
                && stored.getCount() + stack.getCount() <= stored.getMaxStackSize();
    }

    private void finish(EvaporationRecipe recipe) {
        inputTank.getPrimaryHandler().drain(recipe.getFluid().amount(), FluidAction.EXECUTE);

        if (recipe.hasCatalyst()) {
            ItemStack catalyst = items.getStackInSlot(CATALYST).copy();
            catalyst.shrink(1);
            items.setStackInSlot(CATALYST, catalyst);
        }

        assert level != null;
        for (ItemStack result : recipe.rollResults(level.random)) {
            ItemStack stored = items.getStackInSlot(RESULT);
            items.setStackInSlot(RESULT, result.copyWithCount(stored.getCount() + result.getCount()));
        }

        if (!recipe.getResultFluid().isEmpty())
            outputTank.getPrimaryHandler().fill(recipe.getResultFluid().copy(), FluidAction.EXECUTE);

        level.playSound(null, worldPosition, CreateFlares.EVAPORATOR_FINISH.get(), SoundSource.BLOCKS,
                0.15f, 1.3f + level.random.nextFloat() * 0.3f);
    }

    private void tickClient() {
        tickGauge();
        if (isWorking() && level.random.nextFloat() < STEAM_CHANCE)
            spawnSteam();
        if (bubbleCooldown > 0)
            bubbleCooldown--;
        else if (isWorking())
            playBubbles();
    }

    private void playBubbles() {
        bubbleCooldown = BUBBLE_INTERVAL;
        level.playLocalSound(worldPosition, CreateFlares.EVAPORATOR_BUBBLE.get(), SoundSource.BLOCKS,
                0.5f, 0.9f + level.random.nextFloat() * 0.2f, false);
    }

    private void spawnSteam() {
        double x = worldPosition.getX() + Mth.nextDouble(level.random, 0.2, 0.8);
        double y = worldPosition.getY() + getFluidSurface(1);
        double z = worldPosition.getZ() + Mth.nextDouble(level.random, 0.2, 0.8);
        level.addParticle(ParticleTypes.WHITE_SMOKE, x, y, z, 0, 0.04, 0);
    }

    private void tickGauge() {
        float target = switch (getHeat()) {
            case NONE -> 0;
            case SMOULDERING -> 1 / 3f;
            case FADING, KINDLED -> 2 / 3f;
            case SEETHING -> 1;
        };
        gauge.chase(target, 0.125f, LerpedFloat.Chaser.EXP);
        gauge.tickChaser();
    }

    public HeatLevel getHeat() {
        assert level != null;
        return BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below()));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        Lang.builder(CreateFlares.MODID)
                .translate("goggles.evaporator")
                .forGoggles(tooltip);

        for (int tank = 0; tank < fluids.getTanks(); tank++) {
            FluidStack fluid = fluids.getFluidInTank(tank);
            if (!fluid.isEmpty())
                Lang.builder(CreateFlares.MODID)
                        .add(fluid.getHoverName())
                        .style(ChatFormatting.GRAY)
                        .add(Lang.builder(CreateFlares.MODID)
                                .translate("goggles.evaporator.fluid", LangNumberFormat.format(fluid.getAmount()), LangNumberFormat.format(TANK_CAPACITY))
                                .style(ChatFormatting.BLUE))
                        .forGoggles(tooltip, 1);
        }

        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.isEmpty())
                Lang.builder(CreateFlares.MODID)
                        .add(stack.getHoverName())
                        .style(ChatFormatting.GRAY)
                        .add(Lang.builder(CreateFlares.MODID)
                                .text(" x" + stack.getCount())
                                .style(ChatFormatting.GREEN))
                        .forGoggles(tooltip, 1);
        }

        HeatLevel heat = getHeat() == HeatLevel.FADING ? HeatLevel.KINDLED : getHeat();
        Lang.builder(CreateFlares.MODID)
                .translate("recipe.evaporation.heat." + heat.getSerializedName())
                .style(switch (heat) {
                    case KINDLED -> ChatFormatting.GOLD;
                    case SEETHING -> ChatFormatting.AQUA;
                    default -> ChatFormatting.DARK_GRAY;
                })
                .forGoggles(tooltip, 1);

        if (isWorking())
            Lang.builder(CreateFlares.MODID)
                    .translate("goggles.evaporator.progress", (int) (progress * 100))
                    .style(ChatFormatting.GOLD)
                    .forGoggles(tooltip, 1);
        return true;
    }

    public float getGauge(float partialTicks) {
        return gauge.getValue(partialTicks);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Items", items.serializeNBT(registries));
        tag.putFloat("Progress", progress);
        tag.putInt("Duration", duration);
        if (recipeId != null)
            tag.putString("Recipe", recipeId.toString());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        items.deserializeNBT(registries, tag.getCompound("Items"));
        progress = tag.getFloat("Progress");
        duration = tag.getInt("Duration");
        recipeId = tag.contains("Recipe") ? ResourceLocation.tryParse(tag.getString("Recipe")) : null;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, items);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(0.125);
    }
}
