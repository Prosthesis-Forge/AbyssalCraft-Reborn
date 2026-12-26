package com.shinoow.abyssalcraft.platform.datagen;

import com.google.common.hash.Hashing;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.platform.data.CommonTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

//? if forge || >=26.1 {
import com.google.gson.JsonPrimitive;
//?}

//? if forge {
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
*///?}

/**
 * Writes data files in the folders and the form of the running version. A generator only says what to write: the kind
 * of file, its id and its content. An id without a namespace belongs to the mod, and {@code c:} stands for the tags
 * that mods share.
 */
public final class Datagen {

    /** Whether enchantments are data files; on 1.20.1 they are registered in code. */
    //? if >=1.21 {
    /*public static final boolean HAS_ENCHANTMENT_FILES = true;
    *///?} else {
    public static final boolean HAS_ENCHANTMENT_FILES = false;
    //?}

    /** The folder of the hand-written resources, given by the build. */
    private static final String RESOURCES_PROPERTY = "abyssalcraft.resources";
    private static final List<Generator> GENERATORS = new ArrayList<>();
    /** The files written so far, because two generators must not write the same one. */
    private static final Set<String> WRITTEN = new HashSet<>();

    private Datagen() {}

    /** The kinds of files, with the folder that each has on the running version. */
    public enum Kind {
        BLOCKSTATE("assets", "blockstates", "blockstates"),
        MODEL("assets", "models", "models"),
        /** What an item shows, from 26.1 on. */
        ITEM_DEFINITION("assets", "items", "items"),
        /** The textures of worn armor, from 26.1 on. */
        WORN_ARMOR("assets", "equipment", "equipment"),
        RECIPE("data", "recipes", "recipe"),
        ADVANCEMENT("data", "advancements", "advancement"),
        LOOT_TABLE("data", "loot_tables", "loot_table"),
        BLOCK_TAG("data", "tags/blocks", "tags/block"),
        ITEM_TAG("data", "tags/items", "tags/item"),
        ENTITY_TAG("data", "tags/entity_types", "tags/entity_type"),
        FLUID_TAG("data", "tags/fluids", "tags/fluid"),
        ENCHANTMENT("data", "enchantment", "enchantment"),
        ENCHANTMENT_TAG("data", "tags/enchantment", "tags/enchantment"),
        BIOME_MODIFIER("data", "forge/biome_modifier", "neoforge/biome_modifier"),
        LOOT_MODIFIER("data", "loot_modifiers", "loot_modifiers"),
        STRUCTURE("data", "structures", "structure", ".nbt"),
        DATA("data", "", "");

        private final String pack;
        private final String folder;
        private final String sourceFolder;
        private final String extension;

        Kind(String pack, String forge, String neoForge) {
            this(pack, forge, neoForge, ".json");
        }

        Kind(String pack, String forge, String neoForge, String extension) {
            this.pack = pack;
            //? if forge {
            this.folder = forge;
            //?} else {
            /*this.folder = neoForge;
            *///?}
            this.sourceFolder = neoForge;
            this.extension = extension;
        }

        /** The path of the file {@code id} in the resources of the running version. */
        public String path(String id) {
            return path(id, folder);
        }

        /** The path of the file {@code id} in the hand-written resources, whose folders have their newest names. */
        public String sourcePath(String id) {
            return path(id, sourceFolder);
        }

        private String path(String id, String folder) {
            String full = id(id);
            int colon = full.indexOf(':');
            return pack + "/" + full.substring(0, colon) + "/" + (folder.isEmpty() ? "" : folder + "/")
                + full.substring(colon + 1) + extension;
        }
    }

    /** Receives the files of a generator. */
    public interface Sink {

        void json(Kind kind, String id, JsonElement json);

        /** Writes a hand-written file in the form of the running version, which replaces the source. */
        void converted(String path, JsonElement json);

        /** The same for a file that is no text. */
        void converted(String path, byte[] bytes);

        /** The registries of the data run. */
        HolderLookup.Provider registries();

        /** The folder that receives the generated files. */
        Path output();
    }

    /** The ingredient that is a bottle of water and no other potion. */
    public static final String WATER_BOTTLE = "minecraft:potion{water}";

    /** Whether the data run can make item stacks. From 26.1 on only a server gives the items their components. */
    public static final boolean HAS_ITEM_STACKS = /*? if >=26.1 {*//*false*//*?} else {*/true/*?}*/;

