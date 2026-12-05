package cn.adwadg.murasame;

import cn.adwadg.murasame.Registry.ModBlocks;
import cn.adwadg.murasame.Registry.ModComboStates;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.Registry.ModSlashArts;
import cn.adwadg.murasame.Registry.ModSoundEvents;
import cn.adwadg.murasame.Registry.ModSpecialEffects;
import cn.adwadg.murasame.Specialeffects.MurasameBlessing;
import cn.adwadg.murasame.events.ModEvents;
import cn.adwadg.murasame.network.NetworkHandler;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Murasame implements ModInitializer {
    public static final String MOD_ID = "murasame";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigRegistry.INSTANCE.register(MOD_ID, net.neoforged.fml.config.ModConfig.Type.COMMON,
                cn.adwadg.murasame.config.ModConfig.SPEC);
        ModBlocks.init();
        ModSoundEvents.init();
        ModEntities.init();
        ModSpecialEffects.init();
        ModComboStates.init();
        ModSlashArts.init();
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                        Identifier.fromNamespaceAndPath("slashblade", "slashblade")))
                .register(output -> output.accept(ModBlocks.EMBEDDED_STONE_ITEM));
        NetworkHandler.init();
        MurasameBlessing.registerEvents();
        ModEvents.register();
    }

    public static Identifier prefix(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void playSound(Player player, SoundEvent sound) {
        if (!player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    sound,
                    player.getSoundSource(),
                    1.0F, 1.0F
            );
        }
    }
}
