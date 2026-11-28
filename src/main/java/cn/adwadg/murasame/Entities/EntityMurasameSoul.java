package cn.adwadg.murasame.Entities;

import cn.adwadg.murasame.Murasame;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.UUID;

public class EntityMurasameSoul extends PathfinderMob {

    private int aliveTicks = 0;

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(
            EntityMurasameSoul.class,
            EntityDataSerializers.OPTIONAL_UUID
    );

    public static final EntityDataAccessor<Boolean> VISIBLE = SynchedEntityData.defineId(
            EntityMurasameSoul.class,
            EntityDataSerializers.BOOLEAN
    );

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Nullable
    private Player cachedOwner;
    public int hideCooldown = 0;

    public EntityMurasameSoul(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setNoAi(true);
        this.setSilent(true);
        this.setInvisible(false);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.murasame.murasame_soul");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(VISIBLE, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.entityData.get(OWNER_UUID).ifPresent(uuid ->
                tag.putUUID("OwnerUUID", uuid)
        );
        tag.putBoolean("Visible", this.entityData.get(VISIBLE));
        tag.putInt("HideCooldown", this.hideCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUUID")) {
            this.entityData.set(OWNER_UUID, Optional.of(tag.getUUID("OwnerUUID")));
        }
        if (tag.contains("Visible")) {
            this.entityData.set(VISIBLE, tag.getBoolean("Visible"));
        }
        if (tag.contains("HideCooldown")) {
            this.hideCooldown = tag.getInt("HideCooldown");
        }
    }

    public void setVisible(boolean visibility) {
        this.setInvisible(!visibility);
        this.entityData.set(VISIBLE, visibility);
    }

    public boolean isVisible() {
        return this.entityData.get(VISIBLE);
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        aliveTicks++;

        if (!this.level().isClientSide) {
            if (this.cachedOwner == null) {
                UUID ownerId = this.entityData.get(OWNER_UUID).orElse(null);
                if (ownerId != null && this.level() instanceof ServerLevel serverLevel) {
                    Player player = serverLevel.getServer().getPlayerList().getPlayer(ownerId);
                    if (player != null) {
                        this.cachedOwner = player;
                    }
                }
                if (this.cachedOwner == null && aliveTicks > 40) {
                    this.discard();
                    return;
                }
            }
            if (aliveTicks > 20) {
                if (this.cachedOwner == null || !this.cachedOwner.isAlive()) {
                    this.discard();
                    return;
                }

                if (this.distanceToSqr(this.cachedOwner) > 64.25) {
                    this.discard();
                    return;
                }
            }

            if (this.cachedOwner != null) {
                if (!this.cachedOwner.isAlive() ||
                        this.distanceToSqr(this.cachedOwner) > 4096) {
                    this.discard();
                    return;
                }
                updatePosition();
            }
        }
    }

    private void updatePosition() {
        float distance = 3.5f;
        float horizontalOffset = -2.3f;

        Vec3 position = null;
        if (cachedOwner != null) {
            position = calculateLeftFrontPosition(cachedOwner, distance, horizontalOffset);
        }

        this.setPos(position.x, position.y, position.z);

        if (cachedOwner != null) {
            this.lookAt(EntityAnchorArgument.Anchor.EYES, cachedOwner.getEyePosition());
        }
        this.hasImpulse = true;
    }

    public Vec3 calculateLeftFrontPosition(Player player, float distance, float horizontalOffset) {
        Vec3 lookVec = player.getLookAngle();

        Vec3 leftVec = new Vec3(-lookVec.z, 0, lookVec.x).normalize();

        Vec3 frontOffset = lookVec.scale(distance);
        Vec3 leftOffset = leftVec.scale(horizontalOffset);

        return player.getEyePosition()
                .add(frontOffset)
                .add(leftOffset)
                .subtract(0, this.getBbHeight() / 2, 0);
    }

    @Override
    public void setYRot(float yRot) {
        if (Float.isFinite(yRot)) {
            super.setYRot(yRot);
        } else {
            Murasame.LOGGER.error("尝试设置无效yRot: {}", yRot);
        }
    }

    @Override
    public void setXRot(float xRot) {
        if (Float.isFinite(xRot)) {
            super.setXRot(xRot);
        } else {
            Murasame.LOGGER.error("尝试设置无效xRot: {}", xRot);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        Murasame.LOGGER.warn("实体被移除 | 原因: {} | Tick: {} | 位置: {},{},{}",
                reason, aliveTicks, getX(), getY(), getZ());
        super.remove(reason);
    }

    public void setOwner(Player player) {
        this.cachedOwner = player;
        UUID uuid = player.getUUID();
        this.entityData.set(OWNER_UUID, Optional.of(uuid));
    }

    public void hideTemporarily(int ticks) {
        this.hideCooldown = ticks;
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (OWNER_UUID.equals(key)) {
            this.cachedOwner = null;
        }
        if (VISIBLE.equals(key)) {
            this.setInvisible(!this.entityData.get(VISIBLE));
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }
}
