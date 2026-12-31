package com.timtom2016.create_flares.ponder;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.content.EvaporatorBlockEntity;
import com.timtom2016.create_flares.content.FlareStackBlockEntity;
import com.timtom2016.create_flares.content.GravityWellBlockEntity;
import com.timtom2016.create_flares.content.MechanicalRetrieverBlockEntity;
import com.timtom2016.create_flares.content.RedstoneValveBlock;
import net.createmod.catnip.math.Pointing;
import net.createmod.catnip.math.VecHelper;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class FlaresPonderScenes {
    public static void flarestack(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("flarestack", "Burning Fluids using Flarestacks");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos pump = util.grid().at(3, 1, 2);
        BlockPos pipe = util.grid().at(1, 1, 2);
        BlockPos flarestack = util.grid().at(1, 2, 2);
        Selection cogs = util.select().fromTo(3, 1, 3, 5, 1, 3);

        scene.idle(10);
        scene.world().showSection(util.select().position(pipe), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(flarestack, flarestack.above()), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
                .text("The Flarestack gets rid of fluids by burning them")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flarestack, Direction.WEST));
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 2, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(2, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(cogs, Direction.DOWN);
        scene.idle(10);

        scene.overlay().showText(70)
                .text("Fluids can only be pumped in from below")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(pipe, Direction.WEST));
        scene.idle(30);
        scene.world().setKineticSpeed(cogs, 128);
        scene.world().setKineticSpeed(util.select().position(pump), -128);
        scene.world().propagatePipeChange(pump);
        scene.idle(60);

        scene.overlay().showText(80)
                .text("It keeps burning as long as there is fluid in its tank")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flarestack.above(), Direction.WEST));
        scene.idle(90);

        scene.world().setKineticSpeed(cogs, 0);
        scene.world().setKineticSpeed(util.select().position(pump), 0);
        scene.world().propagatePipeChange(pump);
        scene.idle(10);
        scene.overlay().showText(70)
                .text("Without new fluid, the fire goes out once the tank is empty")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flarestack.above(), Direction.WEST));
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void flusher(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("flusher", "Destroying Items using Flushers");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos flusher = util.grid().at(1, 1, 2);
        BlockPos beltStart = util.grid().at(4, 1, 2);
        Selection belt = util.select().fromTo(2, 1, 2, 4, 1, 4);
        ItemStack cobblestone = new ItemStack(Items.COBBLESTONE);
        ItemStack rottenFlesh = new ItemStack(Items.ROTTEN_FLESH);

        scene.idle(10);
        scene.world().showSection(util.select().position(flusher), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(60)
                .text("The Flusher destroys every item that gets into it")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flusher, Direction.WEST));
        scene.idle(70);

        scene.overlay().showText(70)
                .text("Items can be inserted from the top...")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(flusher));
        scene.idle(10);
        for (int i = 0; i < 3; i++) {
            ItemStack stack = i % 2 == 0 ? cobblestone : rottenFlesh;
            ElementLink<EntityElement> item = scene.world()
                    .createItemEntity(util.vector().centerOf(flusher.above(2)), Vec3.ZERO, stack);
            scene.idle(8);
            scene.world().modifyEntity(item, Entity::discard);
            scene.world().createItemOnBeltLike(flusher, Direction.UP, stack);
            scene.idle(14);
        }
        scene.idle(10);

        scene.world().showSection(belt, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(belt, 32);
        scene.overlay().showText(80)
                .text("...or over the two lower walls, for example with a belt")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flusher, Direction.EAST).add(0, 0.4, 0));
        for (int i = 0; i < 4; i++) {
            scene.world().createItemOnBelt(beltStart, Direction.EAST, i % 2 == 0 ? cobblestone : rottenFlesh);
            scene.idle(20);
        }
        scene.idle(50);

        scene.overlay().showOutlineWithText(util.select().position(flusher), 60)
                .text("The two higher walls and the bottom do not let items in")
                .colored(PonderPalette.RED)
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flusher, Direction.NORTH));
        scene.idle(70);

        scene.overlay().showCenteredScrollInput(flusher, Direction.NORTH, 70);
        scene.overlay().showControls(util.vector().blockSurface(flusher, Direction.NORTH), Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(70)
                .text("The animation of the burning items can be turned off on the higher walls")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flusher, Direction.NORTH));
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void redstoneValve(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone_valve", "Controlling Fluid flow using Redstone Valves");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos pump = util.grid().at(3, 1, 2);
        BlockPos valve = util.grid().at(2, 1, 2);
        BlockPos lever = util.grid().at(2, 1, 0);
        Selection cogs = util.select().fromTo(3, 1, 3, 5, 1, 3);
        Selection redstone = util.select().fromTo(2, 1, 0, 2, 1, 1);

        scene.idle(10);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 2, 2), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(cogs, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(cogs, 64);
        scene.world().setKineticSpeed(util.select().position(pump), -64);
        scene.world().propagatePipeChange(pump);

        scene.overlay().showText(70)
                .text("Without a redstone signal, the Redstone Valve does not let any fluid through")
                .attachKeyFrame()
                .pointAt(util.vector().blockSurface(valve, Direction.UP));
        scene.idle(80);

        scene.world().showSection(redstone, Direction.SOUTH);
        scene.idle(15);
        scene.world().toggleRedstonePower(redstone);
        scene.world().modifyBlock(valve, state -> state.setValue(RedstoneValveBlock.ENABLED, true), false);
        scene.world().propagatePipeChange(pump);
        scene.effects().indicateRedstone(lever);
        scene.idle(5);
        scene.overlay().showText(70)
                .text("A redstone signal opens it")
                .attachKeyFrame()
                .pointAt(util.vector().blockSurface(valve, Direction.UP));
        scene.idle(100);

        scene.world().toggleRedstonePower(redstone);
        scene.world().modifyBlock(valve, state -> state.setValue(RedstoneValveBlock.ENABLED, false), false);
        scene.world().propagatePipeChange(pump);
        scene.effects().indicateRedstone(lever);
        scene.idle(5);
        scene.overlay().showText(70)
                .text("When the signal is gone, it closes again")
                .attachKeyFrame()
                .pointAt(util.vector().blockSurface(valve, Direction.UP));
        scene.idle(80);
        scene.markAsFinished();
    }

    public static void gravityWell(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gravity_well", "Creating endless Fluids using Gravity Wells");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos well = util.grid().at(2, 1, 2);
        BlockPos inputPump = util.grid().at(3, 1, 2);
        BlockPos outputPump = util.grid().at(1, 1, 2);
        Selection inputCogs = util.select().fromTo(3, 1, 3, 5, 1, 3);
        Selection outputCogs = util.select().fromTo(1, 1, 3, 2, 1, 3);
        int buckets = Config.GRAVITY_WELL_BUCKET_THRESHOLD.get();
        int fillSteps = 40;
        FluidStack lava = new FluidStack(Fluids.LAVA, Mth.positiveCeilDiv(buckets * 1000, fillSteps));

        scene.idle(10);
        scene.world().showSection(util.select().position(well), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70)
                .text("The Gravity Well turns a large amount of fluid into an endless supply")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(well, Direction.WEST));
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 2, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(inputPump), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(inputCogs, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(inputCogs, 64);
        scene.world().setKineticSpeed(util.select().position(inputPump), -64);
        scene.world().propagatePipeChange(inputPump);
        scene.overlay().showText(70)
                .text("First, it has to be filled with a single type of fluid")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(well, Direction.WEST));
        for (int i = 0; i < fillSteps; i++) {
            scene.world().modifyBlockEntity(well, GravityWellBlockEntity.class,
                    be -> be.getFluidHandler().fill(lava, IFluidHandler.FluidAction.EXECUTE));
            scene.idle(4);
            if (i == 19)
                scene.overlay().showText(70)
                        .text("The more fluid is inside, the bigger its core gets")
                        .attachKeyFrame()
                        .placeNearTarget()
                        .pointAt(util.vector().topOf(well).add(0, 0.25, 0));
        }
        scene.idle(10);

        scene.overlay().showText(70)
                .text("Once %s Buckets are inside, the Gravity Well is full...", buckets)
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(well, Direction.WEST));
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(outputPump), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(outputCogs, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(outputCogs, 64);
        scene.world().setKineticSpeed(util.select().position(outputPump), -64);
        scene.world().propagatePipeChange(outputPump);
        scene.overlay().showText(80)
                .text("...and the fluid can be pumped out forever")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(outputPump, Direction.UP));
        scene.idle(100);

        scene.overlay().showText(90)
                .text("The fluid inside can not be changed. To use another one, break the Gravity Well and place it again")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(well, Direction.WEST));
        scene.idle(100);

        scene.world().hideSection(util.select().fromTo(4, 1, 2, 4, 2, 2), Direction.UP);
        scene.world().hideSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.UP);
        scene.world().hideSection(util.select().position(inputPump), Direction.UP);
        scene.world().hideSection(util.select().position(outputPump), Direction.UP);
        scene.world().hideSection(inputCogs, Direction.UP);
        scene.world().hideSection(outputCogs, Direction.UP);
        scene.idle(20);

        BlockPos movedPos = well.west(2);
        Selection piston = util.select().fromTo(3, 4, 2, 3, 4, 4);
        ElementLink<WorldSectionElement> pistonBody = scene.world().showIndependentSection(piston, Direction.DOWN);
        ElementLink<WorldSectionElement> pistonRod = scene.world().showIndependentSection(util.select().fromTo(2, 5, 2, 4, 5, 2), Direction.DOWN);
        ElementLink<WorldSectionElement> movedWell = scene.world().makeSectionIndependent(util.select().position(well));
        scene.world().moveSection(pistonBody, new Vec3(0, -3, 0), 0);
        scene.world().moveSection(pistonRod, new Vec3(1, -4, 0), 0);
        scene.idle(20);
        scene.overlay().showText(80)
                .text("Contraptions can move the Gravity Well, and all of its fluid stays inside")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().centerOf(movedPos));
        scene.idle(20);
        scene.world().setKineticSpeed(piston, 32);
        scene.world().moveSection(pistonRod, new Vec3(-2, 0, 0), 40);
        scene.world().moveSection(movedWell, new Vec3(-2, 0, 0), 40);
        scene.idle(40);
        scene.world().setKineticSpeed(piston, 0);
        scene.idle(35);

        scene.overlay().showControls(util.vector().topOf(movedPos).add(0, 0.5, 0), Pointing.DOWN, 30)
                .leftClick()
                .withItem(new ItemStack(Items.IRON_PICKAXE));
        scene.idle(35);
        scene.world().setBlock(well, Blocks.AIR.defaultBlockState(), false);
        scene.addInstruction(ponder -> ponder.getWorld().addBlockDestroyEffects(movedPos, CreateFlares.GRAVITY_WELL.getDefaultState()));
        scene.world().createItemEntity(util.vector().centerOf(movedPos), util.vector().of(0, 0.15, 0), CreateFlares.GRAVITY_WELL.asStack());
        scene.idle(5);
        scene.overlay().showText(80)
                .text("But if it is broken, all of the fluid is lost and it has to be filled again")
                .colored(PonderPalette.RED)
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().centerOf(movedPos));
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void evaporator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("evaporator", "Boiling away Fluids using Evaporators");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos evaporator = util.grid().at(2, 2, 2);
        BlockPos below = evaporator.below();
        BlockPos pump = util.grid().at(3, 2, 2);
        BlockPos funnel = util.grid().at(1, 2, 2);
        Selection cogs = util.select().fromTo(3, 2, 3, 5, 2, 3);
        FluidStack water = new FluidStack(Fluids.WATER, 400);
        ItemStack clay = new ItemStack(Items.CLAY_BALL);
        ItemStack slime = new ItemStack(Items.SLIME_BALL);

        scene.idle(10);
        scene.world().showSection(util.select().fromTo(below, evaporator), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70)
                .text("The Evaporator boils fluids away and keeps what is left behind")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(evaporator, Direction.WEST));
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 2, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(pump), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(cogs, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(cogs, 64);
        scene.world().setKineticSpeed(util.select().position(pump), -64);
        scene.world().propagatePipeChange(pump);
        scene.overlay().showText(70)
                .text("Fluids can be pumped in from any side")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(evaporator, Direction.WEST));
        for (int i = 0; i < 10; i++) {
            scene.world().modifyBlockEntity(evaporator, EvaporatorBlockEntity.class,
                    be -> be.getFluidHandler().fill(water, IFluidHandler.FluidAction.EXECUTE));
            scene.idle(5);
        }
        scene.world().modifyBlockEntityNBT(util.select().position(evaporator), EvaporatorBlockEntity.class,
                nbt -> nbt.putInt("Duration", 200));
        scene.idle(30);

        scene.overlay().showText(70)
                .text("After some time, the fluid turns into an item or another fluid")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(evaporator));
        scene.idle(30);
        setEvaporatorItem(scene, evaporator, EvaporatorBlockEntity.RESULT, clay);
        scene.idle(50);

        scene.world().showSection(util.select().position(funnel), Direction.EAST);
        scene.idle(15);
        setEvaporatorItem(scene, evaporator, EvaporatorBlockEntity.RESULT, ItemStack.EMPTY);
        ElementLink<EntityElement> clayItem = scene.world()
                .createItemEntity(util.vector().centerOf(funnel).subtract(0, 0.45, 0), Vec3.ZERO, clay);
        scene.overlay().showText(70)
                .text("The result can be taken out with funnels, pumps or by hand")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(funnel, Direction.WEST));
        scene.idle(80);

        scene.world().modifyEntity(clayItem, Entity::discard);
        scene.world().hideSection(util.select().position(below), Direction.NORTH);
        scene.idle(20);
        scene.world().setBlock(below, AllBlocks.BLAZE_BURNER.getDefaultState().setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.KINDLED), false);
        scene.world().showSection(util.select().position(below), Direction.SOUTH);
        scene.idle(20);
        scene.overlay().showText(80)
                .text("Heat from below makes it faster. Some fluids do not evaporate without it")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(below, Direction.WEST));
        scene.idle(90);

        scene.overlay().showControls(util.vector().blockSurface(below, Direction.NORTH), Pointing.RIGHT, 30)
                .rightClick()
                .withItem(AllItems.BLAZE_CAKE.asStack());
        scene.idle(10);
        scene.world().modifyBlock(below, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.SEETHING), false);
        scene.idle(10);
        scene.overlay().showText(70)
                .text("The gauge shows how hot it is")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(evaporator, Direction.NORTH));
        scene.idle(80);

        scene.overlay().showControls(util.vector().topOf(evaporator), Pointing.DOWN, 40)
                .rightClick()
                .withItem(new ItemStack(Items.KELP));
        scene.idle(10);
        setEvaporatorItem(scene, evaporator, EvaporatorBlockEntity.CATALYST, new ItemStack(Items.KELP));
        scene.idle(35);
        scene.overlay().showText(80)
                .text("Some recipes also need a catalyst, which gets used up")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(evaporator));
        scene.idle(40);
        setEvaporatorItem(scene, evaporator, EvaporatorBlockEntity.CATALYST, ItemStack.EMPTY);
        setEvaporatorItem(scene, evaporator, EvaporatorBlockEntity.RESULT, slime);
        scene.idle(20);
        setEvaporatorItem(scene, evaporator, EvaporatorBlockEntity.RESULT, ItemStack.EMPTY);
        scene.world().createItemEntity(util.vector().centerOf(funnel).subtract(0, 0.45, 0), Vec3.ZERO, slime);
        scene.idle(30);
        scene.markAsFinished();
    }

    public static void residueTray(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("residue_tray", "Collecting Ash using Residue Trays");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos tray = util.grid().at(2, 1, 2);
        BlockPos flusher = tray.above();
        BlockPos funnel = tray.west();
        ItemStack cobblestone = new ItemStack(Items.COBBLESTONE);
        ItemStack rottenFlesh = new ItemStack(Items.ROTTEN_FLESH);

        scene.idle(10);
        scene.world().showSection(util.select().position(tray), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70)
                .text("The Residue Tray collects the ash of burned items")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(tray, Direction.WEST));
        scene.idle(80);

        scene.world().showSection(util.select().position(flusher), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70)
                .text("It only works directly below a Flusher")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flusher, Direction.WEST));
        scene.idle(80);

        scene.overlay().showText(90)
                .text("Every item that is burned has a chance to leave some ash behind")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(flusher));
        scene.idle(10);
        for (int i = 0; i < 4; i++) {
            ItemStack stack = i % 2 == 0 ? cobblestone : rottenFlesh;
            ElementLink<EntityElement> item = scene.world()
                    .createItemEntity(util.vector().centerOf(flusher.above(2)), Vec3.ZERO, stack);
            scene.idle(8);
            scene.world().modifyEntity(item, Entity::discard);
            scene.world().createItemOnBeltLike(flusher, Direction.UP, stack);
            scene.idle(14);
        }
        scene.idle(10);

        scene.world().showSection(util.select().position(funnel), Direction.EAST);
        scene.idle(15);
        scene.world().createItemEntity(util.vector().centerOf(funnel).subtract(0.7, 0.45, 0), Vec3.ZERO, CreateFlares.ASH.asStack());
        scene.overlay().showText(70)
                .text("The ash can be taken out with funnels...")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(funnel, Direction.WEST));
        scene.idle(80);

        scene.overlay().showControls(util.vector().blockSurface(tray, Direction.NORTH), Pointing.RIGHT, 60).rightClick();
        scene.overlay().showText(60)
                .text("...or with an empty hand")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(tray, Direction.NORTH));
        scene.idle(70);

        scene.overlay().showOutlineWithText(util.select().position(tray), 80)
                .text("When the tray is full, any new ash is lost")
                .colored(PonderPalette.RED)
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(tray, Direction.WEST));
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void sootCollector(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("soot_collector", "Collecting Soot using Soot Collectors");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos flarestack = util.grid().at(1, 1, 3);
        BlockPos collector = flarestack.above(2);
        BlockPos arm = util.grid().at(2, 2, 1);
        BlockPos depot = util.grid().at(3, 1, 0);
        ItemStack soot = CreateFlares.SOOT.asStack();

        scene.idle(10);
        scene.world().showSection(util.select().fromTo(flarestack, flarestack.above()), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(collector), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70)
                .text("The Soot Collector catches the soot of a Flarestack")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(collector, Direction.WEST));
        scene.idle(80);

        scene.overlay().showText(70)
                .text("It can only be placed on top of a Flarestack")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(flarestack.above(), Direction.WEST));
        scene.idle(80);

        fillFlarestack(scene, flarestack);
        scene.idle(10);
        scene.overlay().showText(70)
                .text("While the Flarestack burns fluids, soot builds up inside")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(collector, Direction.WEST));
        scene.idle(80);

        fillFlarestack(scene, flarestack);
        scene.world().showSection(util.select().position(depot), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(arm.below(), arm), Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(util.select().position(arm), 96);
        scene.overlay().showText(110)
                .text("Funnels can not reach the soot, only Mechanical Arms can take it out...")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(arm, Direction.WEST));
        scene.idle(10);
        scene.world().instructArm(arm, ArmBlockEntity.Phase.MOVE_TO_INPUT, ItemStack.EMPTY, 0);
        scene.idle(30);
        fillFlarestack(scene, flarestack);
        scene.world().instructArm(arm, ArmBlockEntity.Phase.SEARCH_OUTPUTS, soot, -1);
        scene.idle(30);
        scene.world().instructArm(arm, ArmBlockEntity.Phase.MOVE_TO_OUTPUT, soot, 0);
        scene.idle(30);
        scene.world().createItemOnBeltLike(depot, Direction.UP, soot);
        scene.world().instructArm(arm, ArmBlockEntity.Phase.SEARCH_INPUTS, ItemStack.EMPTY, -1);
        scene.idle(30);

        fillFlarestack(scene, flarestack);
        scene.overlay().showControls(util.vector().blockSurface(collector, Direction.NORTH), Pointing.RIGHT, 60).rightClick();
        scene.overlay().showText(60)
                .text("...or you, with an empty hand")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(collector, Direction.NORTH));
        scene.idle(70);
        scene.markAsFinished();
    }

    private static void fillFlarestack(CreateSceneBuilder scene, BlockPos flarestack) {
        FluidStack lava = new FluidStack(Fluids.LAVA, Integer.MAX_VALUE);
        scene.world().modifyBlockEntity(flarestack, FlareStackBlockEntity.class,
                be -> be.tank.getPrimaryHandler().fill(lava, IFluidHandler.FluidAction.EXECUTE));
    }

    private static void setEvaporatorItem(CreateSceneBuilder scene, BlockPos evaporator, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(evaporator, EvaporatorBlockEntity.class,
                be -> ((ItemStackHandler) be.getItemHandler()).setStackInSlot(slot, stack.copy()));
    }

    public static void mechanicalRetriever(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mechanical_retriever", "Collecting Items using Mechanical Retrievers");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();

        BlockPos retriever = util.grid().at(2, 1, 2);
        BlockPos chest = util.grid().at(4, 1, 2);
        Selection retrieverSelection = util.select().position(retriever);
        Selection cogs = util.select().fromTo(2, 1, 3, 2, 1, 4);
        Vec3 filterSlot = util.vector().of(2.75, 1.19, 2);
        Vec3 modeSlot = util.vector().of(2.25, 1.19, 2);
        Vec3 storage = util.vector().topOf(chest);
        Vec3 left = util.vector().of(0.6, 1, 1.3);
        Vec3 right = util.vector().of(1.4, 1, 0.5);
        Vec3 middle = left.add(right).scale(0.5);
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack copper = new ItemStack(Items.COPPER_INGOT);
        ItemStack cobblestone = new ItemStack(Items.COBBLESTONE);

        scene.idle(10);
        scene.world().showSection(util.select().position(chest), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(storage, Pointing.DOWN, 60)
                .rightClick()
                .withItem(CreateFlares.MECHANICAL_RETRIEVER.asStack());
        scene.idle(7);
        scene.overlay().showOutline(PonderPalette.OUTPUT, chest, util.select().position(chest), 80);
        scene.overlay().showText(80)
                .text("Right-click a container with the Mechanical Retriever to select it as the storage...")
                .colored(PonderPalette.OUTPUT)
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(chest, Direction.WEST));
        scene.idle(90);

        scene.world().showSection(retrieverSelection, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(60)
                .text("...and then place it up to 5 blocks away")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(retriever, Direction.WEST));
        scene.idle(70);

        scene.world().showSection(cogs, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(retrieverSelection, 64);
        scene.world().setKineticSpeed(util.select().position(2, 1, 3), -64);
        scene.world().setKineticSpeed(util.select().position(2, 1, 4), 64);
        ElementLink<EntityElement> ironEntity = scene.world().createItemEntity(left.add(0, 2, 0), Vec3.ZERO, iron);
        ElementLink<EntityElement> copperEntity = scene.world().createItemEntity(right.add(0, 2, 0), Vec3.ZERO, copper);
        scene.idle(15);
        scene.overlay().showText(80)
                .text("With power, it sucks up the items around it...")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(middle);
        scene.idle(20);
        aimRetriever(scene, retriever, middle);
        scene.idle(30);
        scene.world().modifyEntity(ironEntity, Entity::discard);
        scene.world().modifyEntity(copperEntity, Entity::discard);
        suckItem(scene, retriever, middle, iron, left);
        suckItem(scene, retriever, middle, copper, right);
        scene.idle(12);
        aimRetriever(scene, retriever, middle);
        scene.idle(28);

        scene.overlay().showText(70)
                .text("...and shoots them into the storage")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().of(4, 1.1, 2.5));
        aimRetriever(scene, retriever, storage);
        scene.idle(30);
        throwItem(scene, retriever, storage, iron);
        throwItem(scene, retriever, storage, copper);
        aimRetriever(scene, retriever, null);
        scene.idle(35);

        scene.overlay().showFilterSlotInput(filterSlot, Direction.NORTH, 70);
        scene.overlay().showText(70)
                .text("With a filter, it only picks up matching items")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(filterSlot);
        scene.idle(20);
        scene.world().setFilterData(retrieverSelection, MechanicalRetrieverBlockEntity.class, iron);
        scene.idle(30);
        ironEntity = scene.world().createItemEntity(left.add(0, 2, 0), Vec3.ZERO, iron);
        ElementLink<EntityElement> cobblestoneEntity = scene.world().createItemEntity(right.add(0, 2, 0), Vec3.ZERO, cobblestone);
        scene.idle(20);
        aimRetriever(scene, retriever, left);
        scene.idle(30);
        scene.world().modifyEntity(ironEntity, Entity::discard);
        suckItem(scene, retriever, left, iron, left);
        scene.idle(12);
        aimRetriever(scene, retriever, storage);
        scene.idle(30);
        throwItem(scene, retriever, storage, iron);
        aimRetriever(scene, retriever, null);
        scene.idle(20);

        scene.overlay().showScrollInput(modeSlot, Direction.NORTH, 90);
        scene.overlay().showText(90)
                .text("The other slot sets if it picks up all items or only those about to despawn")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(modeSlot);
        scene.idle(100);
        scene.world().modifyEntity(cobblestoneEntity, Entity::discard);
        scene.markAsFinished();
    }

    private static void aimRetriever(CreateSceneBuilder scene, BlockPos retriever, @Nullable Vec3 target) {
        updateRetriever(scene, retriever, target, tag -> {
            tag.remove("SuckedItems");
            tag.putInt("ThrownSlot", -1);
        });
    }

    private static void suckItem(CreateSceneBuilder scene, BlockPos retriever, Vec3 target, ItemStack stack, Vec3 start) {
        updateRetriever(scene, retriever, target, tag -> {
            CompoundTag item = new CompoundTag();
            item.put("Stack", stack.save(scene.world().getHolderLookupProvider()));
            item.put("Start", VecHelper.writeNBT(start));
            ListTag items = tag.getList("SuckedItems", Tag.TAG_COMPOUND);
            items.add(item);
            tag.put("SuckedItems", items);
            tag.putInt("FlightTime", 0);
        });
    }

    private static void throwItem(CreateSceneBuilder scene, BlockPos retriever, Vec3 target, ItemStack stack) {
        updateRetriever(scene, retriever, target, tag -> {
            ItemStackHandler inventory = new ItemStackHandler(9);
            inventory.setStackInSlot(0, stack);
            tag.put("Inventory", inventory.serializeNBT(scene.world().getHolderLookupProvider()));
            tag.putInt("ThrownSlot", 0);
            tag.putInt("FlightTime", 0);
        });
        scene.idle(8);
    }

    private static void updateRetriever(CreateSceneBuilder scene, BlockPos retriever, @Nullable Vec3 target, Consumer<CompoundTag> change) {
        scene.world().modifyBlockEntity(retriever, MechanicalRetrieverBlockEntity.class, be -> {
            HolderLookup.Provider registries = scene.world().getHolderLookupProvider();
            CompoundTag tag = be.getUpdateTag(registries);
            tag.remove("Target");
            if (target != null)
                tag.put("Target", VecHelper.writeNBT(target));
            change.accept(tag);
            be.readClient(tag, registries);
        });
    }
}
