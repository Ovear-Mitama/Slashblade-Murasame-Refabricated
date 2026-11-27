package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Slasharts.SpatialSlashArts;
import mods.flammpfeil.slashblade.registry.SlashArtsRegistry;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.core.Registry;

public class ModSlashArts {

    public static final SlashArts SPATIAL_SLASH = Registry.register(SlashArtsRegistry.SLASH_ARTS,
            Murasame.prefix("spatial_slash"),
            new SpatialSlashArts());

    public static void init() {
    }
}
