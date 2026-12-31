package com.timtom2016.create_flares;

import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;


@EventBusSubscriber(modid = CreateFlares.MODID)
public class Config {

    private static final ModConfigSpec.Builder SERVER = new ModConfigSpec.Builder();

    static {
        SERVER.push("flarestack");
    }

    public static final ModConfigSpec.IntValue BURN_PER_TICK = SERVER.comment("Fluid burned per tick (mB)").defineInRange("burnPerTick", 50, 1, 1000);

    public static final ModConfigSpec.IntValue TANK_CAPACITY = SERVER.comment("Tank size (mB)").defineInRange("tankCapacity", 5000, 1000, 100000);

    public enum DeniedFluids implements TranslatableEnum {
        ALL, TAG, NONE;

        public @NotNull Component getTranslatedName() {
            return Component.translatable("create_flares.denied_fluids." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final ModConfigSpec.EnumValue<DeniedFluids> DENIED_FLUIDS = SERVER
            .comment("Which fluids the flarestack refuses to burn",
                    "ALL: refuses every fluid",
                    "TAG: refuses fluids in the tag create_flares:not_burnable",
                    "NONE: burns every fluid")
            .defineEnum("deniedFluids", DeniedFluids.NONE);

    static {
        SERVER.pop();
    }

    static {
        SERVER.push("gravity_well");
    }

    public static final ModConfigSpec.IntValue GRAVITY_WELL_BUCKET_THRESHOLD = SERVER.comment("Buckets needed before the gravity well gives endless fluid").defineInRange("bucketThreshold", 10000, 1, 100000);
    public static final ModConfigSpec.IntValue GRAVITY_WELL_OUTPUT_PER_TICK = SERVER.comment("Maximum fluid output per tick (mB)").defineInRange("outputPerTick", 1000, 1, 50000);

    public enum GravityWellFluidMode implements TranslatableEnum {
        ALLOW_ALL, DENY_ALL, ALLOW_BY_TAG, DENY_BY_TAG;

        public @NotNull Component getTranslatedName() {
            return Component.translatable("create_flares.gravity_well_fluid_mode." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final ModConfigSpec.EnumValue<GravityWellFluidMode> GRAVITY_WELL_FLUID_MODE = SERVER
            .comment("Which fluids can be put into the gravity well",
                    "ALLOW_ALL: every fluid",
                    "DENY_ALL: no fluid",
                    "ALLOW_BY_TAG: only fluids in the tag create_flares:gravity_well/allow",
                    "DENY_BY_TAG: every fluid except those in the tag create_flares:gravity_well/deny")
            .defineEnum("fluidMode", GravityWellFluidMode.ALLOW_BY_TAG);

    static {
        SERVER.pop();
    }

    static {
        SERVER.push("evaporator");
    }

    public static final ModConfigSpec.IntValue EVAPORATOR_PASSIVE_REDUCTION = SERVER.comment("How much shorter evaporating takes with passive heat (%)").defineInRange("passiveTimeReduction", 20, 0, 99);
    public static final ModConfigSpec.IntValue EVAPORATOR_HEATED_REDUCTION = SERVER.comment("How much shorter evaporating takes when heated (%)").defineInRange("heatedTimeReduction", 50, 0, 99);
    public static final ModConfigSpec.IntValue EVAPORATOR_SUPERHEATED_REDUCTION = SERVER.comment("How much shorter evaporating takes when super-heated (%)").defineInRange("superheatedTimeReduction", 75, 0, 99);

    static {
        SERVER.pop();
    }

    static {
        SERVER.push("residue_tray");
    }

    public static final ModConfigSpec.IntValue ASH_RESIDUE_CHANCE = SERVER.comment("Average ash per burned item (%)").defineInRange("residueChance", 5, 0, 100);

    static {
        SERVER.pop();
    }

    static {
        SERVER.push("soot_collector");
    }

    public static final ModConfigSpec.IntValue SOOT_RESIDUE_CHANCE = SERVER.comment("Average soot per burned bucket (%)").defineInRange("residueChance", 10, 0, 100);

    static {
        SERVER.pop();
    }

    static {
        SERVER.push("mechanical_retriever");
    }

    public static final ModConfigSpec.DoubleValue RETRIEVER_STRESS_IMPACT = SERVER.comment("Stress impact, gets multiplied by the speed (RPM)").defineInRange("stressImpact", 2.0, 0.0, 1024.0);

    static {
        SERVER.pop();
    }

    static final ModConfigSpec SERVER_SPEC = SERVER.build();

    private static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SHOW_SMOKE = CLIENT
            .comment("Show campfire smoke above burning flarestacks")
            .define("showSmoke", true);
    public static final ModConfigSpec.DoubleValue SOUND_VOLUME = CLIENT
            .comment("Volume of the flarestack")
            .defineInRange("soundVolume", 1.0, 0.0, 1.0);

    static final ModConfigSpec CLIENT_SPEC = CLIENT.build();


    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
    }
}
