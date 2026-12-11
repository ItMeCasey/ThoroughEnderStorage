package com.itmecasey.thoroughenderstorage.client;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.menu.EnderTankMenu;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Consumer;

public final class EnderTankScreenLogic {
    private EnderTankScreenLogic() {}

    public static void initButtons(EnderTankMenu menu, int leftPos, int topPos, int imageWidth, Consumer<Button> addWidget) {
        addWidget.accept(VersionBridge.Holder.get().createStyledButton(
                leftPos + imageWidth - 20, topPos + 3, 14, 13,
                Component.empty(), true,
                () -> VersionBridge.Holder.get().openConfigScreen(
                        menu.getBlockPos(),
                        menu.getSyncedScope(),
                        "",
                        menu.getSyncedCode(),
                        true
                )
        ));
    }

    public static void renderBg(GuiDrawer g, Font font, EnderTankMenu menu, int leftPos, int topPos, int imageWidth, int imageHeight) {
        UiTheme.drawPanel(g, leftPos, topPos, imageWidth, imageHeight);
        UiTheme.drawRule(g, leftPos + 6, topPos + 18, imageWidth - 12);

        // Tank fluid gauge box
        int gaugeX = leftPos + 14;
        int gaugeY = topPos + 24;
        int gaugeW = 28;
        int gaugeH = 44;
        g.fill(gaugeX, gaugeY, gaugeX + gaugeW, gaugeY + gaugeH, UiTheme.SLOT);
        g.drawBorder(gaugeX, gaugeY, gaugeW, gaugeH, UiTheme.SLOT_EDGE);

        Fluid fluid = menu.getFluid();
        int amt = menu.getFluidAmount();
        int cap = menu.getTier().tankMillibuckets();
        if (fluid != Fluids.EMPTY && amt > 0 && cap > 0) {
            float ratio = Math.min(1.0f, (float) amt / (float) cap);
            int fillH = Math.max(1, Math.round((gaugeH - 2) * ratio));
            int fluidColor = VersionBridge.Holder.get().getFluidColor(fluid);
            g.fill(gaugeX + 1, gaugeY + gaugeH - 1 - fillH, gaugeX + gaugeW - 1, gaugeY + gaugeH - 1, fluidColor);
        }

        // Subtle gauge tick lines
        for (int t = 1; t < 4; t++) {
            int ty = gaugeY + (gaugeH * t) / 4;
            g.fill(gaugeX + 1, ty, gaugeX + 6, ty + 1, UiTheme.SLOT_EDGE);
        }

        String fluidName = fluid == Fluids.EMPTY ? "Empty" : VersionBridge.Holder.get().getFluidId(fluid);
        g.drawString(font, Component.literal(fluidName), leftPos + 50, topPos + 26, UiTheme.TEXT, false);
        g.drawString(font, Component.literal(amt + " / " + cap + " mB"), leftPos + 50, topPos + 39, UiTheme.ACCENT, false);
        g.drawString(font, Component.literal("Scope: " + menu.getSyncedScope().displayName()), leftPos + 50, topPos + 52, UiTheme.MUTED, false);

        UiTheme.drawRule(g, leftPos + 6, topPos + 70, imageWidth - 12);

        // 3-color code swatches next to "Inventory"
        ColorCode code = menu.getSyncedCode();
        for (int s = 0; s < 3; s++) {
            int rgb = 0xFF000000 | DyeColor.byId(code.slot(s)).getTextureDiffuseColor();
            g.fill(leftPos + 66 + s * 10, topPos + 73, leftPos + 74 + s * 10, topPos + 79, rgb);
            g.drawBorder(leftPos + 66 + s * 10, topPos + 73, 8, 6, UiTheme.SLOT_EDGE);
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                UiTheme.drawSlot(g, leftPos + 8 + col * 18, topPos + 84 + row * 18);
            }
        }
        UiTheme.drawRule(g, leftPos + 6, topPos + 139, imageWidth - 12);
        for (int col = 0; col < 9; col++) {
            UiTheme.drawSlot(g, leftPos + 8 + col * 18, topPos + 142);
        }
    }
}
