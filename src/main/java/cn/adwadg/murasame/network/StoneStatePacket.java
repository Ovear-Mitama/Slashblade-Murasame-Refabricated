package cn.adwadg.murasame.network;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record StoneStatePacket(ResourceLocation dimension, BlockPos pos, UUID stoneId,
                               boolean claimed) implements CustomPacketPayload {

    public static final Type<StoneStatePacket> TYPE = new Type<>(Murasame.prefix("stone_state"));

    public static final StreamCodec<ByteBuf, StoneStatePacket> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, StoneStatePacket::dimension,
            BlockPos.STREAM_CODEC, StoneStatePacket::pos,
            UUIDUtil.STREAM_CODEC, StoneStatePacket::stoneId,
            ByteBufCodecs.BOOL, StoneStatePacket::claimed,
            StoneStatePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(StoneStatePacket packet, EmbeddedBladeStoneEntity stone) {
        stone.applyClientView(packet.stoneId(), packet.claimed());
    }
}
