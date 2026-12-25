package com.timtom2016.create_flares.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.timtom2016.create_flares.content.RedstoneValveBlock;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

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
}
