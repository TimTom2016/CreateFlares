package com.timtom2016.create_flares;

import com.simibubi.create.Create;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

public class CreateFlaresPartialModels {
    public static final PartialModel GRAVITY_WELL_CORE = block("gravity_well_core");
    public static final PartialModel RETRIEVER_NOZZLE = PartialModel.of(Create.asResource("block/nozzle/block"));

    private static PartialModel block(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateFlares.MODID, "block/" + path));
    }

    public static void init() {
    }
}
