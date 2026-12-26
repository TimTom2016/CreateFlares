package com.timtom2016.create_flares.compat.jei;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.content.EvaporationRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public class CreateFlaresJEI implements IModPlugin {
    private CreateRecipeCategory<EvaporationRecipe> evaporation;

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(CreateFlares.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        evaporation = new CreateRecipeCategory.Builder<EvaporationRecipe>(EvaporationRecipe.class)
                .addTypedRecipes(CreateFlares.EVAPORATION)
                .catalyst(CreateFlares.EVAPORATOR::get)
                .itemIcon(CreateFlares.EVAPORATOR.get())
                .emptyBackground(177, 93)
                .build(CreateFlares.EVAPORATION.getId(), EvaporationCategory::new);
        registration.addRecipeCategories(evaporation);
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        evaporation.registerRecipes(registration);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        evaporation.registerCatalysts(registration);
    }
}