    private record Generator(String name, Consumer<Sink> body) {}

    /** Adds a generator. They run one after another, in this order. */
    public static void add(String name, Consumer<Sink> body) {
        GENERATORS.add(new Generator(name, body));
    }

    /** The folder of the hand-written resources. */
    public static Path resources() {
        return Path.of(System.getProperty(RESOURCES_PROPERTY));
    }

    /** Whether the hand-written resources hold this file. */
    public static boolean isHandWritten(String path) {
        return Files.isRegularFile(resources().resolve(path));
    }

    /** Whether this run has written the file. The output folder may still hold files of an earlier run. */
    public static boolean isWritten(String path) {
        return WRITTEN.contains(path);
    }

    /** Whether the mod already has the file, by hand or from an earlier generator. */
    public static boolean exists(Kind kind, String id) {
        return isHandWritten(kind.sourcePath(id)) || isWritten(kind.path(id));
    }

    /** The full id: the namespace of the mod is the default, and {@code c:} becomes the one of the loader. */
    public static String id(String id) {
        return id.indexOf(':') < 0 ? ModInfo.MOD_ID + ":" + id : CommonTags.resolve(id);
    }

    /** The namespace of the loader, for its own kinds of data. */
    public static String loader(String path) {
        //? if forge {
        return "forge:" + path;
        //?} else {
        /*return "neoforge:" + path;
        *///?}
    }

    /** Writes loot modifiers by their ids. Up to 1.21.1 only those that a common list names have an effect. */
    public static void lootModifiers(Sink sink, Map<String, JsonObject> modifiers) {
        modifiers.forEach((id, modifier) -> sink.json(Kind.LOOT_MODIFIER, id, modifier));
        //? if <26.1 {
        sink.json(Kind.LOOT_MODIFIER, loader("global_loot_modifiers"),
            Json.object("replace", false, "entries", Json.strings(modifiers.keySet().stream().map(Datagen::id).toList())));
        //?}
    }

    /** A recipe ingredient: an item, or a tag written as {@code #tag}. */
    public static JsonElement ingredient(String itemOrTag) {
        if (itemOrTag.equals(WATER_BOTTLE)) return waterBottle();
        //? if >=26.1 {
        /*return new JsonPrimitive(itemOrTag.startsWith("#") ? "#" + id(itemOrTag.substring(1)) : id(itemOrTag));
        *///?} else {
        JsonObject json = new JsonObject();
        if (itemOrTag.startsWith("#")) {
            json.addProperty("tag", id(itemOrTag.substring(1)));
        } else {
            json.addProperty("item", id(itemOrTag));
        }
        return json;
        //?}
    }

    private static JsonObject waterBottle() {
        //? if >=1.21 {
        /*return Json.object(/^? if >=26.1 {^//^"neoforge:ingredient_type"^//^?} else {^/"type"/^?}^/, "neoforge:components",
            "items", "minecraft:potion", "components",
            Json.object("minecraft:potion_contents", Json.object("potion", "minecraft:water")));
        *///?} else {
        return Json.object("type", "forge:partial_nbt", "item", "minecraft:potion", "nbt", Json.object("Potion", "minecraft:water"));
        //?}
    }

    /** The reference to a texture that is not part of a model. */
    public static String texture(String name) {
        //? if >=26.1 {
        /*return id(name);
        *///?} else {
        String id = id(name);
        return id.replace(":", ":textures/") + ".png";
        //?}
    }

    /** The result of a recipe. */
    public static JsonObject result(String item, int count) {
        JsonObject json = item(item);
        if (count != 1) json.addProperty("count", count);
        return json;
    }

    /** The result of a furnace recipe. */
    public static JsonElement cookingResult(String item, int count) {
        //? if forge {
        if (count == 1) return new JsonPrimitive(id(item));
        //?}
        return result(item, count);
    }

    /** The same recipe, loaded only while some item has the tag. */
    public static JsonObject whenTagFilled(JsonObject recipe, String tag) {
        JsonObject empty = new JsonObject();
        empty.addProperty("type", loader("tag_empty"));
        empty.addProperty("tag", id(tag));
        JsonObject filled = new JsonObject();
        filled.addProperty("type", loader("not"));
        filled.add("value", empty);
        JsonArray conditions = new JsonArray();
        conditions.add(filled);
        //? if forge {
        recipe.add("conditions", conditions);
        //?} else {
        /*recipe.add("neoforge:conditions", conditions);
        *///?}
        return recipe;
    }

