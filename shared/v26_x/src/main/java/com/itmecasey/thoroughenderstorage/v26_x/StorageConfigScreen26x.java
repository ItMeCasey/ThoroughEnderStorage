package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.client.StorageConfigScreenLogic;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class StorageConfigScreen26x extends Screen {
    private final StorageConfigScreenLogic logic;

    public StorageConfigScreen26x(BlockPos pos, StorageScope scope, String ownerName, ColorCode code) {
        super(Component.translatable("screen.thoroughenderstorage.config"));
        this.logic = new StorageConfigScreenLogic(pos, scope, ownerName, code);
    }

    @Override
    protected void init() {
        super.init();
        logic.init(this.width, this.height, this::addRenderableWidget, this::onClose);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        logic.render(new GuiDrawer26x(g), this.font, this.width, this.height);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (logic.mouseClicked(event.x(), event.y(), MouseUi.uiButton(event.button()), this.width, this.height)) {
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }
}
