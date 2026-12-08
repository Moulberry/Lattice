package com.moulberry.lattice.mixin.v264;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccessor {

    @Accessor("mouseX")
    @Mutable
    void lattice$setMouseX(int mouseX);

    @Accessor("mouseY")
    @Mutable
    void lattice$setMouseY(int mouseY);

}
