package com.shinoow.abyssalcraft.core.datagen;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** Writes what blocks drop. Every block with an item that no other method names drops itself. */
public final class BlockLoot {

    /** The chance of a sapling from a leaf, by the level of Fortune. */
    private static final float[] SAPLING_CHANCES = {0.05F, 0.0625F, 0.083333336F, 0.1F};

    private final Datagen.Sink sink;
    private final Set<String> written = new HashSet<>();

    public BlockLoot(Datagen.Sink sink) {
        this.sink = sink;
    }

    /** The block drops another item. */
    public void other(String block, String drop) {
        write(block, whole(Loot.item(drop)));
    }

    public void nothing(String block) {
        write(block);
    }

    /** The block drops another item, or itself to Silk Touch. */
    public void silkTouch(String block, String drop) {
        JsonObject self = Loot.item(block);
        self.add("conditions", Json.array(Datagen.silkTouch()));
        JsonObject other = Loot.item(drop);
        other.add("conditions", Json.array(Loot.survivesExplosion()));
        write(block, Loot.pool(alternatives(self, other)));
    }

    /** The block drops one to {@code max} of any of the items, or itself to Silk Touch. */
    public void oneOf(String block, int max, String... drops) {
        JsonObject self = Loot.item(block);
        self.add("conditions", Json.array(Datagen.silkTouch()));
        List<JsonObject> others = Arrays.stream(drops).map(drop -> Loot.item(drop, Loot.count(1, max))).toList();
        JsonObject other = Json.object("type", "minecraft:group", "children", Json.array(others.toArray(JsonObject[]::new)));
        write(block, Loot.pool(alternatives(self, other)));
    }

    /** An ore drops several of an item and more with Fortune, or itself to Silk Touch. */
    public void ore(String block, String drop, int max) {
        JsonObject self = Loot.item(block);
        self.add("conditions", Json.array(Datagen.silkTouch()));
        JsonObject fortune = Json.object("function", "minecraft:apply_bonus", "enchantment", "minecraft:fortune",
            "formula", "minecraft:ore_drops");
        JsonObject decay = Json.object("function", "minecraft:explosion_decay");
        JsonObject other = max == 1 ? Loot.item(drop, fortune, decay) : Loot.item(drop, Loot.count(1, max), fortune, decay);
        write(block, Loot.pool(alternatives(self, other)));
    }

    /** A slab drops two when it is double. */
    public void slab(String block) {
        JsonObject two = Loot.count(2);
        two.add("conditions", Json.array(state(block, "type", "double")));
        write(block, Loot.pool(Loot.item(block, two, Json.object("function", "minecraft:explosion_decay"))));
    }

    /** A door drops from its lower half. */
    public void door(String block) {
        onlyIn(block, "half", "lower");
    }

    /** A block of several parts drops from one of them. */
    public void onlyIn(String block, String property, String value) {
        write(block, Loot.when(Loot.pool(Loot.item(block)), Loot.survivesExplosion(), state(block, property, value)));
    }

    /** The block drops another item for each value of a property. */
    public void byValue(String block, String property, Map<String, String> drops) {
        JsonObject[] entries = drops.entrySet().stream().map(drop -> {
            JsonObject entry = Loot.item(drop.getValue());
            entry.add("conditions", Json.array(state(block, property, drop.getKey())));
            return entry;
        }).toArray(JsonObject[]::new);
        write(block, whole(alternatives(entries)));
    }

    /** Leaves drop a sapling now and then, or themselves to shears and Silk Touch. */
    public void leaves(String block, String sapling) {
        JsonObject self = Loot.item(block);
        self.add("conditions", Json.array(Json.object("condition", "minecraft:any_of",
            "terms", Json.array(Datagen.shears(), Datagen.silkTouch()))));
        JsonArray chances = new JsonArray();
        for (float chance : SAPLING_CHANCES) chances.add(chance);
        JsonObject other = Loot.item(sapling);
        other.add("conditions", Json.array(Loot.survivesExplosion(), Json.object("condition", "minecraft:table_bonus",
            "enchantment", "minecraft:fortune", "chances", chances)));
        write(block, Loot.pool(alternatives(self, other)));
    }

    /** Every other block of the mod drops itself. */
    public void remaining() {
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(ModInfo.MOD_ID) || block.asItem() == Items.AIR) continue;
            if (!written.contains(id.getPath())) write(id.getPath(), whole(Loot.item(id.getPath())));
        }
    }

    private static JsonObject whole(JsonObject entry) {
        return Loot.when(Loot.pool(entry), Loot.survivesExplosion());
    }

    /** Picks the first entry whose conditions hold. */
    private static JsonObject alternatives(JsonObject... entries) {
        return Json.object("type", "minecraft:alternatives", "children", Json.array(entries));
    }

    private static JsonObject state(String block, String property, String value) {
        return Json.object("condition", "minecraft:block_state_property", "block", Datagen.id(block),
            "properties", Json.object(property, value));
    }

    private void write(String block, JsonObject... pools) {
        if (!written.add(block)) throw new IllegalStateException("The drops of " + block + " are written twice");
        sink.json(Datagen.Kind.LOOT_TABLE, "blocks/" + block, Loot.table("minecraft:block", pools));
    }
}
