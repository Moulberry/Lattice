package com.moulberry.lattice;

import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.lattice.keybind.LatticeInputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

public class LatticeMultiversion {

    public static void setScreen(Minecraft minecraft, Screen screen) {
        throw new Error("Implemented by Mixin");
    }

    public static int getKeysym(KeyEvent keyEvent) {
        throw new Error("Implemented by Mixin");
    }

    public static int getScancode(KeyEvent keyEvent) {
        throw new Error("Implemented by Mixin");
    }

    public static LatticeInputType keyboardInputType() {
        throw new Error("Implemented by Mixin");
    }

    public static InputConstants.Key createKey(LatticeInputType type, int value) {
        throw new Error("Implemented by Mixin");
    }

    public static int keyLeftSuper() {
        throw new Error("Implemented by Mixin");
    }

    public static int keyRightSuper() {
        throw new Error("Implemented by Mixin");
    }

}
