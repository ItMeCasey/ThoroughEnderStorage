package com.itmecasey.thoroughenderstorage.v1_21_1;

import com.itmecasey.thoroughenderstorage.client.StorageConfigScreenLogic;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class StorageConfigScreen1211 extends Screen {
    private final StorageConfigScreenLogic logic;

    public StorageConfigScreen1211(BlockPos pos, StorageScope scope, String ownerName, ColorCode code) {
        super(Component.translatable("screen.thoroughenderstorage.config"));
        this.logic = new StorageConfigScreenLogic(pos, scope, ownerName, code);
    }

    @Override
    protected void init() {
        super.init();
        logic.init(this.width, this.height, this::addRenderableWidget, this::onClose);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        logic.render(new GuiDrawer1211(g), this.font, this.width, this.height);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (logic.mouseClicked(mouseX, mouseY, button, this.width, this.height)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
