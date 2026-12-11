package com.itmecasey.thoroughenderstorage.client;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.menu.EnderChestMenu;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

import java.util.function.Consumer;

public final class EnderChestScreenLogic {
    private boolean isDraggingScrollbar = false;

    public static int computeImageWidth(EnderChestMenu menu) {
        return menu.isScrollable() ? 188 : 176;
    }

    public static int computeImageHeight(EnderChestMenu menu) {
        int visibleRows = Math.min(EnderChestMenu.VISIBLE_ROWS, menu.getTier().rows());
        return 20 + visibleRows * 18 + 15 + 3 * 18 + 4 + 18 + 7;
    }

    public void initButtons(EnderChestMenu menu, int leftPos, int topPos, int imageWidth, Consumer<Button> addWidget) {
        // Positioned at leftPos + 129 so it sits cleanly to the left of Barely Sorts' container sort/menu buttons (x = 146..169)
        if (menu.hasBlockConfig()) {
            addWidget.accept(VersionBridge.Holder.get().createStyledButton(
                    leftPos + 129, topPos + 3, 13, 12,
                    Component.empty(), true,
                    () -> VersionBridge.Holder.get().openConfigScreen(
                            menu.getBlockPos(),
                            menu.getSyncedScope(),
                            "",
                            menu.getSyncedCode(),
                            false
                    )
            ));
        } else {
            addWidget.accept(VersionBridge.Holder.get().createStyledButton(
                    leftPos + 129, topPos + 3, 13, 12,
                    Component.empty(), true,
                    () -> VersionBridge.Holder.get().openBagSettingsScreen(
                            false,
                            menu.getSyncedScope(),
                            "",
                            menu.getSyncedCode()
                    )
            ));
        }
    }

    public void renderBg(GuiDrawer g, Font font, EnderChestMenu menu, int leftPos, int topPos, int imageWidth, int imageHeight, int mouseX, int mouseY) {
        UiTheme.drawPanel(g, leftPos, topPos, imageWidth, imageHeight);
        UiTheme.drawRule(g, leftPos + 6, topPos + 17, imageWidth - 12);

        int visibleRows = Math.min(EnderChestMenu.VISIBLE_ROWS, menu.getTier().rows());
        for (int row = 0; row < visibleRows; row++) {
            for (int col = 0; col < 9; col++) {
                UiTheme.drawSlot(g, leftPos + 8 + col * 18, topPos + 20 + row * 18);
            }
        }

        int playerInvY = topPos + 20 + visibleRows * 18 + 15;
        UiTheme.drawRule(g, leftPos + 6, playerInvY - 12, imageWidth - 12);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                UiTheme.drawSlot(g, leftPos + 8 + col * 18, playerInvY + row * 18);
            }
        }
        UiTheme.drawRule(g, leftPos + 6, playerInvY + 55, imageWidth - 12);
        for (int col = 0; col < 9; col++) {
            UiTheme.drawSlot(g, leftPos + 8 + col * 18, playerInvY + 58);
        }

        // Small 3-color code indicator bar next to "Inventory"
        ColorCode code = menu.getSyncedCode();
        for (int s = 0; s < 3; s++) {
            int rgb = 0xFF000000 | DyeColor.byId(code.slot(s)).getTextureDiffuseColor();
            g.fill(leftPos + 66 + s * 10, playerInvY - 9, leftPos + 74 + s * 10, playerInvY - 3, rgb);
            g.drawBorder(leftPos + 66 + s * 10, playerInvY - 9, 8, 6, UiTheme.SLOT_EDGE);
        }

        // Usable scrollbar on the right for > 6 rows
        if (menu.isScrollable()) {
            int trackX = leftPos + 174;
            int trackY = topPos + 20;
            int trackW = 6;
            int trackH = visibleRows * 18 - 2;
            g.fill(trackX, trackY, trackX + trackW, trackY + trackH, UiTheme.SLOT);
            g.drawBorder(trackX, trackY, trackW, trackH, UiTheme.SLOT_EDGE);

            int maxRow = menu.getMaxScrollRow();
            int thumbH = Math.max(16, (trackH * visibleRows) / menu.getTier().rows());
            int travel = Math.max(1, trackH - thumbH);
            int thumbY = trackY + (maxRow > 0 ? (menu.getScrollRow() * travel) / maxRow : 0);
            boolean hovered = mouseX >= trackX - 2 && mouseX <= trackX + trackW + 2 && mouseY >= trackY && mouseY <= trackY + trackH;
            g.fill(trackX + 1, thumbY + 1, trackX + trackW - 1, thumbY + thumbH - 1,
                    (isDraggingScrollbar || hovered) ? UiTheme.ACCENT : UiTheme.MUTED);
        }
    }

    public boolean mouseScrolled(EnderChestMenu menu, double scrollY) {
        if (!menu.isScrollable()) return false;
        int delta = scrollY > 0 ? -1 : 1;
        menu.setScrollRowFromClient(menu.getScrollRow() + delta);
        return true;
    }

    public boolean mouseClicked(EnderChestMenu menu, double mouseX, double mouseY, int button, int leftPos, int topPos) {
        if (button != 0 || !menu.isScrollable()) return false;
        int visibleRows = Math.min(EnderChestMenu.VISIBLE_ROWS, menu.getTier().rows());
        int trackX = leftPos + 172;
        int trackY = topPos + 20;
        int trackH = visibleRows * 18 - 2;
        if (mouseX >= trackX && mouseX <= trackX + 10 && mouseY >= trackY && mouseY <= trackY + trackH) {
            isDraggingScrollbar = true;
            updateScrollFromMouse(menu, mouseY, trackY, trackH);
            return true;
        }
        return false;
    }

    public boolean mouseDragged(EnderChestMenu menu, double mouseY, int topPos) {
        if (!isDraggingScrollbar || !menu.isScrollable()) return false;
        int visibleRows = Math.min(EnderChestMenu.VISIBLE_ROWS, menu.getTier().rows());
        updateScrollFromMouse(menu, mouseY, topPos + 20, visibleRows * 18 - 2);
        return true;
    }

    public void mouseReleased() {
        isDraggingScrollbar = false;
    }

    private void updateScrollFromMouse(EnderChestMenu menu, double mouseY, int trackY, int trackH) {
        float t = Math.max(0f, Math.min(1f, (float) (mouseY - trackY) / (float) Math.max(1, trackH)));
        menu.setScrollRowFromClient(Math.round(t * menu.getMaxScrollRow()));
    }
}