    /** An item on its own, as in a recipe result or an advancement icon. */
    public static JsonObject item(String item) {
        JsonObject json = new JsonObject();
        //? if forge {
        json.addProperty("item", id(item));
        //?} else {
        /*json.addProperty("id", id(item));
        *///?}
        return json;
    }

    /** The loot function that adds up to {@code count} items for each level of Looting. */
    public static JsonObject looting(JsonElement count) {
        JsonObject json = new JsonObject();
        //? if forge {
        json.addProperty("function", "minecraft:looting_enchant");
        //?} else {
        /*json.addProperty("function", "minecraft:enchanted_count_increase");
        json.addProperty("enchantment", "minecraft:looting");
        *///?}
        json.add("count", count);
        return json;
    }

    /** The loot condition that passes at {@code chance}, more often for each level of Looting. */
    public static JsonObject chanceWithLooting(float chance, float perLevel) {
        JsonObject json = new JsonObject();
        //? if forge {
        json.addProperty("condition", "minecraft:random_chance_with_looting");
        json.addProperty("chance", chance);
        json.addProperty("looting_multiplier", perLevel);
        //?} else {
        /*json.addProperty("condition", "minecraft:random_chance_with_enchanted_bonus");
        json.addProperty("enchantment", "minecraft:looting");
        json.addProperty("unenchanted_chance", chance);
        JsonObject enchanted = new JsonObject();
        enchanted.addProperty("type", "minecraft:linear");
        enchanted.addProperty("base", chance + perLevel);
        enchanted.addProperty("per_level_above_first", perLevel);
        json.add("enchanted_chance", enchanted);
        *///?}
        return json;
    }

    /** The loot condition that the tool has Silk Touch. */
    public static JsonObject silkTouch() {
        JsonObject levels = new JsonObject();
        levels.addProperty("min", 1);
        JsonObject enchantment = new JsonObject();
        enchantment.add("levels", levels);
        JsonArray enchantments = new JsonArray();
        enchantments.add(enchantment);
        JsonObject predicate = new JsonObject();
        //? if forge {
        enchantment.addProperty("enchantment", "minecraft:silk_touch");
        predicate.add("enchantments", enchantments);
        //?} else {
        /*enchantment.addProperty("enchantments", "minecraft:silk_touch");
        JsonObject components = new JsonObject();
        components.add("minecraft:enchantments", enchantments);
        predicate.add("predicates", components);
        *///?}
        JsonObject json = new JsonObject();
        json.addProperty("condition", "minecraft:match_tool");
        json.add("predicate", predicate);
        return json;
    }

    /** The loot condition that the tool is a pair of shears. */
    public static JsonObject shears() {
        JsonObject predicate = new JsonObject();
        //? if forge {
        JsonArray items = new JsonArray();
        items.add("minecraft:shears");
        predicate.add("items", items);
        //?} else {
        /*predicate.addProperty("items", "minecraft:shears");
        *///?}
        JsonObject json = new JsonObject();
        json.addProperty("condition", "minecraft:match_tool");
        json.add("predicate", predicate);
        return json;
    }

    /** The condition of an advancement that something happens to this kind of creature. */
    public static JsonObject isCreature(String creature) {
        //? if >=26.4 {
        /*return Json.object("type", "minecraft:entity_properties", "entity", "this",
            "predicate", Json.object("minecraft:entity_type", id(creature)));
        *///?} else {
        return Json.object("type", id(creature));
        //?}
    }

    /** The block tag that asks for a tool of at least {@code level}. */
    public static String toolLevelTag(int level) {
        return switch (level) {
            case 1 -> "minecraft:needs_stone_tool";
            case 2 -> "minecraft:needs_iron_tool";
            case 3 -> "minecraft:needs_diamond_tool";
            case 4 -> loader("needs_netherite_tool");
            case 5 -> "requires_refined_coralium_tool";
            case 6 -> "requires_dreadium_tool";
            case 8 -> "requires_ethaxium_tool";
            default -> throw new IllegalArgumentException("No tool has the level " + level);
        };
    }

    /** The tag of the blocks that hoes till, where the game asks a tag. In the other versions an event tells it. */
    public static Optional<String> tillable() {
        return /*? if >=26.4 {*//*Optional.of("minecraft:turns_into_farmland")*//*?} else {*/Optional.empty()/*?}*/;
    }

