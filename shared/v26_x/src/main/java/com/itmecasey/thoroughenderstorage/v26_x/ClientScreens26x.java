package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Screen and widget construction, kept out of the version bridge: a dedicated server loads the bridge, and
 * Forge's verifier then loads Screen for any subclass the bridge passes or returns as one.
 */
final class ClientScreens26x {
    private ClientScreens26x() {}

    static Screen storageConfig(BlockPos pos, StorageScope scope, String ownerName, ColorCode code) {
        return new StorageConfigScreen26x(pos, scope, ownerName, code);
    }

    static Screen bagSettings(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        return new BagSettingsScreen26x(autoPickup, scope, ownerName, code);
    }

    static Button styledButton(int x, int y, int w, int h, Component label, boolean hamburger, Runnable onPress) {
        return new StyledButton26x(x, y, w, h, label, hamburger, onPress);
    }
}
