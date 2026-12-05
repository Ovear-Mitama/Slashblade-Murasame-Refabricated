package cn.adwadg.murasame.network;

import cn.adwadg.murasame.events.PlayerSoulHandler;
import cn.adwadg.murasame.playerdata.PlayerSoulData;
import cn.adwadg.murasame.playerdata.PlayerSoulDataManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class NetworkHandler {

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(ToggleKeyPayload.TYPE, ToggleKeyPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StoneStatePacket.TYPE, StoneStatePacket.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ToggleKeyPayload.TYPE, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
                    playerData.setShowMurasameSoul(!playerData.shouldShowMurasameSoul());
                    PlayerSoulHandler.updateSoulState(player);
                }));
    }
}
