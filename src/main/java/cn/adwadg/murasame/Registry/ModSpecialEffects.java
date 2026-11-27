package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Specialeffects.MurasameBlessing;
import mods.flammpfeil.slashblade.registry.SpecialEffectsRegistry;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.minecraft.core.Registry;

public class ModSpecialEffects {

    public static final SpecialEffect MURASAME_BLESSING = Registry.register(
            SpecialEffectsRegistry.SPECIAL_EFFECT,
            Murasame.prefix("murasame_blessing"),
            new MurasameBlessing());

    public static void init() {
    }
}
