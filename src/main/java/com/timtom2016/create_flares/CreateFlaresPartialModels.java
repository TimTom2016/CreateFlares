package com.timtom2016.create_flares;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

public class CreateFlaresPartialModels {
    public static final PartialModel GRAVITY_WELL_CORE = block("gravity_well_core");

    private static PartialModel block(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateFlares.MODID, "block/" + path));
    }

    public static void init() {
    }
}
