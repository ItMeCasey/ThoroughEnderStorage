package com.itmecasey.thoroughenderstorage.item;

import com.itmecasey.thoroughenderstorage.core.StorageTier;
import net.minecraft.world.item.Item;

public class TierUpgradeItem extends Item {
    private final StorageTier targetTier;

    public TierUpgradeItem(StorageTier targetTier, Properties properties) {
        super(properties);
        this.targetTier = targetTier;
    }

    public StorageTier getTargetTier() {
        return targetTier;
    }
}
