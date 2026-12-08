package com.moulberry.lattice.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.moulberry.lattice.LatticeMultiversion;
import com.moulberry.lattice.keybind.KeybindInterface;
import com.moulberry.lattice.keybind.LatticeInputType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.Supplier;

@ApiStatus.Internal
public class KeybindButton extends Button implements WidgetExtraFunctionality {

    private final Component title;
    private final KeybindInterface keybindInterface;
    private final boolean allowModifiers;
    private boolean editing = false;
    private int lastPressedModKey = -1;

    private Collection<Component> lastConflicts = null;

    public KeybindButton(int x, int y, int width, int height, Component title, boolean allowModifiers, KeybindInterface keybindInterface) {
        super(x, y, width, height, title, button -> ((KeybindButton)button).handlePress(), Supplier::get);
        this.allowModifiers = allowModifiers;
        this.title = title;
        this.keybindInterface = keybindInterface;
        this.updateMessage();
    }

    public void extractContents(@NotNull GuiGraphicsExtractor graphics) {
        this.extractContents(graphics, LatticeMultiversion.getMouseX(graphics), LatticeMultiversion.getMouseY(graphics), LatticeMultiversion.getPartialTick(graphics));
    }

    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        this.extractDefaultSprite(graphics);
        this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }

    @Override
    public boolean listeningForRawKeyInput() {
        return this.editing;
    }

    @Override
    public boolean handleRawInput(LatticeInputType inputType, int value, int modifiers, boolean release) {
        var mainInputType = LatticeMultiversion.keyboardInputType();

        if (release) {
            if (this.allowModifiers && inputType == mainInputType && value == this.lastPressedModKey) {
                this.editing = false;
                return true;
            }
            return false;
        }

        if (inputType == mainInputType && value == InputConstants.KEY_ESCAPE) {
            this.keybindInterface.setUnbound();
            this.editing = false;
            return true;
        }

        boolean shiftMod = false;
        boolean ctrlMod = false;
        boolean altMod = false;
        boolean superMod = false;

        if (this.allowModifiers) {
            shiftMod = (modifiers & InputConstants.MOD_SHIFT) != 0;
            ctrlMod = (modifiers & InputConstants.MOD_CONTROL) != 0;
            altMod = (modifiers & InputConstants.MOD_ALT) != 0;
            superMod = (modifiers & InputConstants.MOD_SUPER) != 0;
        }

        boolean continueEditing = false;

        if (this.allowModifiers && inputType == mainInputType) {
            if (value == InputConstants.KEY_LSHIFT || value == InputConstants.KEY_RSHIFT) {
                shiftMod = false;
                continueEditing = true;
                this.lastPressedModKey = value;
            }
            if (value == InputConstants.KEY_LCONTROL || value == InputConstants.KEY_RCONTROL) {
                ctrlMod = false;
                continueEditing = true;
                this.lastPressedModKey = value;
            }
            if (value == InputConstants.KEY_LALT || value == InputConstants.KEY_RALT) {
                altMod = false;
                continueEditing = true;
                this.lastPressedModKey = value;
            }
            if (value == LatticeMultiversion.keyLeftSuper() || value == LatticeMultiversion.keyRightSuper()) {
                superMod = false;
                continueEditing = true;
                this.lastPressedModKey = value;
            }
        }

        this.keybindInterface.setKey(inputType, value, shiftMod, ctrlMod, altMod, superMod);

        if (continueEditing) {
            this.updateMessage();
            return false;
        }

        this.editing = false;
        return true;
    }

    @Override
    public void afterRawInputHandledByAny() {
        this.updateMessage();
    }

    public void updateMessage() {
        this.setTooltip(null);

        Component message = this.keybindInterface.getKeyMessage();
        if (this.editing) {
            message = Component.literal("> ")
                    .append(message.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                    .append(" <")
                    .withStyle(ChatFormatting.YELLOW);
            this.setTooltip(null);
        } else {
            Collection<Component> conflicts = this.keybindInterface.getConflicts();

            if (conflicts == null || conflicts.isEmpty()) {
                this.setTooltip(null);
            } else if (this.lastConflicts != conflicts) {
                this.lastConflicts = conflicts;

                MutableComponent conflictsMessage = Component.empty();

                boolean first = true;
                for (Component conflict : conflicts) {
                    if (first) {
                        first = false;
                    } else {
                        conflictsMessage.append(", ");
                    }
                    conflictsMessage.append(conflict);
                }

                this.setTooltip(Tooltip.create(Component.translatable("controls.keybinds.duplicateKeybinds", conflictsMessage)));

                message = Component.literal("[ ")
                        .append(message.copy().withStyle(ChatFormatting.WHITE))
                        .append(" ]").withStyle(ChatFormatting.RED);
            }
        }
        this.setMessage(Component.translatable("options.generic_value", this.title, message));
    }

    public void handlePress() {
        this.editing = true;
        this.updateMessage();
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused && this.editing) {
            this.editing = false;
            this.updateMessage();
        }
    }

}
