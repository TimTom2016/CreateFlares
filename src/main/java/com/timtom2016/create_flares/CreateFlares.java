package com.timtom2016.create_flares;

import com.mojang.logging.LogUtils;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.timtom2016.create_flares.content.*;
import com.tterrag.registrate.Registrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(CreateFlares.MODID)
public class CreateFlares {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "create_flares";
    // Directly reference a slf4j logger
    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    public static final Registrate REGISTRATE = Registrate.create(MODID);

    // Must stay above the items: everything registered after this is added to this tab automatically
    public static final RegistryEntry<CreativeModeTab, CreativeModeTab> TAB = REGISTRATE
            .defaultCreativeTab("main", tab -> tab
                    .title(Component.translatable("itemGroup.create_flares"))
                    .icon(CreateFlares.FLARESTACK::asStack))
            .register();

    // noOcclusion: the model is not a full cube, so neighbouring faces must still render
    public static final BlockEntry<FlareStackBlock> FLARESTACK = REGISTRATE.block("flarestack", FlareStackBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntityEntry<FlareStackBlockEntity> FLARESTACK_BE = REGISTRATE
            .blockEntity("flarestack", FlareStackBlockEntity::new)
            .validBlock(FLARESTACK)
            .renderer(() -> FlareStackRenderer::new)
            .registerCapability(event -> {
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CreateFlares.FLARESTACK_BE.get(),
                        (be, side) -> side == null || side == Direction.DOWN ? be.tank.getCapability() : null);
                event.registerBlock(Capabilities.FluidHandler.BLOCK,
                        (level, pos, state, be, side) -> side == null && state.getValue(FlareStackBlock.HALF) == DoubleBlockHalf.UPPER
                                ? level.getCapability(Capabilities.FluidHandler.BLOCK, pos.below(), null) : null,
                        CreateFlares.FLARESTACK.get());
            })
            .register();

    public static final BlockEntry<FlusherBlock> FLUSHER = REGISTRATE.block("flusher", FlusherBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops()
                    .lightLevel(state -> 15))
            .item()
            .build()
            .register();

