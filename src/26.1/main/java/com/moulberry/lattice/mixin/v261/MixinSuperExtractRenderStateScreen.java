package com.moulberry.lattice.mixin.v261;

import com.moulberry.lattice.LatticeConfigScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(LatticeConfigScreen.class)
public abstract class MixinSuperExtractRenderStateScreen extends Screen {

    protected MixinSuperExtractRenderStateScreen() {
        super(null);
    }

    @Overwrite
    public void callSuperExtractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

}
