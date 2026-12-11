package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.client.BagSettingsScreenLogic;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BagSettingsScreen1211 extends Screen {
    private final BagSettingsScreenLogic logic;

    public BagSettingsScreen1211(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        super(Component.literal("Ender Bag Settings"));
        this.logic = new BagSettingsScreenLogic(autoPickup, scope, ownerName, code);
    }

    @Override
    protected void init() {
        super.init();
        logic.init(this.width, this.height, this::addRenderableWidget, this::onClose);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        logic.render(new GuiDrawer1211(g), this.font, this.width, this.height);
        super.render(g, mouseX, mouseY, partialTick);
    }
}
