package com.itmecasey.thoroughenderstorage.client;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * Version-independent GUI drawing abstraction (wraps GuiGraphics in 1.21.1 and GuiGraphicsExtractor in 26.x).
 */
public interface GuiDrawer {
    void fill(int x1, int y1, int x2, int y2, int color);

    void fillGradient(int x1, int y1, int x2, int y2, int colorTop, int colorBottom);

    void drawString(Font font, Component text, int x, int y, int color, boolean shadow);

    void drawCenteredString(Font font, Component text, int centerX, int y, int color);

    default void drawBorder(int x, int y, int w, int h, int color) {
        fill(x, y, x + w, y + 1, color);
        fill(x, y + h - 1, x + w, y + h, color);
        fill(x, y, x + 1, y + h, color);
        fill(x + w - 1, y, x + w, y + h, color);
    }

    default void drawSlot(int x, int y) {
        fill(x, y, x + 18, y + 18, 0xFF161324);
        drawBorder(x, y, 18, 18, 0xFF3A3360);
    }
}
