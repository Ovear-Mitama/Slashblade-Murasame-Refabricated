package cn.adwadg.murasame.Blocks;

import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import cn.adwadg.murasame.advancement.ModAdvancements;
import cn.adwadg.murasame.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Collectors;

public class EmbeddedBladeStoneBlock extends ProtectedStoneBlock implements EntityBlock {

    private static final EntityType<?>[] UNDEAD_MOBS = {
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.WITHER_SKELETON,
            EntityType.ZOMBIFIED_PIGLIN,
            EntityType.DROWNED,
            EntityType.PHANTOM,
            EntityType.WITHER,
            EntityType.ZOMBIE_VILLAGER,
            EntityType.SKELETON_HORSE,
            EntityType.ZOMBIE_HORSE
    };

    public EmbeddedBladeStoneBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EmbeddedBladeStoneEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof EmbeddedBladeStoneEntity stone) {
            stone.resetForPlacement();
            stone.syncTrackingPlayers();
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (tickLevel.getGameTime() % 20L == 0L && blockEntity instanceof EmbeddedBladeStoneEntity stone) {
                stone.syncTrackingPlayers();
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof EmbeddedBladeStoneEntity stone)
                || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.FAIL;
        }
        if (stone.hasClaimed(player.getUUID())) {
            stone.syncTo(serverPlayer);
            player.displayClientMessage(Component.translatable("message.murasame.already_claimed"), true);
            return InteractionResult.FAIL;
        }

        if (player.experienceLevel < ModConfig.GAINLEVELNEEDED.get()) {
            player.displayClientMessage(Component.translatable("message.murasame.need_level"), true);
            level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.8F, 1.0F);
            return InteractionResult.FAIL;
        }

        if (!hasKilledEnoughUndead(player)) {
            player.displayClientMessage(Component.translatable("message.murasame.need_more_undead_kills"), true);
            level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.8F, 1.0F);
            return InteractionResult.FAIL;
        }

        if (!hasEnoughPositiveBuffs(player)) {
            player.displayClientMessage(Component.translatable("message.murasame.need_more_buffs"), true);
            level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.8F, 1.0F);
            return InteractionResult.FAIL;
        }

        ItemStack blade = stone.getBladeStack();
        if (blade.isEmpty() || !stone.tryClaim(serverPlayer)) {
            return InteractionResult.FAIL;
        }

        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.2F);
        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 0.8F, 1.0F);

        if (!player.getInventory().add(blade)) {
            player.drop(blade, false);
        }

        ModAdvancements.grantFromStone(serverPlayer);

        if (ModConfig.GAINCLEANLEVEL.get()) {
            player.giveExperienceLevels(-ModConfig.GAINLEVELNEEDED.get());
        }
        return InteractionResult.SUCCESS;
    }

    private boolean hasKilledEnoughUndead(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        int totalUndeadKills = 0;
        for (EntityType<?> undead : UNDEAD_MOBS) {
            totalUndeadKills += serverPlayer.getStats().getValue(Stats.ENTITY_KILLED.get(undead));
        }
        return totalUndeadKills >= ModConfig.GAINKILLNEEDED.get();
    }

    private boolean hasEnoughPositiveBuffs(Player player) {
        List<MobEffectInstance> positiveEffects = player.getActiveEffects().stream()
                .filter(effect -> effect.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL)
                .collect(Collectors.toList());
        return positiveEffects.size() >= ModConfig.GAINEFFECTSNEEDED.get();
    }
}
