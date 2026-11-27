package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents {

    public static final SoundEvent MURASAME_YELL = register("murasame_yell");
    public static final SoundEvent MURASAME_TOUCH = register("murasame_touch");
    public static final SoundEvent MURASAME_NO = register("murasame_no");
    public static final SoundEvent MURASAME_NIGHT = register("murasame_night");
    public static final SoundEvent MURASAME_MORNING2 = register("murasame_morning2");
    public static final SoundEvent MURASAME_MORNING = register("murasame_morning");
    public static final SoundEvent MURASAME_LOWHP = register("murasame_lowhp");
    public static final SoundEvent MURASAME_GREETING = register("murasame_greeting");
    public static final SoundEvent MURASAME_FRIGHTENED = register("murasame_frightened");
    public static final SoundEvent MURASAME_DROP = register("murasame_drop");
    public static final SoundEvent MURASAME_COMFORT = register("murasame_comfort");
    public static final SoundEvent MURASAME_AFTER_BOSS = register("murasame_after_boss");
    public static final SoundEvent MURASAME_AFK = register("murasame_afk");
    public static final SoundEvent MURASAME_AFK2 = register("murasame_afk2");
    public static final SoundEvent MURASAME_SWITCH = register("murasame_switch");
    public static final SoundEvent MURASAME_SWITCH2 = register("murasame_switch2");
    public static final SoundEvent MURASAME_SWITCH3 = register("murasame_switch3");
    public static final SoundEvent MURASAME_SWITCH4 = register("murasame_switch4");
    public static final SoundEvent MURASAME_SWITCH5 = register("murasame_switch5");
    public static final SoundEvent MURASAME_SWITCH6 = register("murasame_switch6");
    public static final SoundEvent MURASAME_SWITCH7 = register("murasame_switch7");
    public static final SoundEvent MURASAME_SWITCH8 = register("murasame_switch8");
    public static final SoundEvent MURASAME_SWITCH9 = register("murasame_switch9");

    private static SoundEvent register(String name) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, Murasame.prefix(name),
                SoundEvent.createVariableRangeEvent(Murasame.prefix(name)));
    }

    public static void init() {
    }
}
