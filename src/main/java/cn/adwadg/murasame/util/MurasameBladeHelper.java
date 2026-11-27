package cn.adwadg.murasame.util;

import cn.adwadg.murasame.Murasame;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

public final class MurasameBladeHelper {

    public static final ResourceKey<SlashBladeDefinition> MURASAME = ResourceKey.create(
            SlashBladeDefinition.REGISTRY_KEY, Murasame.prefix("murasamemaru"));

    private MurasameBladeHelper() {
    }

    public static ItemStack createMurasameBlade(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(SlashBladeDefinition.REGISTRY_KEY)
                .get(MURASAME)
                .map(holder -> holder.value().getBlade())
                .orElse(ItemStack.EMPTY);
    }
}
