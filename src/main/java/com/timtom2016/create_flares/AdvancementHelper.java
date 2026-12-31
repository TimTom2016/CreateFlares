package com.timtom2016.create_flares;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class AdvancementHelper {
    private static final int RANGE = 16;

    public static void forNearbyPlayers(Level level, BlockPos pos, Consumer<ServerPlayer> trigger) {
        if (level instanceof ServerLevel serverLevel)
            serverLevel.getPlayers(player -> player.distanceToSqr(pos.getCenter()) < RANGE * RANGE).forEach(trigger);
    }
}
