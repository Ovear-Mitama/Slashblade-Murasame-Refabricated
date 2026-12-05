package cn.adwadg.murasame.Slasharts;

import cn.adwadg.murasame.Registry.ModComboStates;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public class SpatialSlashArts extends SlashArts {

    public SpatialSlashArts() {
        super(entity -> ModComboStates.SPATIAL_SLASH_ID);
    }

    @Override
    public Identifier doArts(ArtsType type, LivingEntity user) {
        Identifier result = super.doArts(type, user);
        if (result.equals(ModComboStates.SPATIAL_SLASH_ID)) {
            SpatialSlash.startSpatialSlash(user);
        }
        return result;
    }
}
