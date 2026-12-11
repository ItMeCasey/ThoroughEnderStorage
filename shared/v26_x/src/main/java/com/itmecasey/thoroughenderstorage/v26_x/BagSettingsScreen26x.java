package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.client.BagSettingsScreenLogic;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BagSettingsScreen26x extends Screen {
    private final BagSettingsScreenLogic logic;

    public BagSettingsScreen26x(boolean autoPickup, StorageScope scope, String ownerName, ColorCode code) {
        super(Component.literal("Ender Bag Settings"));
        this.logic = new BagSettingsScreenLogic(autoPickup, scope, ownerName, code);
    }

    @Override
    protected void init() {
        super.init();
        logic.init(this.width, this.height, this::addRenderableWidget, this::onClose);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        logic.render(new GuiDrawer26x(g), this.font, this.width, this.height);
    }
}
