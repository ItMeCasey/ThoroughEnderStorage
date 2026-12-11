package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.client.UiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class StyledButton1211 extends Button {
    private final boolean hamburger;
    private boolean selected = false;

    public StyledButton1211(int x, int y, int w, int h, Component message, boolean hamburger, Runnable onPress) {
        super(x, y, w, h, message, b -> onPress.run(), DEFAULT_NARRATION);
        this.hamburger = hamburger;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        UiTheme.drawStylizedButton(
                new GuiDrawer1211(g),
                Minecraft.getInstance().font,
                getX(), getY(), getWidth(), getHeight(),
                getMessage(), isHoveredOrFocused(), selected, hamburger
        );
    }
}
