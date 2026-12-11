package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.client.UiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class StyledButton26x extends Button {
    private final boolean hamburger;
    private boolean selected = false;

    public StyledButton26x(int x, int y, int w, int h, Component message, boolean hamburger, Runnable onPress) {
        super(x, y, w, h, message, b -> onPress.run(), DEFAULT_NARRATION);
        this.hamburger = hamburger;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        UiTheme.drawStylizedButton(
                new GuiDrawer26x(g),
                Minecraft.getInstance().font,
                getX(), getY(), getWidth(), getHeight(),
                getMessage(), isHoveredOrFocused(), selected, hamburger
        );
    }
}
