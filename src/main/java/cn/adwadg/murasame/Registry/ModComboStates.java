package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public class ModComboStates {

    public static final ResourceLocation SPATIAL_SLASH_ID = Murasame.prefix("spatial_slash");

    public static final ComboState SPATIAL_SLASH = Registry.register(ComboStateRegistry.COMBO_STATE, SPATIAL_SLASH_ID,
            ComboState.Builder.newInstance()
                    .startAndEnd(0, 60)
                    .priority(60)
                    .speed(1.5F)
                    .next(entity -> SlashBlade.prefix("none"))
                    .nextOfTimeout(entity -> SlashBlade.prefix("none"))
                    .addHitEffect((target, attacker) -> {
                        float distance = target.distanceTo(attacker);
                        int stunTime = distance < 3 ? 40 : 25;
                        StunManager.setStun(target, stunTime);
                    })
                    .build());

    public static void init() {
    }
}
