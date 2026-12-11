package com.itmecasey.thoroughenderstorage.block;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.FrequencyKey;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.version.PlatformBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Shared base BlockEntity for Ender Chests and Ender Tanks, managing Scope, Owner/Team, and 3-Color Code.
 */
public abstract class AbstractEnderStorageBlockEntity extends PlatformBlockEntity {

    private StorageScope scope = StorageScope.PUBLIC;
    private String ownerId = "";
    private String ownerName = "";
    private ColorCode colorCode = ColorCode.DEFAULT;

    protected AbstractEnderStorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract StorageTier getTier();

    public StorageScope getScope() {
        return scope;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public ColorCode getColorCode() {
        return colorCode;
    }

    public FrequencyKey getFrequencyKey() {
        return new FrequencyKey(scope, ownerId, colorCode);
    }

    public void setPlacedBy(ServerPlayer player) {
        this.ownerId = player.getUUID().toString();
        this.ownerName = player.getName().getString();
        syncToClients();
    }

    public void setColorSlot(int slot, int dyeId) {
        this.colorCode = this.colorCode.withSlot(slot, dyeId);
        syncToClients();
    }

    public void loadPreserved(StorageScope scope, String ownerId, String ownerName, ColorCode code) {
        this.scope = scope;
        this.ownerId = ownerId == null ? "" : ownerId;
        this.ownerName = ownerName == null ? "" : ownerName;
        this.colorCode = code == null ? ColorCode.DEFAULT : code;
        syncToClients();
    }

    public void applyConfig(ServerPlayer player, StorageScope newScope, ColorCode newCode) {
        this.scope = newScope;
        this.colorCode = newCode;
        if (newScope == StorageScope.PUBLIC) {
            this.ownerId = "";
            this.ownerName = "";
        } else if (newScope == StorageScope.PERSONAL) {
            this.ownerId = player.getUUID().toString();
            this.ownerName = player.getName().getString();
        } else if (newScope == StorageScope.TEAM) {
            String teamId = PlatformBridge.Holder.get().getTeamId(player);
            if (!teamId.isEmpty()) {
                this.ownerId = teamId;
                this.ownerName = PlatformBridge.Holder.get().getTeamDisplayName(((ServerLevel) player.level()).getServer(), teamId);
            } else {
                // Fallback to personal if player has no team
                this.scope = StorageScope.PERSONAL;
                this.ownerId = player.getUUID().toString();
                this.ownerName = player.getName().getString();
            }
        }
        syncToClients();
    }

    public void copyFrequencyFrom(AbstractEnderStorageBlockEntity other) {
        this.scope = other.scope;
        this.ownerId = other.ownerId;
        this.ownerName = other.ownerName;
        this.colorCode = other.colorCode;
        syncToClients();
    }

    public boolean canAccess(ServerPlayer player) {
        boolean isOp = VersionBridge.Holder.get().isOp(player);
        String teamId = PlatformBridge.Holder.get().getTeamId(player);
        return getFrequencyKey().canAccess(player.getUUID().toString(), teamId, isOp);
    }

    public void syncToClients() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveStorageTag(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putString("Scope", scope.id());
        tag.putString("OwnerId", ownerId);
        tag.putString("OwnerName", ownerName);
        tag.putInt("ColorCode", colorCode.pack());
    }

    @Override
    protected void loadStorageTag(CompoundTag tag, HolderLookup.Provider registries) {
        VersionBridge vb = VersionBridge.Holder.get();
        String s = vb.readTagString(tag, "Scope");
        this.scope = s.isEmpty() ? StorageScope.PUBLIC : StorageScope.byId(s);
        this.ownerId = vb.readTagString(tag, "OwnerId");
        this.ownerName = vb.readTagString(tag, "OwnerName");
        this.colorCode = ColorCode.unpack(vb.readTagInt(tag, "ColorCode"));
    }
}
