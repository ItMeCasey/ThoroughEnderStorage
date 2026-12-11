package com.itmecasey.thoroughenderstorage.client;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * Shared modern dark-glass + cyan UI palette matching Void Factory Idle's UiShell.
 */
public final class UiTheme {
    public static final int GLASS = 0xE6181426;
    public static final int EDGE = 0xFF2F2B45;
    public static final int SLOT = 0xFF100D1C;
    public static final int SLOT_EDGE = 0xFF2A2640;
    public static final int ACCENT = 0xFF35B6C4;
    public static final int TEXT = 0xFFE8ECF2;
    public static final int MUTED = 0xFF8798A8;

    public static final int BTN_BG = 0xFF141122;
    public static final int BTN_HOVER = 0xFF231E3A;
    public static final int BTN_ACTIVE = 0xFF1F2B3D;

    private UiTheme() {}

    public static void drawPanel(GuiDrawer g, int left, int top, int width, int height) {
        g.fill(left - 1, top - 1, left + width + 1, top + height + 1, EDGE);
        g.fill(left, top, left + width, top + height, GLASS);
    }

    public static void drawRule(GuiDrawer g, int x, int y, int width) {
        g.fill(x, y, x + width, y + 1, SLOT_EDGE);
    }

    public static void drawSlot(GuiDrawer g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, SLOT_EDGE);
        g.fill(x, y, x + 16, y + 16, SLOT);
    }

    public static void drawStylizedButton(
            GuiDrawer g, Font font,
            int x, int y, int w, int h,
            Component label, boolean hovered, boolean selected, boolean hamburger
    ) {
        int bg = hovered ? BTN_HOVER : (selected ? BTN_ACTIVE : BTN_BG);
        int border = hovered ? ACCENT : (selected ? ACCENT : EDGE);
        g.fill(x, y, x + w, y + h, bg);
        g.drawBorder(x, y, w, h, border);

        if (hamburger) {
            int barColor = hovered ? ACCENT : TEXT;
            int bx = x + 3;
            int bw = w - 6;
            int cy = y + h / 2;
            g.fill(bx, cy - 3, bx + bw, cy - 2, barColor);
            g.fill(bx, cy, bx + bw, cy + 1, barColor);
            g.fill(bx, cy + 3, bx + bw, cy + 4, barColor);
        } else {
            int textColor = hovered ? 0xFFFFFFFF : TEXT;
            g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, textColor);
        }
    }
}
