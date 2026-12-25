package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.content.guide.client.NecronomiconScreen;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagStorage;
import com.shinoow.abyssalcraft.content.spell.network.OpenSpellbookMessage;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import com.shinoow.abyssalcraft.platform.client.guide.GuideBooks;
import com.shinoow.abyssalcraft.platform.dev.client.ClientDevCompat;
import com.shinoow.abyssalcraft.platform.player.PermissionCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Every screen of the mod with something in it, and one page of every kind in the Necronomicon. */
final class ScreenGallery {

    private static final int WAIT = 15;
    private static final BlockPos SITE = new BlockPos(2, -60, 2);
    private static final NecronomiconBook BOOK = NecronomiconBook.ABYSSALNOMICON;
    private static final List<String> LONG_TITLES = List.of("recipe/crafting_necronomicon_c", "ritual/abyssal_wasteland_staff_of_rending",
        "ritual/resurrection", "ritual/portal", "spell/compass");

    private ScreenGallery() {}

    static List<Gallery.Picture> pictures() {
        List<Gallery.Picture> pictures = new ArrayList<>();
        block(pictures, "crystallizer", "abyssalcraft:abyssalnite_ore", "minecraft:blaze_rod");
        block(pictures, "transmutator", "abyssalcraft:abyssalnite_ore", "minecraft:blaze_rod");
        block(pictures, "engraver", "abyssalcraft:coin", "abyssalcraft:cthulhu_engraving");
        block(pictures, "materializer", "abyssalcraft:crystalbag_huge", "abyssalcraft:abyssalnomicon");
        block(pictures, "research_table");
        block(pictures, "sequential_brewing_stand", "minecraft:potion", "minecraft:potion", "minecraft:potion", "minecraft:nether_wart");
        block(pictures, "rending_pedestal", "abyssalcraft:staff_of_rending");
        block(pictures, "state_transformer", "abyssalcraft:stone_tablet");
        block(pictures, "energydepositioner", "abyssalcraft:abyssalnomicon");
        block(pictures, "energycontainer", "abyssalcraft:abyssalnomicon");
        block(pictures, "crate", "minecraft:diamond", "abyssalcraft:coin");
        for (String item : List.of("crystalbag_small", "crystalbag_huge", "spirit_tablet", "book_of_many_faces", "abyssalnomicon")) {
            pictures.add(picture(item, hold(item), ScreenGallery::useHeldItem));
        }
        pictures.add(picture("spellbook", hold("abyssalnomicon"), () -> ACNetwork.sendToServer(new OpenSpellbookMessage())));
        pictures.add(picture("spirit_tablet_overlay", hold("spirit_tablet"), () -> {}));
        pictures.add(picture("chapter-locked", () -> NecronomiconScreen.openChapter(BOOK, "information")));
        pictures.add(picture("unlocked", onServer(player -> player.level().getServer().getCommands()
            .performPrefixedCommand(PermissionCompat.withCheats(player.createCommandSourceStack()), "acunlockallknowledge"))));
        if (Platform.HAS_PATCHOULI) {
            book(pictures, "patchouli", chapter -> GuideBooks.openChapter(BOOK, chapter), entry -> GuideBooks.openEntry(BOOK, ACRef.id(entry)));
        }
        for (NecronomiconBook book : NecronomiconBook.values()) {
            pictures.add(picture("book-" + book.id().getPath(), () -> NecronomiconScreen.open(book)));
        }
        Runnable staff = () -> NecronomiconScreen.openEntry(BOOK, ACRef.id("ritual/abyssal_wasteland_staff_of_rending"));
        Runnable atItem = () -> onBook(199, 84, ClientDevCompat::pointAt);
        Runnable atArrowBack = () -> onBook(136, 178, ClientDevCompat::pointAt);
        Runnable clickArrowBack = () -> onBook(136, 178, ClientDevCompat::click);
        pictures.add(picture("book-item-under-mouse", staff, atItem));
        pictures.add(picture("book-item-clicked", staff, atItem, () -> onBook(199, 84, ClientDevCompat::click)));
        pictures.add(picture("book-start", staff, atArrowBack, clickArrowBack, clickArrowBack));
        pictures.add(picture("book-search", staff, atArrowBack, clickArrowBack, clickArrowBack,
            () -> onBook(35, 164, ClientDevCompat::click), () -> ClientDevCompat.type("staff")));
        book(pictures, "book", chapter -> NecronomiconScreen.openChapter(BOOK, chapter),
            entry -> NecronomiconScreen.openEntry(BOOK, ACRef.id(entry)));
        return pictures;
    }

