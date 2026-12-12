package com.itmecasey.thoroughenderstorage.v26_x;

import com.mojang.blaze3d.platform.InputConstants;

final class MouseUi {
    private MouseUi() {
    }

    /**
     * The game's mouse button as the shared screens number it (0 left, 1 right, 2 middle). 26.3 numbers them 1, 3, 2.
     * Looked up by name at run time: InputConstants.MOUSE_BUTTON_* would be copied into the class at compile time,
     * and the combined jar runs this class on versions other than the one it was compiled for.
     */
    static int uiButton(int button) {
        if (button == InputConstants.getKey("key.mouse.left").getValue()) {
            return 0;
        }
        if (button == InputConstants.getKey("key.mouse.right").getValue()) {
            return 1;
        }
        return button == InputConstants.getKey("key.mouse.middle").getValue() ? 2 : button;
    }
}
