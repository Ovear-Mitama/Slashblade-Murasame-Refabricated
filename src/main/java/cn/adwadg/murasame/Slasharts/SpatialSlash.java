package cn.adwadg.murasame.Slasharts;

import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class SpatialSlash {

    private static final WeakHashMap<LivingEntity, Vec3> frozenEntities = new WeakHashMap<>();
    private static final WeakHashMap<LivingEntity, Vec3> playerOriginalSpeeds = new WeakHashMap<>();
    private static final Map<UUID, Long> active = new HashMap<>();

    public static void startSpatialSlash(LivingEntity entity) {
        if (entity.level().isClientSide()) return;
        active.put(entity.getUUID(), entity.level().getGameTime());
        doSpatialSlash(entity);
        entity.setDeltaMovement(Vec3.ZERO);
        executeSingleSlash(entity, 0, 1.0F);
    }

    public static void tick(MinecraftServer server) {
        if (active.isEmpty()) return;
        Iterator<Map.Entry<UUID, Long>> iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                iterator.remove();
                continue;
            }
            long elapsed = player.level().getGameTime() - entry.getValue();
            switch ((int) elapsed) {
                case 2 -> executeSingleSlash(player, 72, 1.1F);
                case 4 -> executeSingleSlash(player, 144, 1.2F);
                case 6 -> executeSingleSlash(player, 216, 1.1F);
                case 8 -> executeSingleSlash(player, 288, 1.0F);
                case 10 -> executeSingleSlash(player, 36, 1.3F);
                case 12 -> executeSingleSlash(player, 108, 1.4F);
                case 14 -> executeSingleSlash(player, 180, 1.5F);
                case 16 -> executeSingleSlash(player, 252, 1.4F);
                case 18 -> executeSingleSlash(player, 324, 1.3F);
                case 25 -> releaseSpatialHold(player);
                case 40 -> {
                    player.setDeltaMovement(player.getDeltaMovement().scale(2.0));
                    iterator.remove();
                }
                default -> {
                }
            }
        }
    }

    public static void doSpatialSlash(LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        ServerLevel level = (ServerLevel) entity.level();
        Vec3 center = entity.position();

        AABB area = new AABB(center.x - 8, center.y - 4, center.z - 8,
                center.x + 8, center.y + 4, center.z + 8);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area);

        playerOriginalSpeeds.put(entity, entity.getDeltaMovement());

        Vec3 currentMovement = entity.getDeltaMovement();
        entity.setDeltaMovement(new Vec3(
                currentMovement.x * 0.4,
                currentMovement.y,
                currentMovement.z * 0.4
        ));

        for (LivingEntity target : entities) {
            if (target != entity && target.isAlive()) {
                frozenEntities.put(target, target.getDeltaMovement());
                target.setDeltaMovement(Vec3.ZERO);
            }
        }

        SpatialParticleEffects.createTimeFreezeEffect(entity);
    }

    public static void releaseSpatialHold(LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        SpatialParticleEffects.createTimeResumeEffect(entity);

        for (LivingEntity target : frozenEntities.keySet()) {
            if (target != null && target.isAlive()) {
                Vec3 originalMovement = frozenEntities.get(target);
                if (originalMovement != null) {
                    target.setDeltaMovement(originalMovement);
                }
                target.setNoGravity(false);
            }
        }
        frozenEntities.clear();

        Vec3 originalSpeed = playerOriginalSpeeds.get(entity);
        if (originalSpeed != null) {
            entity.setDeltaMovement(originalSpeed);
        }
        playerOriginalSpeeds.remove(entity);
    }

    public static void executeSingleSlash(LivingEntity entity, float angle, float power) {
        if (entity.level().isClientSide()) return;

        AttackManager.doSlash(entity, angle, Vec3.ZERO, true, false, power);
    }
}
