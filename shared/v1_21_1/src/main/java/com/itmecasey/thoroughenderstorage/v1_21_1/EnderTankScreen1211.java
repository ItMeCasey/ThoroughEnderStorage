package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.client.EnderTankScreenLogic;
import com.itmecasey.thoroughenderstorage.client.UiTheme;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EnderTankScreen1211 extends AbstractContainerScreen<EnderTankMenu> {

    public EnderTankScreen1211(EnderTankMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        EnderTankScreenLogic.initButtons(this.menu, this.leftPos, this.topPos, this.imageWidth, this::addRenderableWidget);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        EnderTankScreenLogic.renderBg(new GuiDrawer1211(g), this.font, this.menu, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, UiTheme.TEXT, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, UiTheme.MUTED, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
