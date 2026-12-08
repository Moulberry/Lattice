package com.moulberry.lattice.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.lattice.LatticeMultiversion;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BooleanSupplier;

@ApiStatus.Internal
public abstract class EditableSlider<T> extends AbstractSliderButton {

    private final EditBox editBox;
    private final Component title;
    private final boolean allowManualInput;
    private long lastEditBoxDefocusMillis = 0;
    private T realValue;

    private String formattingString = null;
    private boolean translateFormattingString = false;

    public EditableSlider(int x, int y, int width, int height, Component title, Font font, boolean allowManualInput, T initial) {
        super(x, y, width, height, CommonComponents.EMPTY, 0);
        this.value = toSliderRange(initial);
        this.editBox = new EditBox(font, x, y, width, height, title);
        this.title = title;
        this.allowManualInput = allowManualInput;
        this.realValue = initial;
        this.updateMessage();
    }

    public abstract double toSliderRange(T value);
    public abstract T fromSliderRange(double value);
    public abstract T fromString(String value);
    public abstract T clampValue(T value);
    public abstract void setValue(T value);

    public void setFormattingString(@Nullable String formattingString) {
        this.setFormattingString(formattingString, false);
    }

    public void setFormattingString(@Nullable String formattingString, boolean translate) {
        if (!Objects.equals(this.formattingString, formattingString) || (formattingString != null && this.translateFormattingString != translate)) {
            this.formattingString = formattingString;
            this.translateFormattingString = translate;
            this.updateMessage();
        }
    }

    public void callSuperExtractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        throw new Error("Implemented by MixinSuperExtractWidgetRenderStateAbstractWidget");
    }

    public void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics) {
        this.extractWidgetRenderState(graphics, LatticeMultiversion.getMouseX(graphics), LatticeMultiversion.getMouseY(graphics), LatticeMultiversion.getPartialTick(graphics));
    }

    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        if (this.editBox.isFocused()) {
            LatticeMultiversion.extractRenderState(this.editBox, graphics, mouseX, mouseY, a);
        } else {
            this.callSuperExtractWidgetRenderState(graphics, mouseX, mouseY, a);
        }
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        this.editBox.setX(x);
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        this.editBox.setY(y);
    }

    @Override
    public void setWidth(int w) {
        super.setWidth(w);
        this.editBox.setWidth(w);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int button = event.button();
        if (button == InputConstants.MOUSE_BUTTON_RIGHT || (event.hasControlDownWithQuirk() && button == InputConstants.MOUSE_BUTTON_LEFT)) {
            if (this.allowManualInput && !this.editBox.isFocused()) {
                setEditBoxFocus(true);
                return true;
            }
        }
        if (this.editBox.isFocused()) {
            return this.editBox.mouseClicked(event, doubleClick);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.editBox.isFocused()) {
            int key = event.key();
            if (key == InputConstants.KEY_ESCAPE || key == InputConstants.KEY_RETURN) {
                setEditBoxFocus(false);
                return true;
            }
            boolean handled = this.editBox.keyPressed(event);

            T value;
            try {
                value = this.clampValue(this.fromString(this.editBox.getValue()));
            } catch (Exception e) {
                this.editBox.setTextColor(0xFFFF0000);
                return handled;
            }

            if (this.realValue != value) {
                this.realValue = value;
                this.value = Math.max(0, Math.min(1, this.toSliderRange(value)));
                this.setValue(value);
            }

            this.editBox.setTextColor(0xFFFFFFFF);
            return handled;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (this.editBox.isFocused()) {
            boolean handled = this.editBox.charTyped(event);

            T value;
            try {
                value = this.clampValue(this.fromString(this.editBox.getValue()));
            } catch (Exception e) {
                this.editBox.setTextColor(0xFFFF0000);
                return handled;
            }

            if (this.realValue != value) {
                this.realValue = value;
                this.value = Math.max(0, Math.min(1, this.toSliderRange(value)));
                this.setValue(value);
            }

            this.editBox.setTextColor(0xFFFFFFFF);
            return handled;
        }
        return super.charTyped(event);
    }

    @Override
    protected void updateMessage() {
        Object formatted = this.realValue;
        if (this.formattingString != null) {
            if (this.translateFormattingString) {
                formatted = I18n.get(this.formattingString, this.realValue);
            } else {
                formatted = String.format(this.formattingString, this.realValue);
            }
        }
        this.setMessage(Component.translatable("options.generic_value", this.title, formatted));
    }

    @Override
    protected void applyValue() {
        T value = this.clampValue(this.fromSliderRange(this.value));
        if (this.realValue != value) {
            this.realValue = value;
            this.setValue(this.realValue);
        }
    }

    @Override
    public boolean isFocused() {
        return super.isFocused() || this.editBox.isFocused();
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused && this.editBox.isFocused()) {
            setEditBoxFocus(false);
            lastEditBoxDefocusMillis = System.currentTimeMillis();
        }
        if (focused && System.currentTimeMillis() - lastEditBoxDefocusMillis <= 50L) {
            lastEditBoxDefocusMillis = 0L;
            setEditBoxFocus(true);
        }
    }

    private void setEditBoxFocus(boolean focused) {
        if (focused == this.editBox.isFocused()) {
            return;
        }
        if (focused) {
            this.editBox.setValue(this.realValue.toString());
            this.editBox.setTextColor(0xFFFFFFFF);
            this.editBox.setFocused(true);
        } else {
            this.updateMessage();
            this.editBox.setFocused(false);
        }
    }

}
