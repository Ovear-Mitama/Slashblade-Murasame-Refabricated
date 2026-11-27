package cn.adwadg.murasame.client;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.KeyBindings;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import cn.adwadg.murasame.client.model.ModModelLayers;
import cn.adwadg.murasame.client.model.QPlayerModel;
import cn.adwadg.murasame.client.renderer.EmbeddedBladeStoneRenderer;
import cn.adwadg.murasame.client.renderer.MurasameSoulRenderer;
import cn.adwadg.murasame.network.StoneStatePacket;
import cn.adwadg.murasame.network.ToggleKeyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class MurasameClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyBindings.init();
        KeyBindingHelper.registerKeyBinding(KeyBindings.TOGGLE_KEY);

        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.Q_PLAYER, QPlayerModel::createBodyLayer);
        EntityRendererRegistry.register(ModEntities.MURASAME_SOUL, MurasameSoulRenderer::new);
        BlockEntityRendererRegistry.register(ModEntities.EMBEDDED_STONE_ENTITY, EmbeddedBladeStoneRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(StoneStatePacket.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    var client = context.client();
                    if (client.level == null || !client.level.dimension().location().equals(payload.dimension())) {
                        return;
                    }
                    if (client.level.getBlockEntity(payload.pos()) instanceof EmbeddedBladeStoneEntity stone) {
                        StoneStatePacket.handleClient(payload, stone);
                    }
                }));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }
            while (KeyBindings.TOGGLE_KEY.consumeClick()) {
                ClientPlayNetworking.send(new ToggleKeyPayload());
            }
        });
    }
}
