package com.moulberry.lattice.mixin.v264;

import com.moulberry.lattice.widget.EditableSlider;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(EditableSlider.class)
public abstract class MixinSuperExtractWidgetRenderStateAbstractSliderButton extends AbstractSliderButton {

    protected MixinSuperExtractWidgetRenderStateAbstractSliderButton() {
        super(0, 0, 0, 0 ,null, 0);
    }

    @Overwrite
    public void callSuperExtractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics);
    }

}
