package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.client.GuiDrawer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class GuiDrawer26x implements GuiDrawer {
    private final GuiGraphicsExtractor g;

    public GuiDrawer26x(GuiGraphicsExtractor g) {
        this.g = g;
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
    }

    @Override
    public void fillGradient(int x1, int y1, int x2, int y2, int colorTop, int colorBottom) {
        g.fillGradient(x1, y1, x2, y2, colorTop, colorBottom);
    }

    @Override
    public void drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        g.text(font, text, x, y, color, shadow);
    }

    @Override
    public void drawCenteredString(Font font, Component text, int centerX, int y, int color) {
        g.centeredText(font, text, centerX, y, color);
    }
}
