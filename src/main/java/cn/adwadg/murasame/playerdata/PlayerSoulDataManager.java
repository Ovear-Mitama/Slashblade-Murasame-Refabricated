package cn.adwadg.murasame.playerdata;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerSoulDataManager {
    private static final Map<UUID, PlayerSoulData> playerDataMap = new HashMap<>();

    public static PlayerSoulData getOrCreatePlayerData(Player player) {
        return playerDataMap.computeIfAbsent(player.getUUID(), uuid -> new PlayerSoulData());
    }

    public static PlayerSoulData getPlayerData(Player player) {
        return playerDataMap.get(player.getUUID());
    }
}
