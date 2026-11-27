package cn.adwadg.murasame.TileEntity.BlockEntity;

import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.network.StoneStatePacket;
import cn.adwadg.murasame.util.MurasameBladeHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class EmbeddedBladeStoneEntity extends BlockEntity {

    private UUID stoneId;
    private BlockPos origin;
    private String originDimension = "";
    private final Set<UUID> claimants = new HashSet<>();
    private boolean clientViewKnown;
    private boolean clientClaimed;
    private ItemStack renderBlade;

    public EmbeddedBladeStoneEntity(BlockPos pos, BlockState state) {
        super(ModEntities.EMBEDDED_STONE_ENTITY, pos, state);
    }

    public ItemStack getBladeStack() {
        return level == null ? ItemStack.EMPTY : MurasameBladeHelper.createMurasameBlade(level.registryAccess());
    }

    public ItemStack getRenderBlade() {
        if (renderBlade == null || renderBlade.isEmpty()) {
            renderBlade = getBladeStack();
        }
        return renderBlade;
    }

    private void ensureIdentity() {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        if (stoneId == null || !worldPosition.equals(origin)
                || !level.dimension().location().toString().equals(originDimension)) {
            resetForPlacement();
        }
    }

    public void resetForPlacement() {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        stoneId = UUID.randomUUID();
        origin = worldPosition.immutable();
        originDimension = level.dimension().location().toString();
        claimants.clear();
        setChanged();
    }

    public boolean hasClaimed(UUID playerId) {
        ensureIdentity();
        return claimants.contains(playerId);
    }

    public boolean tryClaim(ServerPlayer player) {
        if (!(level instanceof ServerLevel) || player.level() != level || isRemoved()) {
            return false;
        }
        ensureIdentity();
        if (!claimants.add(player.getUUID())) {
            return false;
        }
        setChanged();
        syncTo(player);
        return true;
    }

    public StoneStatePacket viewFor(ServerPlayer player) {
        ensureIdentity();
        return new StoneStatePacket(level.dimension().location(), worldPosition, stoneId, hasClaimed(player.getUUID()));
    }

    public void syncTo(ServerPlayer player) {
        if (level instanceof ServerLevel && player.level() == level && !isRemoved()
                && ServerPlayNetworking.canSend(player, StoneStatePacket.TYPE)) {
            ServerPlayNetworking.send(player, viewFor(player));
        }
    }

    public void syncTrackingPlayers() {
        if (!(level instanceof ServerLevel serverLevel) || isRemoved()) {
            return;
        }
        ensureIdentity();
        for (ServerPlayer player : serverLevel.players()) {
            if (player.blockPosition().closerThan(worldPosition, 128.0)) {
                syncTo(player);
            }
        }
    }

    public void applyClientView(UUID id, boolean claimed) {
        if (level == null || !level.isClientSide() || (stoneId != null && !stoneId.equals(id))) {
            return;
        }
        stoneId = id;
        clientClaimed = claimed;
        clientViewKnown = true;
    }

    public boolean shouldRenderBlade() {
        return clientViewKnown && !clientClaimed;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ensureIdentity();
        if (stoneId != null) {
            tag.putUUID("StoneId", stoneId);
        }
        if (origin != null) {
            tag.putLong("OriginPos", origin.asLong());
        }
        tag.putString("OriginDimension", originDimension);
        ListTag players = new ListTag();
        claimants.stream().sorted().forEach(id -> players.add(StringTag.valueOf(id.toString())));
        tag.put("ClaimedPlayers", players);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        UUID incoming = tag.hasUUID("StoneId") ? tag.getUUID("StoneId") : null;
        if (incoming != null && !incoming.equals(stoneId)) {
            clientViewKnown = false;
            clientClaimed = false;
        }
        if (incoming != null) {
            stoneId = incoming;
        }
        origin = tag.contains("OriginPos", Tag.TAG_LONG) ? BlockPos.of(tag.getLong("OriginPos")) : null;
        originDimension = tag.getString("OriginDimension");
        claimants.clear();
        for (Tag value : tag.getList("ClaimedPlayers", Tag.TAG_STRING)) {
            try {
                claimants.add(UUID.fromString(value.getAsString()));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        ensureIdentity();
        CompoundTag tag = new CompoundTag();
        if (stoneId != null) {
            tag.putUUID("StoneId", stoneId);
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void saveToItem(ItemStack stack, HolderLookup.Provider registries) {
        stack.remove(DataComponents.BLOCK_ENTITY_DATA);
    }
}
