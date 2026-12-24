package com.shinoow.abyssalcraft.core.recipe;

import java.util.Arrays;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.platform.ACRef;

/** What a ritual or a spell asks for in one place: one of some items, or an item of a tag. The ids are looked up late. */
public final class Requirement {

    public static final Requirement NOTHING = new Requirement(List.of(), null, 0);
    /** Any item at all. */
    public static final Requirement ANYTHING = new Requirement(List.of(), null, 1);

    private final List<ResourceLocation> items;
    private final TagKey<Item> tag;
    private final int count;

    private Requirement(List<ResourceLocation> items, TagKey<Item> tag, int count) {
        this.items = items;
        this.tag = tag;
        this.count = count;
    }

    public static Requirement item(String id) {
        return anyOf(id);
    }

    public static Requirement anyOf(String... ids) {
        return new Requirement(Arrays.stream(ids).map(ACRef::parse).toList(), null, 1);
    }

    public static Requirement tag(String id) {
        return new Requirement(List.of(), TagKey.create(Registries.ITEM, ACRef.parse(id)), 1);
    }

    public static Requirement of(ItemStack stack) {
        return new Requirement(List.of(BuiltInRegistries.ITEM.getKey(stack.getItem())), null, stack.getCount());
    }

    public boolean isEmpty() {
        return this == NOTHING;
    }

    public int count() {
        return count;
    }

    /** The items that are named one by one. */
    public List<ResourceLocation> items() {
        return items;
    }

    public boolean matches(ItemStack stack) {
        if (isEmpty() || stack.isEmpty()) return isEmpty() && stack.isEmpty();
        if (stack.getCount() < count) return false;
        if (this == ANYTHING) return true;
        return tag != null ? stack.is(tag) : items.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /** Everything that fits, except for {@link #ANYTHING}. */
    public List<ItemStack> examples() {
        if (tag != null) {
            return BuiltInRegistries.ITEM.getTag(tag).stream()
                .flatMap(entries -> entries.stream()).map(entry -> new ItemStack(entry.value(), count)).toList();
        }
        return items.stream().map(id -> new ItemStack(BuiltInRegistries.ITEM.get(id), count)).toList();
    }

    public ItemStack example() {
        return examples().stream().findFirst().orElse(ItemStack.EMPTY);
    }
}
