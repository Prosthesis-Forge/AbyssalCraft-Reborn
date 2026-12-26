package com.shinoow.abyssalcraft.dev.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Checks that recipes, loot tables, advancements, tags and book pages only name things that exist. */
final class DataCheck {

    /** Where a recipe holds its ingredients. */
    private static final List<String> INPUTS = List.of("ingredient", "ingredients", "key", "input", "input1", "input2", "inputs");

    private final ResourceFiles files;
    private final Problems problems = new Problems();

    private DataCheck(ResourceFiles files) {
        this.files = files;
    }

    static void run(ResourceFiles files) {
        DataCheck check = new DataCheck(files);
        files.all(Datagen.Kind.RECIPE).forEach(check::recipe);
        files.all(Datagen.Kind.LOOT_TABLE).forEach(check::loot);
        files.all(Datagen.Kind.ADVANCEMENT).forEach(check::advancement);
        files.all(Datagen.Kind.BLOCK_TAG).forEach((name, tag) ->
            check.tag("the block tag " + name, tag, Datagen.Kind.BLOCK_TAG, BuiltInRegistries.BLOCK));
        files.all(Datagen.Kind.ITEM_TAG).forEach((name, tag) ->
            check.tag("the item tag " + name, tag, Datagen.Kind.ITEM_TAG, BuiltInRegistries.ITEM));
        files.all(Datagen.Kind.BIOME_MODIFIER).forEach(check::biomeModifier);
        check.blockDrops();
        check.tools();
        NecronomiconPages.all().forEach(check::page);
        check.problems.finish("The data check");
    }

    private void recipe(String name, JsonObject recipe) {
        String owner = "the recipe " + name;
        registered(BuiltInRegistries.RECIPE_SERIALIZER, recipe.get("type").getAsString(), owner);
        boolean conditional = recipe.has("conditions") || recipe.has("neoforge:conditions");
        for (String input : INPUTS) {
            if (recipe.has(input)) ingredients(recipe.get(input), owner, conditional);
        }
        for (String result : new String[] {"result", "secondary_result"}) {
            if (recipe.has(result)) registered(BuiltInRegistries.ITEM, itemOf(recipe.get(result)), owner);
        }
    }

    private void ingredients(JsonElement input, String owner, boolean conditional) {
        visit(input, (key, value) -> {
            if (key.equals("item")) registered(BuiltInRegistries.ITEM, value.getAsString(), owner);
            if (key.equals("tag") && !conditional) {
                problems.require(files.exists(Datagen.Kind.ITEM_TAG, value.getAsString()),
                    "No item tag " + value.getAsString() + " for " + owner);
            }
        });
    }

    private static String itemOf(JsonElement result) {
        if (result.isJsonPrimitive()) return result.getAsString();
        JsonObject item = result.getAsJsonObject();
        return item.get(item.has("id") ? "id" : "item").getAsString();
    }

    private void loot(String name, JsonObject table) {
        String owner = "the loot table " + name;
        visitObjects(table, entry -> {
            if (!entry.has("type")) return;
            String type = entry.get("type").getAsString();
            if (type.equals("minecraft:item")) registered(BuiltInRegistries.ITEM, entry.get("name").getAsString(), owner);
            if (type.equals("minecraft:loot_table")) {
                String nested = entry.get(entry.has("value") ? "value" : "name").getAsString();
                problems.require(files.exists(Datagen.Kind.LOOT_TABLE, nested), "No loot table " + nested + " for " + owner);
            }
        });
    }

    private void blockDrops() {
        BuiltInRegistries.BLOCK.entrySet().forEach(entry -> {
            ResourceLocation id = ACRef.of(entry.getKey());
            if (!id.getNamespace().equals(ModInfo.MOD_ID) || entry.getValue().asItem() == Items.AIR) return;
            problems.require(files.exists(Datagen.Kind.LOOT_TABLE, "blocks/" + id.getPath()), "No drops for the block " + id);
        });
    }

    /** The level of a tool only matters for blocks that drop nothing without the right tool. */
    private void tools() {
        for (JsonElement entry : files.json(Datagen.Kind.BLOCK_TAG, "minecraft:mineable/pickaxe").getAsJsonArray("values")) {
            Block block = BuiltInRegistries.BLOCK.get(ACRef.parse(entry.getAsString()));
            problems.require(block.defaultBlockState().requiresCorrectToolForDrops(), entry.getAsString() + " drops without a pickaxe");
        }
    }

