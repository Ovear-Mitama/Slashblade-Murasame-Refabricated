package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModSoundEvents;
import cn.adwadg.murasame.util.MurasameEvolutionTracker;
import cn.sh1rocu.slashblade.api.extension.EntityExtension;
import mods.flammpfeil.slashblade.capability.slashblade.CapabilitySlashBlade;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class SoundEventHandler {
    private static final Random random = new Random();
    private static final Map<UUID, Boolean> wasInCombat = new HashMap<>();
    private static final Map<UUID, Integer> lowHpCooldown = new HashMap<>();
    private static final Map<UUID, Integer> frightenedCooldown = new HashMap<>();
    private static final Map<UUID, Vec3> lastPlayerPositions = new HashMap<>();
    private static final Map<UUID, Integer> afkCooldowns = new HashMap<>();

    private static boolean isHoldingAwakenedMurasame(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof ItemSlashBlade) {
                return CapabilitySlashBlade.getBladeState(stack)
                        .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                        .orElse(false);
            }
        }
        return false;
    }

    public static void onStartSleeping(LivingEntity entity, BlockPos pos) {
        if (!(entity instanceof Player player)) {
            return;
        }
        Level level = player.level();
        long time = level.getOverworldClockTime() % 24000;
        if (time >= 13000 && time < 23000 && isHoldingAwakenedMurasame(player)) {
            Murasame.playSound(player, ModSoundEvents.MURASAME_NIGHT);
        }
    }

    public static void onStopSleeping(LivingEntity entity, BlockPos pos) {
        if (!(entity instanceof Player player)) {
            return;
        }
        if (isHoldingAwakenedMurasame(player)) {
            SoundEvent sound = random.nextBoolean() ?
                    ModSoundEvents.MURASAME_MORNING :
                    ModSoundEvents.MURASAME_MORNING2;
            Murasame.playSound(player, sound);
        }
        checkHands(player);
    }

    private static void checkHands(Player player) {
        checkHand(player, InteractionHand.MAIN_HAND);
        checkHand(player, InteractionHand.OFF_HAND);
    }

    private static void checkHand(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (MurasameEvolutionTracker.isValidBlade(stack)) {
            MurasameEvolutionTracker.checkEvolution(player, stack);
        }
    }

    public static void onPlayerTick(ServerPlayer player) {
        UUID playerId = player.getUUID();

        if (isHoldingAwakenedMurasame(player)) {
            if (player.getHealth() < player.getMaxHealth() * 0.4f) {
                int cooldown = lowHpCooldown.getOrDefault(playerId, 0);
                if (cooldown <= 0) {
                    Murasame.playSound(player, ModSoundEvents.MURASAME_LOWHP);
                    lowHpCooldown.put(playerId, 600);
                } else {
                    lowHpCooldown.put(playerId, cooldown - 1);
                }
            } else {
                lowHpCooldown.remove(playerId);
            }

            boolean inCombat = player.getLastHurtByMob() != null &&
                    player.tickCount - player.getLastHurtByMobTimestamp() < 100;

            if (player.getHealth() < player.getMaxHealth() * 0.2f &&
                    wasInCombat.getOrDefault(playerId, false) &&
                    !inCombat) {

                int cooldown = frightenedCooldown.getOrDefault(playerId, 0);
                if (cooldown <= 0) {
                    Murasame.playSound(player, ModSoundEvents.MURASAME_FRIGHTENED);
                    frightenedCooldown.put(playerId, 1200);
                }
            }
            wasInCombat.put(playerId, inCombat);
        }
        checkAfkState(player);
    }

    private static void checkAfkState(Player player) {
        if (!isHoldingAwakenedMurasame(player)) {
            ((EntityExtension) player).sb$getPersistentData().putInt("MurasameAfkTicks", 0);
            return;
        }
        UUID playerId = player.getUUID();
        Vec3 currentPos = player.position();
        Vec3 lastPos = lastPlayerPositions.get(playerId);
        if (!currentPos.equals(lastPos)) {
            lastPlayerPositions.put(playerId, currentPos);
            ((EntityExtension) player).sb$getPersistentData().putInt("MurasameAfkTicks", 0);
            return;
        }
        int afkTicks = ((EntityExtension) player).sb$getPersistentData().getIntOr("MurasameAfkTicks", 0) + 1;
        ((EntityExtension) player).sb$getPersistentData().putInt("MurasameAfkTicks", afkTicks);
        if (afkTicks >= 200 && afkCooldowns.getOrDefault(playerId, 0) <= 0) {
            SoundEvent sound = random.nextBoolean() ?
                    ModSoundEvents.MURASAME_AFK :
                    ModSoundEvents.MURASAME_AFK2;

            Murasame.playSound(player, sound);
            afkCooldowns.put(playerId, 600);
            ((EntityExtension) player).sb$getPersistentData().putInt("MurasameAfkTicks", 0);
        }
        afkCooldowns.computeIfPresent(playerId, (k, v) -> v > 0 ? v - 1 : 0);
    }

    public static void onBladeToss(Player player, ItemStack stack) {
        if (stack.getItem() instanceof ItemSlashBlade &&
                CapabilitySlashBlade.getBladeState(stack)
                        .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                        .orElse(false)) {
            Murasame.playSound(player, ModSoundEvents.MURASAME_DROP);
        }
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof Player player &&
                isHoldingAwakenedMurasame(player) &&
                entity.getMaxHealth() >= 300) {
            Murasame.playSound(player, ModSoundEvents.MURASAME_AFTER_BOSS);
        }
    }

    public static void onRespawn(ServerPlayer player) {
        if (isHoldingAwakenedMurasame(player)) {
            Murasame.playSound(player, ModSoundEvents.MURASAME_COMFORT);
        }
    }
}
