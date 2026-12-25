package com.shinoow.abyssalcraft.platform.mixin.client.patchouli;

import com.shinoow.abyssalcraft.content.guide.client.PagePen;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.gui.GuiBook;

/** Titles that are too long for a page get smaller. */
@Mixin(GuiBook.class)
public abstract class BookTitleMixin {

    @Inject(method = "drawCenteredStringNoShadow(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/util/FormattedCharSequence;III)V",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void abyssalcraft$fit(GuiGraphics graphics, FormattedCharSequence text, int x, int y, int color, CallbackInfo info) {
        PagePen.line(new Canvas(graphics), text, x, y, GuiBook.PAGE_WIDTH, color, true);
        info.cancel();
    }

    @Inject(method = "drawCenteredStringNoShadow(Lnet/minecraft/client/gui/GuiGraphics;Ljava/lang/String;III)V",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void abyssalcraft$fit(GuiGraphics graphics, String text, int x, int y, int color, CallbackInfo info) {
        PagePen.line(new Canvas(graphics), Component.literal(text).getVisualOrderText(), x, y, GuiBook.PAGE_WIDTH, color, true);
        info.cancel();
    }
}
