package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Slasharts.SpatialSlash;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

public class ModEvents {

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            PlayerSoulHandler.onJoin(player);
            PlayerEventHandler.onJoin(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.player;
            PlayerSoulHandler.onLeave(player);
            PlayerEventHandler.onLeave(player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PlayerEventHandler.onPlayerTick(player);
                SoundEventHandler.onPlayerTick(player);
            }
            PlayerSoulHandler.onServerTick(server);
            SpatialSlash.tick(server);
        });

        ServerLivingEntityEvents.AFTER_DEATH.register(SoundEventHandler::onLivingDeath);
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> SoundEventHandler.onRespawn(newPlayer));
        EntitySleepEvents.START_SLEEPING.register(SoundEventHandler::onStartSleeping);
        EntitySleepEvents.STOP_SLEEPING.register(SoundEventHandler::onStopSleeping);
    }
}
