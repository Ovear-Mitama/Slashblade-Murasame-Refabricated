package cn.adwadg.murasame.Slasharts;

import cn.adwadg.murasame.Registry.ModComboStates;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class SpatialSlashArts extends SlashArts {

    public SpatialSlashArts() {
        super(entity -> ModComboStates.SPATIAL_SLASH_ID);
    }

    @Override
    public ResourceLocation doArts(ArtsType type, LivingEntity user) {
        ResourceLocation result = super.doArts(type, user);
        if (result.equals(ModComboStates.SPATIAL_SLASH_ID)) {
            SpatialSlash.startSpatialSlash(user);
        }
        return result;
    }
}