    public static final BlockEntityEntry<FlusherBlockEntity> FLUSHER_BE = REGISTRATE
            .blockEntity("flusher", FlusherBlockEntity::new)
            .validBlock(FLUSHER)
            .renderer(() -> FlusherRenderer::new)
            .registerCapability(event -> event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                    CreateFlares.FLUSHER_BE.get(), FlusherBlockEntity::getVoidHandler))
            .register();

    public static final BlockEntry<RedstoneValveBlock> REDSTONE_VALVE = REGISTRATE.block("redstone_valve", RedstoneValveBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntityEntry<RedstoneValveBlockEntity> REDSTONE_VALVE_BE = REGISTRATE
            .blockEntity("redstone_valve", RedstoneValveBlockEntity::new)
            .validBlock(REDSTONE_VALVE)
            .register();

    public static final BlockEntry<GravityWellBlock> GRAVITY_WELL = REGISTRATE.block("gravity_well", GravityWellBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntityEntry<GravityWellBlockEntity> GRAVITY_WELL_BE = REGISTRATE
            .blockEntity("gravity_well", GravityWellBlockEntity::new)
            .validBlock(GRAVITY_WELL)
            .renderer(() -> GravityWellRenderer::new)
            .registerCapability(event -> event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                    CreateFlares.GRAVITY_WELL_BE.get(), (be, side) -> be.getFluidHandler()))
            .register();

    public static final BlockEntry<EvaporatorBlock> EVAPORATOR = REGISTRATE.block("evaporator", EvaporatorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(3.0f).sound(SoundType.COPPER).noOcclusion().requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntityEntry<EvaporatorBlockEntity> EVAPORATOR_BE = REGISTRATE
            .blockEntity("evaporator", EvaporatorBlockEntity::new)
            .validBlock(EVAPORATOR)
            .renderer(() -> EvaporatorRenderer::new)
            .registerCapability(event -> {
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CreateFlares.EVAPORATOR_BE.get(),
                        (be, side) -> be.getFluidHandler());
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CreateFlares.EVAPORATOR_BE.get(),
                        (be, side) -> be.getItemHandler());
            })
            .register();

    public static final BlockEntry<ResidueTrayBlock> RESIDUE_TRAY = REGISTRATE.block("residue_tray", ResidueTrayBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())

            .item()
            .build()

            .register();

    public static final BlockEntityEntry<ResidueTrayBlockEntity> RESIDUE_TRAY_BE = REGISTRATE
            .blockEntity("residue_tray", ResidueTrayBlockEntity::new)
            .validBlock(RESIDUE_TRAY)
            .registerCapability(event -> {
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CreateFlares.RESIDUE_TRAY_BE.get(),
                        (be, side) -> be.getItemHandler());
            })
            .register();

    public static final BlockEntry<SootCollectorBlock> SOOT_COLLECTOR = REGISTRATE.block("soot_collector", SootCollectorBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntityEntry<SootCollectorBlockEntity> SOOT_COLLECTOR_BE = REGISTRATE
            .blockEntity("soot_collector", SootCollectorBlockEntity::new)
            .validBlock(SOOT_COLLECTOR)
            .registerCapability(event -> event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                    CreateFlares.SOOT_COLLECTOR_BE.get(), (be, side) -> be.getReadOnlyItems()))
            .register();

    public static final BlockEntry<MechanicalRetrieverBlock> MECHANICAL_RETRIEVER = REGISTRATE.block("mechanical_retriever", MechanicalRetrieverBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())
            .onRegister(block -> BlockStressValues.IMPACTS.register(block, Config.RETRIEVER_STRESS_IMPACT))
            .item(MechanicalRetrieverItem::new)
            .build()
            .register();

    public static final BlockEntityEntry<MechanicalRetrieverBlockEntity> MECHANICAL_RETRIEVER_BE = REGISTRATE
            .blockEntity("mechanical_retriever", MechanicalRetrieverBlockEntity::new)
            .validBlock(MECHANICAL_RETRIEVER)
            .registerCapability(event -> event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                    CreateFlares.MECHANICAL_RETRIEVER_BE.get(), (be, side) -> be.getInventory()))
            .renderer(() -> MechanicalRetrieverRenderer::new)
            .register();

    // I use this for registering for mechanical arm, so arm knows where to take the items out of and that he can even do that
    public static final RegistryEntry<ArmInteractionPointType, SootCollectorArmPoint.Type> SOOT_COLLECTOR_ARM_POINT = REGISTRATE.simple("soot_collector",
            CreateRegistries.ARM_INTERACTION_POINT_TYPE, SootCollectorArmPoint.Type::new);

    public static final ItemEntry<Item> ASH = REGISTRATE.item("ash", Item::new)
            .register();

    public static final ItemEntry<Item> SOOT = REGISTRATE.item("soot", Item::new)
            .register();

    public static final RegistryEntry<RecipeType<?>, RecipeType<EvaporationRecipe>> EVAPORATION = REGISTRATE.simple("evaporation", Registries.RECIPE_TYPE,
            () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(MODID, "evaporation")));

    public static final RegistryEntry<RecipeSerializer<?>, StandardProcessingRecipe.Serializer<EvaporationRecipe>> EVAPORATION_SERIALIZER = REGISTRATE.simple("evaporation", Registries.RECIPE_SERIALIZER,
            () -> new StandardProcessingRecipe.Serializer<>(EvaporationRecipe::new));

    public static final RegistryEntry<SoundEvent, SoundEvent> FLARE_ROAR = REGISTRATE.simple("flare_roar", Registries.SOUND_EVENT,
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "flare_roar")));

    public static final RegistryEntry<SoundEvent, SoundEvent> EVAPORATOR_BUBBLE = REGISTRATE.simple("evaporator_bubble", Registries.SOUND_EVENT,
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "evaporator_bubble")));

    public static final RegistryEntry<SoundEvent, SoundEvent> EVAPORATOR_FINISH = REGISTRATE.simple("evaporator_finish", Registries.SOUND_EVENT,
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "evaporator_finish")));

    public static final RegistryEntry<SoundEvent, SoundEvent> GRAVITY_WELL_HUM = REGISTRATE.simple("gravity_well_hum", Registries.SOUND_EVENT,
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "gravity_well_hum")));

    public static final RegistryEntry<SoundEvent, SoundEvent> GRAVITY_WELL_FULL = REGISTRATE.simple("gravity_well_full", Registries.SOUND_EVENT,
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "gravity_well_full")));

    public static final RegistryEntry<CriterionTrigger<?>, ConsumeItemTrigger> ITEM_FLUSHED = REGISTRATE.simple("item_flushed", Registries.TRIGGER_TYPE, ConsumeItemTrigger::new);

    public static final RegistryEntry<CriterionTrigger<?>, ConsumeItemTrigger> FLUID_BURNED = REGISTRATE.simple("fluid_burned", Registries.TRIGGER_TYPE, ConsumeItemTrigger::new);

    public static final RegistryEntry<CriterionTrigger<?>, PlayerTrigger> FLUID_EVAPORATED = REGISTRATE.simple("fluid_evaporated", Registries.TRIGGER_TYPE, PlayerTrigger::new);

    public static final RegistryEntry<CriterionTrigger<?>, PlayerTrigger> GRAVITY_WELL_FILLED = REGISTRATE.simple("gravity_well_filled", Registries.TRIGGER_TYPE, PlayerTrigger::new);

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public CreateFlares(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
//        modEventBus.addListener(this::commonSetup);

        // Register the item to a creative tab
//        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
    }

//    private void commonSetup(final FMLCommonSetupEvent event) {
//        // Some common setup code
//        LOGGER.info("HELLO FROM COMMON SETUP");
//
//        if (Config.logDirtBlock) LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
//
//        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);
//
//        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
//    }

    // Add the example block item to the building blocks tab
//    private void addCreative(BuildCreativeModeTabContentsEvent event) {
//        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) event.accept(EXAMPLE_BLOCK_ITEM);
//    }

//    // You can use SubscribeEvent and let the Event Bus discover methods to call
//    @SubscribeEvent
//    public void onServerStarting(ServerStartingEvent event) {
//        // Do something when the server starts
//        LOGGER.info("HELLO from server starting");
//    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
//    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//    public static class ClientModEvents {
//        @SubscribeEvent
//        public static void onClientSetup(FMLClientSetupEvent event) {
//            // Some client setup code
//            LOGGER.info("HELLO FROM CLIENT SETUP");
//            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
//        }
//    }
}
