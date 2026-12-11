package com.itmecasey.thoroughenderstorage.client;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.network.BagSettingsPayload;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

import java.util.function.Consumer;

public final class BagSettingsScreenLogic {
    private boolean autoPickup;
    private final StorageScope scope;
    private final String ownerName;
    private final ColorCode code;
    private Button toggleBtn;

    public BagSettingsScreenLogic(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        this.autoPickup = autoPickup;
        this.scope = scope;
        this.ownerName = ownerName;
        this.code = code;
    }

    public void init(int width, int height, Consumer<Button> addWidget, Runnable onClose) {
        int panelW = 220;
        int panelH = 136;
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;

        VersionBridge vb = VersionBridge.Holder.get();

        toggleBtn = vb.createStyledButton(left + 16, top + 64, panelW - 32, 20, toggleLabel(), false, () -> {
            autoPickup = !autoPickup;
            toggleBtn.setMessage(toggleLabel());
        });
        addWidget.accept(toggleBtn);

        addWidget.accept(vb.createStyledButton(left + 16, top + panelH - 28, 90, 20, Component.literal("Save"), false, () -> {
            PlatformBridge.Holder.get().sendToServer(new BagSettingsPayload(autoPickup));
            onClose.run();
        }));

        addWidget.accept(vb.createStyledButton(left + panelW - 106, top + panelH - 28, 90, 20, Component.literal("Cancel"), false, onClose));
    }

    private Component toggleLabel() {
        return Component.literal("Auto-Pickup: " + (autoPickup ? "ON" : "OFF"));
    }

    public void render(GuiDrawer g, Font font, int width, int height) {
        int panelW = 220;
        int panelH = 136;
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;

        UiTheme.drawPanel(g, left, top, panelW, panelH);
        g.drawCenteredString(font, Component.literal("Ender Bag Settings"), left + panelW / 2, top + 8, UiTheme.TEXT);
        UiTheme.drawRule(g, left + 8, top + 21, panelW - 16);

        String scopeText = "Synced: " + scope.displayName() + (ownerName == null || ownerName.isEmpty() ? "" : " (" + ownerName + ")");
        g.drawString(font, Component.literal(scopeText), left + 16, top + 30, UiTheme.MUTED, false);

        for (int s = 0; s < 3; s++) {
            int rgb = 0xFF000000 | DyeColor.byId(code.slot(s)).getTextureDiffuseColor();
            g.fill(left + 16 + s * 14, top + 44, left + 26 + s * 14, top + 52, rgb);
            g.drawBorder(left + 16 + s * 14, top + 44, 10, 8, UiTheme.SLOT_EDGE);
        }

        UiTheme.drawRule(g, left + 8, top + panelH - 35, panelW - 16);
    }
}
