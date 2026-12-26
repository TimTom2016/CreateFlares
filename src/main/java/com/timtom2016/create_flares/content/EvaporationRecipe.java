package com.timtom2016.create_flares.content;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.CreateFlares;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class EvaporationRecipe extends StandardProcessingRecipe<EvaporationRecipe.Input> {

    public EvaporationRecipe(ProcessingRecipeParams params) {
        super(TypeInfo.INSTANCE, params);
    }

    public static Optional<RecipeHolder<EvaporationRecipe>> find(Level level, FluidStack fluid, ItemStack catalyst, HeatLevel heat) {
        return level.getRecipeManager()
                .getRecipesFor(CreateFlares.EVAPORATION.get(), new Input(fluid, catalyst, heat), level)
                .stream()
                .max(Comparator.<RecipeHolder<EvaporationRecipe>>comparingInt(recipe -> recipe.value().getIngredients().size())
                        .thenComparing(recipe -> recipe.value().getRequiredHeat()));
    }

    @Override
    public boolean matches(@NotNull Input input, @NotNull Level level) {
        return getRequiredHeat().testBlazeBurner(input.heat())
                && getFluid().test(input.fluid())
                && (!hasCatalyst() || getCatalyst().test(input.catalyst()));
    }

    public static int getTimeReduction(HeatLevel heat) {
        return switch (heat) {
            case NONE -> 0;
            case SMOULDERING -> Config.EVAPORATOR_PASSIVE_REDUCTION.get();
            case FADING, KINDLED -> Config.EVAPORATOR_HEATED_REDUCTION.get();
            case SEETHING -> Config.EVAPORATOR_SUPERHEATED_REDUCTION.get();
        };
    }

    public int getDuration(HeatLevel heat) {
        return Math.max(1, Math.round(processingDuration * (1 - getTimeReduction(heat) / 100f)));
    }

    public SizedFluidIngredient getFluid() {
        return fluidIngredients.getFirst();
    }

    public boolean hasCatalyst() {
        return !ingredients.isEmpty();
    }

    public Ingredient getCatalyst() {
        return hasCatalyst() ? ingredients.getFirst() : Ingredient.EMPTY;
    }

    public FluidStack getResultFluid() {
        return fluidResults.isEmpty() ? FluidStack.EMPTY : fluidResults.getFirst();
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    public @NotNull List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.isEmpty())
            errors.add("Recipe needs a fluid input.");
        if (results.size() + fluidResults.size() != 1)
            errors.add("Recipe needs exactly one result, either an item or a fluid.");
        if (processingDuration <= 0)
            errors.add("Recipe needs a processing_time of at least 1 tick.");
        return errors;
    }

    public record Input(FluidStack fluid, ItemStack catalyst, HeatLevel heat) implements RecipeInput {
        @Override
        public @NotNull ItemStack getItem(int slot) {
            return catalyst;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return fluid.isEmpty();
        }
    }

    @SuppressWarnings("unchecked")
    private enum TypeInfo implements IRecipeTypeInfo {
        INSTANCE;

        @Override
        public ResourceLocation getId() {
            return CreateFlares.EVAPORATION.getId();
        }

        @Override
        public <T extends RecipeSerializer<?>> T getSerializer() {
            return (T) CreateFlares.EVAPORATION_SERIALIZER.get();
        }

        @Override
        public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
            return (RecipeType<R>) (RecipeType<?>) CreateFlares.EVAPORATION.get();
        }
    }
}
