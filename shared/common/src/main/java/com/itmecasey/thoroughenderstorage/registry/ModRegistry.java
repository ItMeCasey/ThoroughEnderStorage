package com.itmecasey.thoroughenderstorage.registry;

import com.itmecasey.thoroughenderstorage.block.EnderChestBlock;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlock;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.item.TierUpgradeItem;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Shared registry holder populated by each loader (Fabric, Forge, NeoForge).
 */
public final class ModRegistry {
    public static final Map<StorageTier, Supplier<EnderChestBlock>> CHEST_BLOCKS = new EnumMap<>(StorageTier.class);
    public static final Map<StorageTier, Supplier<BlockItem>> CHEST_ITEMS = new EnumMap<>(StorageTier.class);
    public static final Map<StorageTier, Supplier<EnderTankBlock>> TANK_BLOCKS = new EnumMap<>(StorageTier.class);
    public static final Map<StorageTier, Supplier<BlockItem>> TANK_ITEMS = new EnumMap<>(StorageTier.class);
    public static final Map<StorageTier, Supplier<EnderBagItem>> BAG_ITEMS = new EnumMap<>(StorageTier.class);
    public static final Map<StorageTier, Supplier<TierUpgradeItem>> UPGRADE_ITEMS = new EnumMap<>(StorageTier.class);

    public static Supplier<BlockEntityType<EnderChestBlockEntity>> CHEST_BLOCK_ENTITY;
    public static Supplier<BlockEntityType<EnderTankBlockEntity>> TANK_BLOCK_ENTITY;
    public static Supplier<MenuType<EnderChestMenu>> CHEST_MENU;
    public static Supplier<MenuType<EnderTankMenu>> TANK_MENU;
    public static Supplier<CreativeModeTab> CREATIVE_TAB;

    private ModRegistry() {}
}
