package com.itmecasey.thoroughenderstorage.client;

import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.network.ConfigUpdatePayload;
import com.itmecasey.thoroughenderstorage.platform.PlatformBridge;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

import java.util.function.Consumer;

public final class StorageConfigScreenLogic {
    private final BlockPos pos;
    private final String ownerName;
    private StorageScope scope;
    private ColorCode code;
    private int activeSlot = 0;

    private Button scopeBtn;

    public StorageConfigScreenLogic(BlockPos pos, StorageScope initialScope, String ownerName, ColorCode initialCode) {
        this.pos = pos;
        this.scope = initialScope;
        this.ownerName = ownerName;
        this.code = initialCode;
    }

    public void init(int width, int height, Consumer<Button> addWidget, Runnable onClose) {
        int panelW = 236;
        int panelH = 192;
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;

        VersionBridge vb = VersionBridge.Holder.get();

        scopeBtn = vb.createStyledButton(left + 16, top + 28, panelW - 32, 20, scopeLabel(), false, () -> {
            scope = scope.next();
            scopeBtn.setMessage(scopeLabel());
        });
        addWidget.accept(scopeBtn);

        for (int s = 0; s < 3; s++) {
            final int slotIdx = s;
            addWidget.accept(vb.createStyledButton(
                    left + 16 + s * 69, top + 56, 66, 18,
                    Component.literal("Band " + (s + 1)), false,
                    () -> activeSlot = slotIdx
            ));
        }

        addWidget.accept(vb.createStyledButton(left + 16, top + panelH - 28, 98, 20, Component.literal("Save"), false, () -> {
            PlatformBridge.Holder.get().sendToServer(new ConfigUpdatePayload(pos, scope, code.pack()));
            onClose.run();
        }));

        addWidget.accept(vb.createStyledButton(left + panelW - 114, top + panelH - 28, 98, 20, Component.literal("Cancel"), false, onClose));
    }

    private Component scopeLabel() {
        String base = switch (scope) {
            case PUBLIC -> "Scope: Public";
            case PERSONAL -> "Scope: Personal";
            case TEAM -> "Scope: Team";
        };
        if (scope != StorageScope.PUBLIC && ownerName != null && !ownerName.isEmpty()) {
            base += " (" + ownerName + ")";
        }
        return Component.literal(base);
    }

    public void render(GuiDrawer g, Font font, int width, int height) {
        int panelW = 236;
        int panelH = 192;
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;

        UiTheme.drawPanel(g, left, top, panelW, panelH);
        g.drawCenteredString(font, Component.translatable("screen.thoroughenderstorage.config"), left + panelW / 2, top + 8, UiTheme.TEXT);
        UiTheme.drawRule(g, left + 8, top + 21, panelW - 16);

        // Current 3-color preview bar
        for (int s = 0; s < 3; s++) {
            int bx = left + 16 + s * 69;
            int by = top + 78;
            int dyeRgb = 0xFF000000 | DyeColor.byId(code.slot(s)).getTextureDiffuseColor();
            g.fill(bx, by, bx + 66, by + 10, dyeRgb);
            g.drawBorder(bx, by, 66, 10, s == activeSlot ? UiTheme.ACCENT : UiTheme.SLOT_EDGE);
        }

        UiTheme.drawRule(g, left + 8, top + 94, panelW - 16);

        // 16 dye swatches (8x2 grid)
        int gridX = left + 22;
        int gridY = top + 102;
        for (int i = 0; i < 16; i++) {
            int col = i % 8;
            int row = i / 8;
            int sx = gridX + col * 24;
            int sy = gridY + row * 24;
            int dyeRgb = 0xFF000000 | DyeColor.byId(i).getTextureDiffuseColor();
            g.fill(sx, sy, sx + 20, sy + 20, dyeRgb);
            boolean selected = code.slot(activeSlot) == i;
            g.drawBorder(sx, sy, 20, 20, selected ? UiTheme.ACCENT : UiTheme.SLOT_EDGE);
        }

        UiTheme.drawRule(g, left + 8, top + panelH - 35, panelW - 16);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, int width, int height) {
        if (button != 0) return false;
        int panelW = 236;
        int panelH = 192;
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;
        int gridX = left + 22;
        int gridY = top + 102;

        for (int i = 0; i < 16; i++) {
            int col = i % 8;
            int row = i / 8;
            int sx = gridX + col * 24;
            int sy = gridY + row * 24;
            if (mouseX >= sx && mouseX < sx + 20 && mouseY >= sy && mouseY < sy + 20) {
                code = code.withSlot(activeSlot, i);
                return true;
            }
        }
        return false;
    }
}
