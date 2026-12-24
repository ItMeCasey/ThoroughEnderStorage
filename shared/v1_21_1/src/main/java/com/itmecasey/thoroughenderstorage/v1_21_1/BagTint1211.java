package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** The colors of an Ender Bag's three bands. */
public final class BagTint1211 {
    private BagTint1211() {}

    public static int color(ItemStack stack, int tintIndex) {
        if (tintIndex >= 1 && tintIndex <= 3) {
            ColorCode code = EnderBagItem.readSyncedCode(stack);
            return 0xFF000000 | DyeColor.byId(code.slot(tintIndex - 1)).getTextureDiffuseColor();
        }
        return 0xFFFFFFFF;
    }
}
