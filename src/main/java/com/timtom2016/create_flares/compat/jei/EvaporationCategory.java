package com.timtom2016.create_flares.compat.jei;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;
import com.timtom2016.create_flares.content.EvaporationRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

import java.text.DecimalFormat;
import java.util.List;

public class EvaporationCategory extends CreateRecipeCategory<EvaporationRecipe> {
    private static final int TEXT_COLOR = 0xFF808080;
    private static final int MACHINE_CENTER = 107;
    private static final int TICKS_PER_LEVEL = 40;
    private static final List<HeatLevel> HEAT_LEVELS = List.of(HeatLevel.NONE, HeatLevel.SMOULDERING, HeatLevel.KINDLED, HeatLevel.SEETHING);

    private final AnimatedEvaporator evaporator = new AnimatedEvaporator();
    private final AnimatedHeater heater = new AnimatedHeater();

    public EvaporationCategory(Info<EvaporationRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, EvaporationRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, recipe.hasCatalyst() ? 26 : 36, 41, recipe.getFluid());

        if (recipe.hasCatalyst())
            builder.addSlot(RecipeIngredientRole.INPUT, 45, 41)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addIngredients(recipe.getCatalyst());

        for (ProcessingOutput output : recipe.getRollableResults())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 142, 41)
                    .setBackground(getRenderedSlot(output), -1, -1)
                    .addItemStack(output.getStack())
                    .addRichTooltipCallback(addStochasticTooltip(output));

        if (!recipe.getResultFluid().isEmpty())
            addFluidSlot(builder, 142, 41, recipe.getResultFluid());

        HeatCondition required = recipe.getRequiredHeat();
        if (!required.testBlazeBurner(HeatLevel.NONE))
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 134, 71)
                    .addItemStack(AllBlocks.BLAZE_BURNER.asStack());
        if (!required.testBlazeBurner(HeatLevel.KINDLED))
            builder.addSlot(RecipeIngredientRole.CATALYST, 153, 71)
                    .addItemStack(AllItems.BLAZE_CAKE.asStack());
    }

    @Override
    protected void draw(EvaporationRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        HeatCondition required = recipe.getRequiredHeat();
        List<HeatLevel> levels = HEAT_LEVELS.stream().filter(required::testBlazeBurner).toList();
        HeatLevel heat = levels.get(AnimationTickHolder.getTicks() / TICKS_PER_LEVEL % levels.size());

        boolean heated = heat != HeatLevel.NONE;
        Font font = Minecraft.getInstance().font;

        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 22);
        (heated ? AllGuiTextures.JEI_LIGHT : AllGuiTextures.JEI_SHADOW).render(graphics, 81, 78);

        boolean optional = required == HeatCondition.NONE;
        (optional ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR).render(graphics, 4, 70);
        Component requirement = optional ? Component.translatable("create_flares.recipe.evaporation.heat_optional")
                : CreateLang.translateDirect(required.getTranslationKey());
        graphics.drawString(font, requirement, 9, 76, required.getColor(), false);

        int x = getBackground().getWidth() / 2 + 3;
        FluidStack[] fluids = recipe.getFluid().getFluids();
        heater.withHeat(heat).draw(graphics, x, 45);
        evaporator.withFluid(fluids.length == 0 ? FluidStack.EMPTY : fluids[0])
                .withGauge(HEAT_LEVELS.indexOf(heat) / (HEAT_LEVELS.size() - 1f))
                .draw(graphics, x, heated ? 61 : 81);

        int color = switch (heat) {
            case KINDLED -> HeatCondition.HEATED.getColor();
            case SEETHING -> HeatCondition.SUPERHEATED.getColor();
            default -> TEXT_COLOR;
        };
        drawCentered(graphics, font, Component.translatable("create_flares.recipe.evaporation.heat." + heat.getSerializedName()), 4, color);

        String seconds = new DecimalFormat("0.##").format(recipe.getDuration(heat) / 20f);
        int reduction = EvaporationRecipe.getTimeReduction(heat);
        drawCentered(graphics, font, reduction == 0
                ? Component.translatable("create_flares.recipe.evaporation.time", seconds)
                : Component.translatable("create_flares.recipe.evaporation.time_reduced", seconds, reduction), 14, TEXT_COLOR);
    }

    private static void drawCentered(GuiGraphics graphics, Font font, Component text, int y, int color) {
        graphics.drawString(font, text, MACHINE_CENTER - font.width(text) / 2, y, color, false);
    }
}
