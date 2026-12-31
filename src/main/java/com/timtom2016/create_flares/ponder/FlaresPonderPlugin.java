package com.timtom2016.create_flares.ponder;

import com.timtom2016.create_flares.CreateFlares;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class FlaresPonderPlugin implements PonderPlugin {
    @Override
    public @NotNull String getModId() {
        return CreateFlares.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.addStoryBoard(CreateFlares.FLARESTACK.getId(), "flarestack", FlaresPonderScenes::flarestack);
        helper.addStoryBoard(CreateFlares.FLUSHER.getId(), "flusher", FlaresPonderScenes::flusher);
        helper.addStoryBoard(CreateFlares.REDSTONE_VALVE.getId(), "redstone_valve", FlaresPonderScenes::redstoneValve);
        helper.addStoryBoard(CreateFlares.GRAVITY_WELL.getId(), "gravity_well", FlaresPonderScenes::gravityWell);
        helper.addStoryBoard(CreateFlares.EVAPORATOR.getId(), "evaporator", FlaresPonderScenes::evaporator);
        helper.addStoryBoard(CreateFlares.RESIDUE_TRAY.getId(), "residue_tray", FlaresPonderScenes::residueTray);
        helper.addStoryBoard(CreateFlares.SOOT_COLLECTOR.getId(), "soot_collector", FlaresPonderScenes::sootCollector);
        helper.addStoryBoard(CreateFlares.MECHANICAL_RETRIEVER.getId(), "mechanical_retriever", FlaresPonderScenes::mechanicalRetriever);
    }
}
