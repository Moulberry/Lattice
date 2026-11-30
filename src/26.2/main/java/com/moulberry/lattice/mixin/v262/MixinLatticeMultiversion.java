package com.moulberry.lattice.mixin.v262;

import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.lattice.keybind.LatticeInputType;
import com.moulberry.lattice.LatticeMultiversion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(LatticeMultiversion.class)
public class MixinLatticeMultiversion {

    @Overwrite
    public static void setScreen(Minecraft minecraft, Screen screen) {
        minecraft.gui.setScreen(screen);
    }

    @Overwrite
    public static int getKeysym(KeyEvent keyEvent) {
        return keyEvent.key();
    }

    @Overwrite
    public static int getScancode(KeyEvent keyEvent) {
        return keyEvent.scancode();
    }

    @Overwrite
    public static LatticeInputType keyboardInputType() {
        return LatticeInputType.KEYSYM;
    }

    @Overwrite
    public static InputConstants.Key createKey(LatticeInputType type, int value) {
        return switch (type) {
            case KEYSYM -> InputConstants.Type.KEYSYM.getOrCreate(value);
            case SCANCODE -> InputConstants.Type.SCANCODE.getOrCreate(value);
            case MOUSE -> InputConstants.Type.MOUSE.getOrCreate(value);
        };
    }

    @Overwrite
    public static int keyLeftSuper() {
        return InputConstants.KEY_LSUPER;
    }

    @Overwrite
    public static int keyRightSuper() {
        return InputConstants.KEY_RSUPER;
    }

}
