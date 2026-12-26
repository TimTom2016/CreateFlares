package com.timtom2016.create_flares;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class ModTags {
    public static final TagKey<Fluid> NOT_BURNABLE = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateFlares.MODID,"not_burnable"));
    public static final TagKey<Fluid> GRAVITY_WELL_ALLOW = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateFlares.MODID, "gravity_well/allow"));
    public static final TagKey<Fluid> GRAVITY_WELL_DENY = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateFlares.MODID, "gravity_well/deny"));
}
