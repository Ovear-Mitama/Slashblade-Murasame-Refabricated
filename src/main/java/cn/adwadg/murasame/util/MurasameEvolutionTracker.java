package cn.adwadg.murasame.util;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModSoundEvents;
import cn.adwadg.murasame.config.ModConfig;
import mods.flammpfeil.slashblade.capability.slashblade.CapabilitySlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class MurasameEvolutionTracker {

    private static final String EVOLVED_TAG = "murasame_evolved";

    public static void checkEvolution(Player player, ItemStack stack) {
        if (!isValidBlade(stack)) {
            return;
        }

        CapabilitySlashBlade.getBladeState(stack).ifPresent(state -> {
            int kills = state.getKillCount();
            int souls = state.getProudSoulCount();

            if (kills >= ModConfig.EVKILLNEEDED.get() && souls >= ModConfig.EVPSNEEDED.get()) {
                evolveBlade(player, stack, state);
            }
        });
    }

    private static void evolveBlade(Player player, ItemStack stack, ISlashBladeState state) {
        ListTag se = new ListTag();
        se.add(StringTag.valueOf("murasame:murasame_blessing"));

        state.setModel(Murasame.prefix("models/murasame/murasamemaru_awakened.obj"));
        state.setTexture(Murasame.prefix("models/murasame/murasamemaru_awakened.png"));
        state.setColorCode(0xFF3333FF);
        state.setBaseAttackModifier(40.0f);
        state.setTranslationKey("item.murasame.murasamemaru_awakened");
        state.setSlashArtsKey(Murasame.prefix("spatial_slash"));
        state.setSpecialEffects(se);

        stack.enchant(enchantment(player, Enchantments.SHARPNESS), 15);
        stack.enchant(enchantment(player, Enchantments.FIRE_ASPECT), 3);
        stack.enchant(enchantment(player, Enchantments.UNBREAKING), 10);
        stack.enchant(enchantment(player, Enchantments.POWER), 10);
        stack.enchant(enchantment(player, Enchantments.SMITE), 25);
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable("item.murasame.murasamemaru_awakened"));

        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(EVOLVED_TAG, true));

        Murasame.playSound(player, ModSoundEvents.MURASAME_GREETING);

        player.sendSystemMessage(Component.translatable("message.murasame.evolved"));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.5F, 1.2F);
    }

    private static Holder<Enchantment> enchantment(Player player, ResourceKey<Enchantment> key) {
        return player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    public static boolean isValidBlade(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade &&
                !isEvolved(stack) &&
                CapabilitySlashBlade.getBladeState(stack)
                        .map(state -> "item.murasame.murasamemaru".equals(state.getTranslationKey()))
                        .orElse(false);
    }

    private static boolean isEvolved(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBooleanOr(EVOLVED_TAG, false);
    }
}