    private void advancement(String name, JsonObject advancement) {
        String owner = "the advancement " + name;
        if (advancement.has("parent")) {
            String parent = advancement.get("parent").getAsString();
            problems.require(files.exists(Datagen.Kind.ADVANCEMENT, parent), "No advancement " + parent + " above " + owner);
        }
        registered(BuiltInRegistries.ITEM, itemOf(advancement.getAsJsonObject("display").get("icon")), owner);
        visit(advancement.get("criteria"), (key, value) -> {
            if (!key.equals("items")) return;
            for (JsonElement item : value.getAsJsonArray()) {
                if (item.isJsonPrimitive()) registered(BuiltInRegistries.ITEM, item.getAsString(), owner);
            }
        });
    }

    private void tag(String owner, JsonObject tag, Datagen.Kind kind, Registry<?> registry) {
        for (JsonElement value : tag.getAsJsonArray("values")) {
            String entry = value.getAsString();
            if (entry.startsWith("#")) problems.require(files.exists(kind, entry.substring(1)), "No tag " + entry + " for " + owner);
            else registered(registry, entry, owner);
        }
    }

    private void biomeModifier(String name, JsonObject modifier) {
        String owner = "the biome modifier " + name;
        JsonElement biomes = modifier.get("biomes");
        if (biomes.isJsonArray()) {
            biomes.getAsJsonArray().forEach(biome -> worldgen("worldgen/biome", biome.getAsString(), owner));
        } else {
            worldgen("tags/worldgen/biome", biomes.getAsString().substring(1), owner);
        }
        if (modifier.has("features")) {
            modifier.getAsJsonArray("features").forEach(feature ->
                worldgen("worldgen/placed_feature", feature.getAsString(), owner));
        }
        if (modifier.has("spawners")) {
            modifier.getAsJsonArray("spawners").forEach(spawner -> registered(BuiltInRegistries.ENTITY_TYPE,
                spawner.getAsJsonObject().get("type").getAsString(), owner));
        }
    }

    private void worldgen(String folder, String id, String owner) {
        ResourceLocation location = ACRef.parse(id);
        problems.require(files.exists(Datagen.Kind.DATA, location.getNamespace() + ":" + folder + "/" + location.getPath()),
            "No " + folder + " " + id + " for " + owner);
    }

    private void page(NecronomiconPage page) {
        String owner = "the page " + page.id();
        ResourceLocation research = page.research();
        problems.require(research == null || research.getPath().equals("always_locked")
            || Researches.get(research) != null,
            "No research " + research + " for " + owner);
        problems.require(page.notes().isEmpty() || page.kind() == NecronomiconPage.Kind.TEXT,
            "The notes in the margin would cover the picture of " + owner);
        switch (page.kind()) {
            case IMAGE -> problems.require(Datagen.isHandWritten("assets/" + page.subject().replace(':', '/')),
                "No image " + page.subject() + " for " + owner);
            case ITEM -> registered(BuiltInRegistries.ITEM, page.subject(), owner);
            case RECIPE -> {
                boolean exists = files.exists(Datagen.Kind.RECIPE, page.subject());
                problems.require(exists, "No recipe " + page.subject() + " for " + owner);
                if (exists) {
                    problems.require(itemOf(files.json(Datagen.Kind.RECIPE, page.subject()).get("result")).equals(page.subject()),
                        "The recipe of " + owner + " makes something else");
                }
            }
            default -> { }
        }
    }

    private void registered(Registry<?> registry, String id, String owner) {
        problems.require(registry.containsKey(ACRef.parse(id)), id + " of " + owner + " does not exist");
    }

    /** Runs {@code action} on every key and value, at any depth. */
    private static void visit(JsonElement json, BiConsumer<String, JsonElement> action) {
        visitObjects(json, object -> {
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) action.accept(entry.getKey(), entry.getValue());
        });
    }

    private static void visitObjects(JsonElement json, Consumer<JsonObject> action) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(value -> visitObjects(value, action));
        } else if (json.isJsonObject()) {
            action.accept(json.getAsJsonObject());
            json.getAsJsonObject().entrySet().forEach(entry -> visitObjects(entry.getValue(), action));
        }
    }
}
