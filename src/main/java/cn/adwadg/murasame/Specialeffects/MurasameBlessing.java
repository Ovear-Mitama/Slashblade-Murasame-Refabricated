package cn.adwadg.murasame.Specialeffects;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModSpecialEffects;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.registry.specialeffects.SpecialEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class MurasameBlessing extends SpecialEffect {
    private static int critCoolDown = 0;
    private static boolean isLowHP = false;
    private static float kbBoost = 0;
    private static String effectBlade = "";

    public MurasameBlessing() {
        super(50, false, false);
    }

    public static void registerEvents() {
        SlashBladeEvent.UPDATE.register(MurasameBlessing::onPlayerTick);
        SlashBladeEvent.HIT.register(MurasameBlessing::onSlashHit);
        SlashBladeEvent.DO_SLASH.register(MurasameBlessing::onSlash);
    }

    private static void onPlayerTick(SlashBladeEvent.UpdateEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getEquipmentSlot() != EquipmentSlot.MAINHAND) {
            return;
        }
        if (critCoolDown != 0) {
            critCoolDown -= 1;
        }
        isLowHP = player.getHealth() <= player.getMaxHealth() * 0.4f;
        kbBoost = 2f - player.getHealth() / player.getMaxHealth() * 2f;

        int level = player.experienceLevel;
        if (SpecialEffect.isEffective(ModSpecialEffects.MURASAME_BLESSING, level)) {
            effectBlade = event.getSlashBladeState().getTranslationKey();
            if (effectBlade.equals("item.murasame.murasamemaru_awakened")) {
                if (!player.hasEffect(MobEffects.RESISTANCE)) {
                    player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 2, false, false));
                }
                if (!player.hasEffect(MobEffects.REGENERATION)) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 1, false, false));
                }
                if (!player.hasEffect(MobEffects.STRENGTH)) {
                    player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 1, false, false));
                }
            }
        }
    }

    private static void onSlashHit(SlashBladeEvent.HitEvent event) {
        int level;
        LivingEntity target = event.getTarget();
        if (event.getUser() instanceof Player player) {
            level = player.experienceLevel;
        } else {
            level = 50;
        }
        if (SpecialEffect.isEffective(ModSpecialEffects.MURASAME_BLESSING, level) && isLowHP
                && effectBlade.equals("item.murasame.murasamemaru_awakened")) {
            applyKnockback(event.getUser(), target, kbBoost);
        }
    }

    private static void onSlash(SlashBladeEvent.DoSlashEvent event) {
        Murasame.LOGGER.debug("Event user:{}", event.getUser().getType());
        int level;
        if (event.getUser() instanceof Player player) {
            level = player.experienceLevel;
        } else {
            level = 50;
        }
        if (SpecialEffect.isEffective(ModSpecialEffects.MURASAME_BLESSING, level)) {
            if (critCoolDown == 0 && isLowHP && effectBlade.equals("item.murasame.murasamemaru_awakened")) {
                event.getSlashBladeState().setColorCode(8388736);
                event.setCritical(true);
                event.setDamage(event.getDamage() + event.getDamage() * 0.5f);
                critCoolDown = 200;
            } else if (effectBlade.equals("item.murasame.murasamemaru")
                    || effectBlade.equals("item.murasame.murasamemaru_awakened")) {
                event.getSlashBladeState().setColorCode(0xFF3333FF);
            }
        }
    }

    public static void applyKnockback(LivingEntity attacker, LivingEntity target, float strength) {
        Vec3 direction = new Vec3(
                target.getX() - attacker.getX(),
                0,
                target.getZ() - attacker.getZ()
        );

        if (direction.length() > 0) {
            direction = direction.normalize();
        } else {
            direction = new Vec3(
                    (Math.random() - 0.5) * 2,
                    0,
                    (Math.random() - 0.5) * 2
            ).normalize();
        }
        target.setDeltaMovement(
                target.getDeltaMovement().x + direction.x * strength,
                target.getDeltaMovement().y + 0.3,
                target.getDeltaMovement().z + direction.z * strength
        );

        target.hurtMarked = true;
    }
}
