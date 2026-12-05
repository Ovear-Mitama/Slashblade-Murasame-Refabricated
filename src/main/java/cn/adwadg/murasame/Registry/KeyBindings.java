package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class KeyBindings {
    public static KeyMapping.Category CATEGORY;
    public static KeyMapping TOGGLE_KEY;

    public static void init() {
        CATEGORY = KeyMapping.Category.register(Murasame.prefix("main"));
        TOGGLE_KEY = new KeyMapping(
                "key.murasame.toggle_soul",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_R,
                CATEGORY
        );
    }
}
