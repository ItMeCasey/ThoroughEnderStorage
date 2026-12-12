package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.client.EnderChestScreenLogic;
import com.itmecasey.thoroughenderstorage.client.UiTheme;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EnderChestScreen26x extends AbstractContainerScreen<EnderChestMenu> {
    private final EnderChestScreenLogic logic = new EnderChestScreenLogic();

    public EnderChestScreen26x(EnderChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, EnderChestScreenLogic.computeImageWidth(menu), EnderChestScreenLogic.computeImageHeight(menu));
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        logic.initButtons(this.menu, this.leftPos, this.topPos, this.imageWidth, this::addRenderableWidget);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        logic.renderBg(new GuiDrawer26x(g), this.font, this.menu, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(this.font, this.title, this.titleLabelX, this.titleLabelY, UiTheme.TEXT, false);
        g.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, UiTheme.MUTED, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        extractTooltip(g, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (logic.mouseScrolled(this.menu, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (logic.mouseClicked(this.menu, event.x(), event.y(), MouseUi.uiButton(event.button()), this.leftPos, this.topPos)) {
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (logic.mouseDragged(this.menu, event.y(), this.topPos)) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        logic.mouseReleased();
        return super.mouseReleased(event);
    }
}
