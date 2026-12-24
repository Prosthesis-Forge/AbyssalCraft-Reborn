package com.shinoow.abyssalcraft.platform.mixin.client.guide;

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

import com.shinoow.abyssalcraft.content.guide.client.LockedPages;

/** Patchouli calls every locked entry "Locked". The entries of the mod show a name and a hint of their own. */
@Mixin(GuiButtonEntry.class)
public abstract class LockedEntryMixin {

    @Shadow(remap = false) @Final
    private GuiBook parent;
    @Shadow(remap = false) @Final
    private BookEntry entry;

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent abyssalcraft$lockedName(String key) {
        LockedPages.Look look = LockedPages.look(entry.getId());
        if (look == null) return Component.translatable(key);
        if (((AbstractWidget) (Object) this).isHoveredOrFocused()) parent.setTooltip(look.hint());
        return look.name().copy();
    }
}
