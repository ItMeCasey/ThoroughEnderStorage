package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.client.EnderChestScreenLogic;
import com.itmecasey.thoroughenderstorage.client.UiTheme;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EnderChestScreen1211 extends AbstractContainerScreen<EnderChestMenu> {
    private final EnderChestScreenLogic logic = new EnderChestScreenLogic();

    public EnderChestScreen1211(EnderChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = EnderChestScreenLogic.computeImageWidth(menu);
        this.imageHeight = EnderChestScreenLogic.computeImageHeight(menu);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        logic.initButtons(this.menu, this.leftPos, this.topPos, this.imageWidth, this::addRenderableWidget);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        logic.renderBg(new GuiDrawer1211(g), this.font, this.menu, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, mouseX, mouseY);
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

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (logic.mouseScrolled(this.menu, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (logic.mouseClicked(this.menu, mouseX, mouseY, button, this.leftPos, this.topPos)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (logic.mouseDragged(this.menu, mouseY, this.topPos)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        logic.mouseReleased();
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
