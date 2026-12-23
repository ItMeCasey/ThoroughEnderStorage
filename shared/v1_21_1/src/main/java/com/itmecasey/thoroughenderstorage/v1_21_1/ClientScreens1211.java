package com.itmecasey.thoroughenderstorage.v1_21_1;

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
final class ClientScreens1211 {
    private ClientScreens1211() {}

    static Screen storageConfig(BlockPos pos, StorageScope scope, String ownerName, ColorCode code) {
        return new StorageConfigScreen1211(pos, scope, ownerName, code);
    }

    static Screen bagSettings(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        return new BagSettingsScreen1211(autoPickup, scope, ownerName, code);
    }

    static Button styledButton(int x, int y, int w, int h, Component label, boolean hamburger, Runnable onPress) {
        return new StyledButton1211(x, y, w, h, label, hamburger, onPress);
    }
}
