package cn.adwadg.murasame.advancement;

import cn.adwadg.murasame.Murasame;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class ModAdvancements {
    public static final Identifier MURASAME_ADVANCEMENT_ID = Murasame.prefix("get_murasame");

    public static void grantFromStone(ServerPlayer player) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements()
                .get(MURASAME_ADVANCEMENT_ID);

        if (advancement != null) {
            AdvancementProgress progress = player.getAdvancements()
                    .getOrStartProgress(advancement);

            if (!progress.isDone()) {
                for (String criterion : progress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, criterion);
                }
            }
        }
    }
}
