package cn.adwadg.murasame.events;

import cn.adwadg.murasame.Registry.ModSoundEvents;
import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.playerdata.PlayerSoulData;
import cn.adwadg.murasame.playerdata.PlayerSoulDataManager;
import mods.flammpfeil.slashblade.capability.slashblade.CapabilitySlashBlade;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class PlayerEventHandler {
    private static final Map<UUID, ItemStack> lastHeldBlades = new HashMap<>();
    private static final Random random = new Random();

    public static void onJoin(ServerPlayer player) {
        lastHeldBlades.put(player.getUUID(), ItemStack.EMPTY);
    }

    public static void onLeave(ServerPlayer player) {
        lastHeldBlades.remove(player.getUUID());
    }

    public static void onPlayerTick(ServerPlayer player) {
        checkWeaponSwitch(player);
        CapabilitySlashBlade.getBladeState(player.getMainHandItem()).ifPresent(state -> {
            if ("item.murasame.murasamemaru".equals(state.getTranslationKey())
                    || "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey())) {
                if (state.getColorCode() != 0xFF3333FF) {
                    state.setColorCode(0xFF3333FF);
                }
            }
        });
    }

    private static void checkWeaponSwitch(ServerPlayer player) {
        UUID playerId = player.getUUID();
        ItemStack currentBlade = findAwakenedMurasame(player);
        ItemStack lastBlade = lastHeldBlades.getOrDefault(playerId, ItemStack.EMPTY);

        boolean wasHolding = isAwakenedMurasame(lastBlade);
        boolean isHolding = isAwakenedMurasame(currentBlade);

        if (wasHolding != isHolding) {
            Vec3 lookVec = player.getLookAngle().normalize();
            Vec3 rightVec = new Vec3(-lookVec.z, 0, lookVec.x).normalize();

            double x = player.getX() + lookVec.x * 3.5 - rightVec.x * 2.3;
            double y = player.getY() + player.getEyeHeight() + 0.5 + lookVec.y * 3.5;
            double z = player.getZ() + lookVec.z * 3.5 - rightVec.z * 2.3;

            PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
            if (playerData.shouldShowMurasameSoul()) {
                spawnSpawnEffect(player.serverLevel(), x, y, z);
            }

            final SoundEvent[] SWITCH_SOUNDS = {
                    ModSoundEvents.MURASAME_SWITCH,
                    ModSoundEvents.MURASAME_SWITCH2,
                    ModSoundEvents.MURASAME_SWITCH3,
                    ModSoundEvents.MURASAME_SWITCH4,
                    ModSoundEvents.MURASAME_SWITCH5,
                    ModSoundEvents.MURASAME_SWITCH6,
                    ModSoundEvents.MURASAME_SWITCH7,
                    ModSoundEvents.MURASAME_SWITCH8,
                    ModSoundEvents.MURASAME_SWITCH9
            };

            SoundEvent sound = SWITCH_SOUNDS[random.nextInt(SWITCH_SOUNDS.length)];

            if (isHolding) {
                Murasame.playSound(player, sound);
            }
            if (playerData.shouldShowMurasameSoul()) {
                Murasame.playSound(player, SoundEvents.EXPERIENCE_ORB_PICKUP);
            }
        }
        lastHeldBlades.put(playerId, currentBlade);
    }

    private static ItemStack findAwakenedMurasame(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (isAwakenedMurasame(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isAwakenedMurasame(ItemStack stack) {
        return stack.getItem() instanceof ItemSlashBlade &&
                CapabilitySlashBlade.getBladeState(stack)
                        .map(state -> "item.murasame.murasamemaru_awakened".equals(state.getTranslationKey()))
                        .orElse(false);
    }

    public static void spawnSpawnEffect(ServerLevel level, double x, double y, double z) {
        for (int i = 0; i < 36; i++) {
            double angle = Math.toRadians(i * 10);
            double speed = 0.4;

            double dx = Math.cos(angle) * speed;
            double dz = Math.sin(angle) * speed;

            level.sendParticles(
                    ParticleTypes.POOF,
                    x, y, z,
                    4,
                    dx, 0.05, dz,
                    0.1
            );
        }
    }
}
