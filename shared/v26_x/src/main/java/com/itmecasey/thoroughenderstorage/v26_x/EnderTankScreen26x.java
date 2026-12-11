package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.client.EnderTankScreenLogic;
import com.itmecasey.thoroughenderstorage.client.UiTheme;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EnderTankScreen26x extends AbstractContainerScreen<EnderTankMenu> {

    public EnderTankScreen26x(EnderTankMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(this.font, this.title, this.titleLabelX, this.titleLabelY, UiTheme.TEXT, false);
        g.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, UiTheme.MUTED, false);
    }

    @Override
    protected void init() {
        super.init();
        EnderTankScreenLogic.initButtons(this.menu, this.leftPos, this.topPos, this.imageWidth, this::addRenderableWidget);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        EnderTankScreenLogic.renderBg(new GuiDrawer26x(g), this.font, this.menu, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        extractTooltip(g, mouseX, mouseY);
    }
}
