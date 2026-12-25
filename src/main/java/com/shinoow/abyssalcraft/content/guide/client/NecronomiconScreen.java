package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.content.spell.network.OpenSpellbookMessage;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** A Necronomicon as an open book: its chapters, the entries of a chapter, or an entry. */
public final class NecronomiconScreen extends ScreenCompat implements PagePen.Book {

    private static final String KEYS = "gui.abyssalcraft.necronomicon.";
    // The parts of the picture.
    private static final int PICTURE_WIDTH = 512;
    private static final int PICTURE_HEIGHT = 256;
    private static final int WIDTH = 272;
    private static final int HEIGHT = 180;
    private static final int ARROW_WIDTH = 18;
    private static final int ARROW_HEIGHT = 10;
    private static final int NEXT = WIDTH;
    private static final int PREVIOUS = NEXT + ARROW_WIDTH;
    private static final int BACK = PREVIOUS + ARROW_WIDTH;
    private static final int ORNAMENT_Y = 24;
    private static final int ORNAMENT_WIDTH = 110;
    private static final int ORNAMENT_HEIGHT = 5;
    // The places on the screen, from the corner of the book.
    private static final int LEFT_PAGE = 15;
    private static final int RIGHT_PAGE = 141;
    private static final int PAGE_TOP = 18;
    private static final int ARROW_TOP = 173;
    /** The height of a chapter and of an entry in a list, and how many entries a page has. */
    private static final int CHAPTER_ROW = 17;
    private static final int ENTRY_ROW = 11;
    private static final int ENTRIES = PagePen.HEIGHT / ENTRY_ROW;
    private static final int LARGE_ICON = 48;
    private static final int SPELLBOOK_X = 8;
    private static final int SPELLBOOK_Y = 134;
    /** The box for the words to look for, at the bottom of the left page. */
    private static final int SEARCH_Y = 142;
    private static final int SEARCH_HEIGHT = 9;
    private static final int SEARCH_MARGIN = 3;

    private static final Map<NecronomiconBook, List<BookChapter>> CHAPTERS = new EnumMap<>(NecronomiconBook.class);
    /** Where each book was closed. */
    private static final Map<NecronomiconBook, Place> PLACES = new EnumMap<>(NecronomiconBook.class);

    /**
     * What an open book shows.
     *
     * @param chapter {@code null} for the list of the chapters
     * @param entry   the number of the entry in the chapter, or -1 for their list
     * @param turned  how many pages of the list have been turned
     */
    private record Place(@Nullable BookChapter chapter, int entry, int turned) {

        static final Place START = new Place(null, -1, 0);

        static Place list(BookChapter chapter) {
            return new Place(chapter, -1, 0);
        }
    }

    private final NecronomiconBook book;
    private Place place;
    private List<Component> tooltip = List.of();
    /** What a click does where the mouse is. */
    @Nullable
    private Runnable underMouse;
    @Nullable
    private EditBox searchBox;

    private NecronomiconScreen(NecronomiconBook book, Place place) {
        super(Component.translatable(book.title()));
        this.book = book;
        show(place);
    }

    /** Opens the book where it was closed. */
    public static void open(NecronomiconBook book) {
        Place place = PLACES.getOrDefault(book, Place.START);
        // The book may have been closed in another world.
        boolean isOpen = place.entry() < 0 || isOpen(place.chapter().entries().get(place.entry()));
        ScreenCompat.open(new NecronomiconScreen(book, isOpen ? place : Place.list(place.chapter())));
    }

    public static void openChapter(NecronomiconBook book, String chapter) {
        ScreenCompat.open(new NecronomiconScreen(book, Place.list(find(book, candidate -> candidate.id().equals(chapter)))));
    }

    public static void openEntry(NecronomiconBook book, ResourceLocation entry) {
        BookChapter chapter = find(book, candidate -> position(candidate, entry) >= 0);
        ScreenCompat.open(new NecronomiconScreen(book, new Place(chapter, position(chapter, entry), 0)));
    }

    private static List<BookChapter> chapters(NecronomiconBook book) {
        return CHAPTERS.computeIfAbsent(book, BookChapter::of);
    }

    /** The chapters of a book and those inside them. */
    private static Stream<BookChapter> allChapters(NecronomiconBook book) {
        return chapters(book).stream().flatMap(chapter -> Stream.concat(Stream.of(chapter), chapter.parts().stream()));
    }

    private static BookChapter find(NecronomiconBook book, Predicate<BookChapter> test) {
        return allChapters(book).filter(test).findFirst().orElseThrow();
    }

    private static Place search(NecronomiconBook book, String words) {
        return Place.list(BookChapter.search(words, allChapters(book).flatMap(chapter -> chapter.entries().stream())
            .filter(NecronomiconScreen::isOpen)));
    }

    private static int position(BookChapter chapter, ResourceLocation entry) {
        return chapter.entries().stream().map(BookChapter.Entry::id).toList().indexOf(entry);
    }

