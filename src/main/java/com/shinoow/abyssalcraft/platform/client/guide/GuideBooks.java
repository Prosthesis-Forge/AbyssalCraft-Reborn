package com.shinoow.abyssalcraft.platform.client.guide;

import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import net.minecraft.resources.ResourceLocation;

//? if >=26.4 {
/*import com.shinoow.abyssalcraft.content.guide.client.NecronomiconScreen;
*///?} else {
import com.shinoow.abyssalcraft.platform.ACRef;
import vazkii.patchouli.api.PatchouliAPI;
import vazkii.patchouli.client.book.gui.GuiBookCategory;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;
//?}

/** Shows the Necronomicons: as books of Patchouli, or on the mod's own screen where Patchouli has no release. */
public final class GuideBooks {

    private GuideBooks() {}

    /** Opens a book where it was closed. */
    public static void open(NecronomiconBook book) {
        //? if >=26.4 {
        /*NecronomiconScreen.open(book);
        *///?} else {
        PatchouliAPI.get().openBookGUI(book.id());
        //?}
    }

    /** Opens the list of the entries in a chapter. */
    public static void openChapter(NecronomiconBook book, String chapter) {
        //? if >=26.4 {
        /*NecronomiconScreen.openChapter(book, chapter);
        *///?} else {
        Book shown = BookRegistry.INSTANCE.books.get(book.id());
        shown.getContents().openLexiconGui(new GuiBookCategory(shown, shown.getContents().categories.get(ACRef.id(chapter))), false);
        //?}
    }

    public static void openEntry(NecronomiconBook book, ResourceLocation entry) {
        //? if >=26.4 {
        /*NecronomiconScreen.openEntry(book, entry);
        *///?} else {
        PatchouliAPI.get().openBookEntry(book.id(), entry, 0);
        //?}
    }
}
