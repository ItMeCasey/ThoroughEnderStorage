package com.itmecasey.thoroughenderstorage.menu;

import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.network.ScrollUpdatePayload;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class EnderChestMenu extends AbstractContainerMenu {
    public static final int VISIBLE_ROWS = 6;

    private final Container container;
    private final StorageTier tier;
    private final BlockPos blockPos;
    @Nullable
    private final EnderChestBlockEntity blockEntity;
    private final ContainerData syncData;
    private final int visibleSlotsCount;
    private int scrollRow = 0;

    public EnderChestMenu(int containerId, Inventory playerInv, StorageTier tier, BlockPos pos) {
        this(containerId, playerInv, new SimpleContainer(tier.chestSlots()), tier, pos, null);
    }

    public EnderChestMenu(
            int containerId,
            Inventory playerInv,
            Container container,
            StorageTier tier,
            BlockPos blockPos,
            @Nullable EnderChestBlockEntity blockEntity
    ) {
        super(ModRegistry.CHEST_MENU.get(), containerId);
        this.container = container;
        this.tier = tier;
        this.blockPos = blockPos;
        this.blockEntity = blockEntity;

        this.syncData = new SimpleContainerData(3);
        if (blockEntity != null) {
            this.syncData.set(0, blockEntity.getScope().ordinal());
            this.syncData.set(1, blockEntity.getColorCode().pack());
            this.syncData.set(2, 1);
        } else {
            this.syncData.set(2, 0);
        }
        addDataSlots(this.syncData);

        int visibleRows = Math.min(VISIBLE_ROWS, tier.rows());
        this.visibleSlotsCount = visibleRows * 9;
        int playerInvY = 20 + visibleRows * 18 + 15;

        for (int i = 0; i < this.visibleSlotsCount; i++) {
            int row = i / 9;
            int col = i % 9;
            addSlot(new ScrolledSlot(container, i, 8 + col * 18, 20 + row * 18));
        }

        // Player inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, playerInvY + row * 18));
            }
        }
        // Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, playerInvY + 58));
        }
    }

    public StorageTier getTier() {
        return tier;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public boolean isScrollable() {
        return tier.rows() > VISIBLE_ROWS;
    }

    public int getMaxScrollRow() {
        return Math.max(0, tier.rows() - VISIBLE_ROWS);
    }

    public int getScrollRow() {
        return scrollRow;
    }

    public void setScrollRow(int row) {
        this.scrollRow = Math.max(0, Math.min(getMaxScrollRow(), row));
    }

    public void setScrollRowFromClient(int row) {
        int clamped = Math.max(0, Math.min(getMaxScrollRow(), row));
        if (clamped != this.scrollRow) {
            this.scrollRow = clamped;
            PlatformBridge.Holder.get().sendToServer(new ScrollUpdatePayload(this.containerId, clamped));
        }
    }

    public boolean hasBlockConfig() {
        return !blockPos.equals(BlockPos.ZERO) || syncData.get(2) == 1;
    }

    public StorageScope getSyncedScope() {
        int ord = syncData.get(0);
        StorageScope[] vals = StorageScope.values();
        return ord >= 0 && ord < vals.length ? vals[ord] : StorageScope.PUBLIC;
    }

    public ColorCode getSyncedCode() {
        return ColorCode.unpack(syncData.get(1));
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (blockEntity != null) {
            blockEntity.onPlayerClose();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < visibleSlotsCount) {
                if (!this.moveItemStackTo(stack, visibleSlotsCount, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Try inserting into any slot of the full backing container (including scrolled rows)
                if (!moveIntoBackingContainer(stack)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }

    private boolean moveIntoBackingContainer(ItemStack stack) {
        boolean moved = false;
        int total = container.getContainerSize();
        if (stack.isStackable()) {
            for (int i = 0; i < total && !stack.isEmpty(); i++) {
                ItemStack existing = container.getItem(i);
                if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(stack, existing)) {
                    int max = Math.min(container.getMaxStackSize(), existing.getMaxStackSize());
                    int add = Math.min(stack.getCount(), max - existing.getCount());
                    if (add > 0) {
                        existing.grow(add);
                        stack.shrink(add);
                        container.setChanged();
                        moved = true;
                    }
                }
            }
        }
        for (int i = 0; i < total && !stack.isEmpty(); i++) {
            if (container.getItem(i).isEmpty()) {
                int max = Math.min(container.getMaxStackSize(), stack.getMaxStackSize());
                int place = Math.min(stack.getCount(), max);
                container.setItem(i, stack.split(place));
                moved = true;
            }
        }
        return moved;
    }

    private final class ScrolledSlot extends Slot {
        private final int visibleIndex;

        ScrolledSlot(Container container, int visibleIndex, int x, int y) {
            super(container, visibleIndex, x, y);
            this.visibleIndex = visibleIndex;
        }

        private int actualIndex() {
            return scrollRow * 9 + visibleIndex;
        }

        @Override
        public ItemStack getItem() {
            return container.getItem(actualIndex());
        }

        @Override
        public void set(ItemStack stack) {
            container.setItem(actualIndex(), stack);
            setChanged();
        }

        @Override
        public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
            set(newStack);
        }

        @Override
        public ItemStack remove(int amount) {
            return container.removeItem(actualIndex(), amount);
        }

        @Override
        public boolean hasItem() {
            return !getItem().isEmpty();
        }
    }
}