    @Override
    protected void init() {
        searchBox = addWidget(new EditBox(font, (width - WIDTH) / 2 + LEFT_PAGE + SEARCH_MARGIN, (height - HEIGHT) / 2 + PAGE_TOP + SEARCH_Y,
            PagePen.WIDTH - 2 * SEARCH_MARGIN, SEARCH_HEIGHT, Component.translatable(KEYS + "search.hint")));
        searchBox.setBordered(false);
        searchBox.setTextColor(colors().buttonText());
        searchBox.setHint(Component.translatable(KEYS + "search.hint").withStyle(ChatFormatting.GRAY));
        searchBox.setValue(words(place));
        searchBox.setResponder(words -> show(words.isBlank() ? Place.START : search(book, words)));
    }

    private void show(Place place) {
        this.place = place;
        PLACES.put(book, place);
        if (place.entry() < 0) return;
        NecronomiconPage page = place.chapter().entries().get(place.entry()).page();
        if (page != null) ACNetwork.sendToServer(new NecronomiconPageActionMessage(page.id()));
    }

    private void turnTo(Place place) {
        // The box answers to its new words, so it comes first.
        if (!searchBox.getValue().equals(words(place))) searchBox.setValue(words(place));
        show(place);
        Minecraft.getInstance().player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void drawContents(Canvas canvas) {
        tooltip = List.of();
        underMouse = null;
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        part(canvas, left, top, 0, 0, WIDTH, HEIGHT);
        PagePen leftPage = new PagePen(canvas, left + LEFT_PAGE, top + PAGE_TOP, this);
        PagePen rightPage = new PagePen(canvas, left + RIGHT_PAGE, top + PAGE_TOP, this);
        boolean canSearch = place.chapter() == null || BookChapter.isSearch(place.chapter()) && place.entry() < 0 && place.turned() == 0;
        show(searchBox, canSearch);
        if (place.chapter() == null) {
            leftPage.title(title, 0);
            leftPage.text(List.of(Component.translatable(KEYS + "intro.text")), PagePen.BODY);
            chapters(rightPage, chapters(book), 0);
        } else if (place.entry() < 0) {
            chapter(place.chapter(), leftPage, rightPage);
        } else {
            entry(place.chapter().entries().get(place.entry()), leftPage, rightPage);
        }
        if (canSearch) {
            canvas.fill(searchBox.getX() - SEARCH_MARGIN, searchBox.getY() - SEARCH_MARGIN,
                searchBox.getX() + searchBox.getWidth() + SEARCH_MARGIN, searchBox.getY() + SEARCH_HEIGHT + SEARCH_MARGIN - 1, colors().button());
            draw(canvas, searchBox);
        }
        arrow(canvas, PREVIOUS, left + 8, top + ARROW_TOP, turned(-1));
        arrow(canvas, BACK, left + (WIDTH - ARROW_WIDTH) / 2, top + ARROW_TOP, back());
        arrow(canvas, NEXT, left + WIDTH - ARROW_WIDTH - 8, top + ARROW_TOP, turned(1));
        if (!tooltip.isEmpty()) canvas.tooltip(tooltip, mouseX(), mouseY());
    }

    private void chapters(PagePen pen, List<BookChapter> chapters, int y) {
        for (BookChapter chapter : chapters) {
            if (pen.mark(y, CHAPTER_ROW)) underMouse = () -> turnTo(Place.list(chapter));
            pen.icon(chapter.icon(), 0, y, 16);
            pen.line(chapter.title(), 20, y + 4);
            y += CHAPTER_ROW;
        }
    }

    /** The first left page tells what the chapter is about; the list goes on over all other pages. */
    private void chapter(BookChapter chapter, PagePen left, PagePen right) {
        int first = place.turned() * 2 * ENTRIES;
        if (place.turned() == 0) {
            left.title(chapter.title(), 0);
            left.text(List.of(chapter.description()), PagePen.BODY);
            left.icon(chapter.icon(), (PagePen.WIDTH - LARGE_ICON) / 2, PagePen.HEIGHT - LARGE_ICON - 16, LARGE_ICON);
            chapters(right, chapter.parts(), 0);
        } else {
            entries(left, chapter, first - ENTRIES);
        }
        entries(right, chapter, first);
    }

    private void entries(PagePen pen, BookChapter chapter, int first) {
        int last = Math.min(first + ENTRIES, chapter.entries().size());
        for (int number = first; number < last; number++) {
            BookChapter.Entry entry = chapter.entries().get(number);
            int y = (number - first) * ENTRY_ROW;
            boolean over = pen.mark(y, ENTRY_ROW);
            pen.icon(entry.icon(), 1, y + 1, 8);
            if (isOpen(entry)) {
                pen.line(entry.title(), 12, y + 1);
                Place target = new Place(chapter, number, 0);
                if (over) underMouse = () -> turnTo(target);
            } else {
                LockedPages.Look look = LockedPages.look(entry.id());
                pen.line(look.name(), 12, y + 1);
                if (over) tooltip = look.hint();
            }
        }
    }

    private void entry(BookChapter.Entry entry, PagePen left, PagePen right) {
        entry.left().accept(left);
        entry.right().accept(right);
        if (entry.hasSpellbook() && right.button(SubjectPages.SPELLBOOK, SPELLBOOK_X, SPELLBOOK_Y)) {
            underMouse = () -> ACNetwork.sendToServer(new OpenSpellbookMessage());
        }
    }

    /** Whether the player may read an entry. */
    private static boolean isOpen(BookChapter.Entry entry) {
        if (entry.page() == null || entry.page().research() == null) return true;
        Research research = Researches.get(entry.page().research());
        // One page needs a research that does not exist, so nobody ever reads it.
        return research != null && KnowledgeGate.isKnown(Minecraft.getInstance().player, research);
    }

    /** What the book shows after one page forwards or backwards, or {@code null} at the end. */
    @Nullable
    private Place turned(int direction) {
        BookChapter chapter = place.chapter();
        if (chapter == null) return null;
        List<BookChapter.Entry> entries = chapter.entries();
        if (place.entry() < 0) {
            int turned = place.turned() + direction;
            return turned >= 0 && turned * 2 * ENTRIES - ENTRIES < entries.size() ? new Place(chapter, -1, turned) : null;
        }
        for (int number = place.entry() + direction; number >= 0 && number < entries.size(); number += direction) {
            if (isOpen(entries.get(number))) return new Place(chapter, number, 0);
        }
        return null;
    }

    /** The list that leads to what the book shows, or {@code null} at the beginning. */
    @Nullable
    private Place back() {
        BookChapter chapter = place.chapter();
        if (chapter == null) return null;
        // The page of the list that has the entry.
        if (place.entry() >= 0) return new Place(chapter, -1, (place.entry() + ENTRIES) / (2 * ENTRIES));
        return chapters(book).stream().filter(whole -> whole.parts().contains(chapter)).findFirst().map(Place::list).orElse(Place.START);
    }

    private void arrow(Canvas canvas, int u, int x, int y, @Nullable Place target) {
        if (target == null) return;
        boolean over = isMouseOver(x, y, ARROW_WIDTH, ARROW_HEIGHT);
        part(canvas, x, y, u, over ? ARROW_HEIGHT : 0, ARROW_WIDTH, ARROW_HEIGHT);
        if (over) underMouse = () -> turnTo(target);
    }

    private void part(Canvas canvas, int x, int y, int u, int v, int width, int height) {
        canvas.picture(book.picture(), x, y, u, v, width, height, PICTURE_WIDTH, PICTURE_HEIGHT);
    }

    @Override
    protected boolean onClick(boolean isLeft) {
        if (!isLeft) return go(back());
        if (underMouse == null) return false;
        underMouse.run();
        return true;
    }

    @Override
    protected boolean onScroll(double up) {
        return go(turned(up > 0.0D ? -1 : 1));
    }

    /** What the reader was looking for at a place, or nothing. */
    private static String words(Place place) {
        return place.chapter() != null && BookChapter.isSearch(place.chapter()) ? place.chapter().id().substring(BookChapter.SEARCH.length()) : "";
    }

    private boolean go(@Nullable Place target) {
        if (target == null) return false;
        turnTo(target);
        return true;
    }

    @Override
    public boolean isMouseOver(int x, int y, int width, int height) {
        return mouseX() >= x && mouseX() < x + width && mouseY() >= y && mouseY() < y + height;
    }

    /** A click on the item leads to the page that tells how to make it. */
    @Override
    public void showItem(ItemStack stack) {
        tooltip = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
        Place maker = maker(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (maker == null) return;
        tooltip.add(Component.translatable(KEYS + "look_up").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        underMouse = () -> turnTo(maker);
    }

    /** Another entry about making an item, or {@code null}. */
    @Nullable
    private Place maker(ResourceLocation item) {
        for (BookChapter chapter : chapters(book)) {
            for (int number = 0; number < chapter.entries().size(); number++) {
                BookChapter.Entry entry = chapter.entries().get(number);
                boolean isShown = place.entry() >= 0 && place.chapter().entries().get(place.entry()) == entry;
                if (item.equals(entry.makes()) && !isShown && isOpen(entry)) return new Place(chapter, number, 0);
            }
        }
        return null;
    }

    @Override
    public BookColors colors() {
        return BookColors.of(book);
    }

    @Override
    public void underline(Canvas canvas, int x, int y) {
        part(canvas, x + (PagePen.WIDTH - ORNAMENT_WIDTH) / 2, y, WIDTH, ORNAMENT_Y, ORNAMENT_WIDTH, ORNAMENT_HEIGHT);
    }
}