    /** The tags of the liquids to swim in, where the game asks tags. In the other versions the liquids tell it themselves. */
    public static List<String> swimmable() {
        return /*? if >=26.4 {*//*List.of("minecraft:swimmable", "minecraft:entity_floatable", loader("dismounts_entities"))*//*?} else {*/List.of()/*?}*/;
    }

    /** What each tier of tools cannot harvest, where the game asks for it as a tag. */
    public static void toolTierTags(BiConsumer<String, String[]> tags) {
        //? if neoforge {
        /*String coralium = "#" + toolLevelTag(5);
        String dreadium = "#" + toolLevelTag(6);
        String ethaxium = "#" + toolLevelTag(8);
        for (String tier : new String[] {"minecraft:incorrect_for_wooden_tool", "minecraft:incorrect_for_gold_tool",
            "minecraft:incorrect_for_stone_tool", "minecraft:incorrect_for_iron_tool",
            "minecraft:incorrect_for_diamond_tool", "minecraft:incorrect_for_netherite_tool",
            "incorrect_for_abyssalnite_tool"}) {
            tags.accept(tier, new String[] {coralium, dreadium, ethaxium});
        }
        tags.accept("incorrect_for_darkstone_tool", new String[] {"#minecraft:incorrect_for_stone_tool"});
        tags.accept("incorrect_for_refined_coralium_tool", new String[] {dreadium, ethaxium});
        tags.accept("incorrect_for_dreadium_tool", new String[] {ethaxium});
        tags.accept("incorrect_for_ethaxium_tool", new String[0]);
        *///?}
    }

    /** Hooks the generators into the data run; {@code generators} adds them. */
    public static void attach(IEventBus modBus, Runnable generators) {
        add("Shaders", ShaderFiles::write);
        //? if >=1.21 {
        /*add("Structure templates", CurrentTemplates::write);
        *///?}
        //? if >=26.1 {
        /*add("Hand-written data", HandWrittenData::write);
        modBus.addListener((GatherDataEvent.Client event) -> {
        *///?} else {
        modBus.addListener((GatherDataEvent event) -> {
        //?}
            generators.run();
            for (Generator generator : GENERATORS) {
                //? if >=26.4 {
                /*event.addProvider((DataProvider.Factory<DataProvider>) output -> provider(generator, output.getOutputFolder(), event.registries()));
                *///?} else {
                event.getGenerator().addProvider(true,
                    provider(generator, event.getGenerator().getPackOutput().getOutputFolder(), event.getLookupProvider()));
                //?}
            }
        });
    }

    private static DataProvider provider(Generator generator, Path output, CompletableFuture<HolderLookup.Provider> lookup) {
        return new DataProvider() {
            @Override
            public CompletableFuture<?> run(CachedOutput cache) {
                return lookup.thenCompose(registries -> {
                    List<CompletableFuture<?>> files = new ArrayList<>();
                    generator.body().accept(new Sink() {
                        @Override
                        public void json(Kind kind, String id, JsonElement json) {
                            String path = kind.path(id);
                            if (exists(kind, id)) throw new IllegalStateException("Written twice: " + path);
                            write(path, switch (kind) {
                                case LOOT_TABLE, LOOT_MODIFIER -> LootFormat.json(json);
                                case BIOME_MODIFIER -> WorldgenFormat.json(json);
                                default -> json;
                            });
                        }

                        @Override
                        public void converted(String path, JsonElement json) {
                            write(path, json);
                        }

                        @Override
                        public void converted(String path, byte[] bytes) {
                            WRITTEN.add(path);
                            try {
                                cache.writeIfNeeded(output.resolve(path), bytes, Hashing.sha256().hashBytes(bytes));
                            } catch (IOException exception) {
                                throw new UncheckedIOException(exception);
                            }
                        }

                        private void write(String path, JsonElement json) {
                            WRITTEN.add(path);
                            files.add(DataProvider.saveStable(cache, json, output.resolve(path)));
                        }

                        @Override
                        public HolderLookup.Provider registries() {
                            return registries;
                        }

                        @Override
                        public Path output() {
                            return output;
                        }
                    });
                    return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
                });
            }

            @Override
            public String getName() {
                return "AbyssalCraft: " + generator.name();
            }
        };
    }
}
