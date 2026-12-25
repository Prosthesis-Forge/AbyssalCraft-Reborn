package com.shinoow.abyssalcraft.platform.mixin.client.patchouli;

import com.shinoow.abyssalcraft.content.guide.client.LockedPages;
import com.shinoow.abyssalcraft.content.guide.client.PagePen;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.button.GuiButtonEntry;

/**
 * The list of the entries. Patchouli calls every locked entry "Locked"; those of the mod show a name and a hint of their
 * own. Long names get smaller instead of leaving the page.
 */
@Mixin(GuiButtonEntry.class)
public abstract class EntryButtonMixin {

    /** The icon on the left and the mark on the right. */
    private static final int BESIDE = 18;
    //? if >=26.1 {
    /*private static final String DRAWING = "extractContents";
    private static final String NAME = "Lnet/minecraft/client/gui/GuiGraphics;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V";
    *///?} else {
    private static final String DRAWING = "renderWidget";
    private static final String NAME = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I";
    //?}

    @Shadow(remap = false) @Final
    private GuiBook parent;
    @Shadow(remap = false) @Final
    private BookEntry entry;

    @Redirect(method = DRAWING, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent abyssalcraft$lockedName(String key) {
        LockedPages.Look look = LockedPages.look(entry.getId());
        if (look == null) return Component.translatable(key);
        if (((AbstractWidget) (Object) this).isHoveredOrFocused()) parent.setTooltip(look.hint());
        return look.name().copy();
    }

    @Redirect(method = DRAWING, at = @At(value = "INVOKE", target = NAME))
    private /*? if >=26.1 {*//*void*//*?} else {*/int/*?}*/ abyssalcraft$fitName(GuiGraphics graphics, Font font, Component name, int x, int y,
                                                                          int color, boolean shadow) {
        PagePen.line(new Canvas(graphics), name.getVisualOrderText(), x, y, GuiBook.PAGE_WIDTH - BESIDE, color, false);
        //? if <26.1 {
        return x;
        //?}
    }
}
