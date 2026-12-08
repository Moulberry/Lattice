package com.moulberry.lattice;

import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.lattice.keybind.LatticeInputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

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

    public static boolean isVisible(AbstractWidget widget) {
        throw new Error("Implemented by Mixin");
    }

    public static void setVisible(AbstractWidget widget, boolean visible) {
        throw new Error("Implemented by Mixin");
    }

    public static int getMouseX(GuiGraphicsExtractor graphics) {
        throw new UnsupportedOperationException();
    }

    public static int getMouseY(GuiGraphicsExtractor graphics) {
        throw new UnsupportedOperationException();
    }

    public static float getPartialTick(GuiGraphicsExtractor graphics) {
        throw new UnsupportedOperationException();
    }

    public static void extractRenderState(Renderable renderable, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        throw new Error("Implemented by Mixin");
    }

    public static void visitComponent(FormattedText formattedText, FormattedText.StyledContentConsumer consumer) {
        throw new Error("Implemented by Mixin");
    }

    static WidgetFunction onOffButton(BooleanSupplier initial, Consumer<Boolean> setter) {
        throw new Error("Implemented by Mixin");
    }

    @SafeVarargs
    static <T> WidgetFunction cycleButton(Supplier<T> initial, Consumer<T> setter, T... values) {
        throw new Error("Implemented by Mixin");
    }

}