    private static Gallery.Picture picture(String name, Runnable... steps) {
        List<Runnable> all = new ArrayList<>(List.of(() -> {
            if (ScreenCompat.current() != null) ScreenCompat.current().onClose();
        }));
        all.addAll(List.of(steps));
        return new Gallery.Picture(name, WAIT, all);
    }

    /** The first entry of every kind of page and of every chapter of researches. */
    private static Map<String, String> entries() {
        Map<String, String> entries = new TreeMap<>();
        entries.put("spellbook", "information/spellbook");
        for (NecronomiconPage page : NecronomiconPages.all()) {
            entries.putIfAbsent(page.category().id() + "-" + page.kind().name().toLowerCase(Locale.ROOT), page.entry().getPath());
        }
        for (Research research : Researches.ALL) {
            entries.putIfAbsent("research-" + research.category().id(), "research/" + research.id().getPath());
        }
        return entries;
    }

    /** Does something at a place of the open Necronomicon, counted from its corner. */
    private static void onBook(int x, int y, BiConsumer<Integer, Integer> action) {
        Screen screen = ScreenCompat.current();
        action.accept((screen.width - 272) / 2 + x, (screen.height - 180) / 2 + y);
    }

    /** Pages of a Necronomicon, on the screen that players get or on the mod's own one. */
    private static void book(List<Gallery.Picture> pictures, String name, Consumer<String> chapters, Consumer<String> entries) {
        for (String chapter : List.of("information", "recipe", "research", "research/entity")) {
            pictures.add(picture(name + "-chapter-" + chapter.replace('/', '-'), () -> chapters.accept(chapter)));
        }
        entries().forEach((kind, entry) -> pictures.add(picture(name + "-" + kind, () -> entries.accept(entry))));
        for (String entry : LONG_TITLES) pictures.add(picture(name + "-" + entry.replace('/', '-'), () -> entries.accept(entry)));
    }

    private interface Task {
        void run(ServerPlayer player);
    }

    private static Runnable onServer(Task task) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        return () -> server.execute(() -> task.run(server.getPlayerList().getPlayers().get(0)));
    }

    /** An item with something in it, if it holds anything. */
    private static ItemStack stack(ServerPlayer player, String id) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ACRef.parse(id)));
        if (stack.getItem() instanceof IEnergyContainerItem energy) energy.addEnergy(stack, 1000.0F);
        if (CrystalBagStorage.isBag(stack)) {
            NonNullList<ItemStack> contents = CrystalBagStorage.load(stack, player.level().registryAccess());
            List<ItemStack> crystals = BuiltInRegistries.ITEM.stream().map(item -> new ItemStack(item, 64))
                .filter(CrystalBagStorage::isCrystal).toList();
            for (int slot = 0; slot < contents.size() - 1; slot++) contents.set(slot, crystals.get(slot % crystals.size()));
            CrystalBagStorage.save(stack, contents, player.level().registryAccess());
        }
        return stack;
    }

    private static Runnable hold(String item) {
        return onServer(player -> player.setItemInHand(InteractionHand.MAIN_HAND, stack(player, "abyssalcraft:" + item)));
    }

    private static void useHeldItem() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
    }

    private static void block(List<Gallery.Picture> pictures, String id, String... contents) {
        pictures.add(picture(id, onServer(player -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.connection.teleport(SITE.getX() + 0.5D, SITE.getY(), SITE.getZ() + 3.0D, 180.0F, 20.0F);
            player.level().setBlockAndUpdate(SITE, BuiltInRegistries.BLOCK.get(ACRef.id(id)).defaultBlockState());
            if (!(player.level().getBlockEntity(SITE) instanceof Container container)) return;
            for (int slot = 0; slot < contents.length; slot++) container.setItem(slot, stack(player, contents[slot]));
            container.setChanged();
        }), () -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gameMode.useItemOn(minecraft.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(SITE), Direction.UP, SITE, false));
        }));
    }
}
