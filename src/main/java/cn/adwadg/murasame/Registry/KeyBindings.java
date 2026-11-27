package cn.adwadg.murasame.Registry;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class KeyBindings {
    public static KeyMapping TOGGLE_KEY;

    public static void init() {
        TOGGLE_KEY = new KeyMapping(
                "key.murasame.toggle_soul",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_R,
                "category.murasame"
        );
    }
}
