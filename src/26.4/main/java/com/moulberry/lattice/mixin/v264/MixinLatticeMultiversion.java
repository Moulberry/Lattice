package com.moulberry.lattice.mixin.v264;

import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.lattice.WidgetFunction;
import com.moulberry.lattice.keybind.LatticeInputType;
import com.moulberry.lattice.LatticeMultiversion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Mixin(LatticeMultiversion.class)
public class MixinLatticeMultiversion {

    @Overwrite
    public static void setScreen(Minecraft minecraft, Screen screen) {
        minecraft.gui.setScreen(screen);
    }

    @Overwrite
    public static int getKeysym(KeyEvent keyEvent) {
        return keyEvent.keycode();
    }

    @Overwrite
    public static int getScancode(KeyEvent keyEvent) {
        return keyEvent.key();
    }

    @Overwrite
    public static LatticeInputType keyboardInputType() {
        return LatticeInputType.SCANCODE;
    }

    @Overwrite
    public static InputConstants.Key createKey(LatticeInputType type, int value) {
        return switch (type) {
            case KEYSYM -> null;
            case SCANCODE -> InputConstants.Type.KEYBOARD.getOrCreate(value);
            case MOUSE -> InputConstants.Type.MOUSE.getOrCreate(value);
        };
    }

    @Overwrite
    public static int keyLeftSuper() {
        return InputConstants.KEY_LGUI;
    }

    @Overwrite
    public static int keyRightSuper() {
        return InputConstants.KEY_RGUI;
    }

    @Overwrite
    public static boolean isVisible(AbstractWidget widget) {
        return widget.isVisible();
    }

    @Overwrite
    public static void setVisible(AbstractWidget widget, boolean visible) {
        widget.setVisible(visible);
    }

    @Overwrite
    public static int getMouseX(GuiGraphicsExtractor graphics) {
        return graphics.mouseX();
    }

    @Overwrite
    public static int getMouseY(GuiGraphicsExtractor graphics) {
        return graphics.mouseY();
    }

    @Overwrite
    public static float getPartialTick(GuiGraphicsExtractor graphics) {
        return graphics.deltaTracker().getGameTimeDeltaPartialTick(true);
    }

    @Overwrite
    public static void extractRenderState(Renderable renderable, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int oldMouseX = graphics.mouseX();
        int oldMouseY = graphics.mouseY();
        if (oldMouseX == mouseX && oldMouseY == mouseY) {
            renderable.extractRenderState(graphics);
        } else {
            try {
                ((GuiGraphicsExtractorAccessor)graphics).lattice$setMouseX(mouseX);
                ((GuiGraphicsExtractorAccessor)graphics).lattice$setMouseY(mouseY);
                renderable.extractRenderState(graphics);
            } finally {
                ((GuiGraphicsExtractorAccessor)graphics).lattice$setMouseX(oldMouseX);
                ((GuiGraphicsExtractorAccessor)graphics).lattice$setMouseY(oldMouseY);
            }
        }
    }

    @Overwrite
    public static void visitComponent(FormattedText formattedText, FormattedText.StyledContentConsumer consumer) {
        formattedText.visitWithoutResult(consumer, Style.EMPTY);
    }

    @Overwrite
    public static WidgetFunction onOffButton(BooleanSupplier initial, Consumer<Boolean> setter) {
        return (font, title, description, width) -> CycleButton.onOffBuilder(initial.getAsBoolean()).create(0, 0, width, 20, title, (cycleButton, bool) -> {
            setter.accept(bool);
        });
    }

    @Overwrite
    @SafeVarargs
    public static <T> WidgetFunction cycleButton(Supplier<T> initial, Consumer<T> setter, T... values) {
        return (font, title, description, width) -> CycleButton.builder(v -> Component.literal(v.toString()), initial.get())
            .withValues(values)
            .create(0, 0, width, 20, title, (btn, object) -> {
                setter.accept(object);
            });
    }

}
