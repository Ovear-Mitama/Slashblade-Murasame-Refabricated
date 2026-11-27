package cn.adwadg.murasame.network;

import cn.adwadg.murasame.Murasame;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleKeyPayload() implements CustomPacketPayload {
    public static final Type<ToggleKeyPayload> TYPE = new Type<>(Murasame.prefix("toggle_soul"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleKeyPayload> CODEC =
            StreamCodec.unit(new ToggleKeyPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
