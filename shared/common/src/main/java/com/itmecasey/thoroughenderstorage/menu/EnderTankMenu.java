package com.itmecasey.thoroughenderstorage.menu;

import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.FrequencyFluidTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

public class EnderTankMenu extends AbstractContainerMenu {
    private final BlockPos blockPos;
    private final StorageTier tier;
    @Nullable
    private final EnderTankBlockEntity blockEntity;
    private final ContainerData syncData;

    // Client constructor
    public EnderTankMenu(int containerId, Inventory playerInv, StorageTier tier, BlockPos pos) {
        this(containerId, playerInv, null, tier, pos);
    }

    public EnderTankMenu(int containerId, Inventory playerInv, @Nullable EnderTankBlockEntity blockEntity, BlockPos pos) {
        this(containerId, playerInv, blockEntity, blockEntity != null ? blockEntity.getTier() : StorageTier.BASIC, pos);
    }

    private EnderTankMenu(int containerId, Inventory playerInv, @Nullable EnderTankBlockEntity blockEntity, StorageTier tier, BlockPos pos) {
        super(ModRegistry.TANK_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.tier = tier;
        this.blockPos = pos;

        // [0] = fluid amount (low 16 bits? no, ContainerData in MC is int[] on modern MC, but let's split amount into 2 shorts for 1.21.1!)
        // [0] = amount & 0xFFFF, [1] = (amount >> 16) & 0xFFFF, [2] = fluid registry id, [3] = scope, [4] = packedColorCode
        this.syncData = new SimpleContainerData(5);
        addDataSlots(this.syncData);

        if (blockEntity != null) {
            refreshSyncData();
        }

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    private void refreshSyncData() {
        if (blockEntity == null) return;
        FrequencyFluidTank tank = blockEntity.getServerTank();
        int amt = tank != null ? tank.getAmount() : 0;
        Fluid fluid = tank != null ? tank.getFluid() : Fluids.EMPTY;
        int fluidId = BuiltInRegistries.FLUID.getId(fluid);
        syncData.set(0, amt & 0xFFFF);
        syncData.set(1, (amt >> 16) & 0xFFFF);
        syncData.set(2, fluidId);
        syncData.set(3, blockEntity.getScope().ordinal());
        syncData.set(4, blockEntity.getColorCode().pack());
    }

    @Override
    public void broadcastChanges() {
        refreshSyncData();
        super.broadcastChanges();
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public StorageTier getTier() {
        return tier;
    }

    public int getFluidAmount() {
        return (syncData.get(0) & 0xFFFF) | ((syncData.get(1) & 0xFFFF) << 16);
    }

    public Fluid getFluid() {
        return BuiltInRegistries.FLUID.byId(syncData.get(2));
    }

    public StorageScope getSyncedScope() {
        int ord = syncData.get(3);
        StorageScope[] vals = StorageScope.values();
        return ord >= 0 && ord < vals.length ? vals[ord] : StorageScope.PUBLIC;
    }

    public ColorCode getSyncedCode() {
        return ColorCode.unpack(syncData.get(4));
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
