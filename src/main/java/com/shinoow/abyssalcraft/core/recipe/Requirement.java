package com.shinoow.abyssalcraft.core.recipe;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

    /**
     * Says which of the stacks meets each of the requirements, or null unless together they are exactly what is asked for.
     * Empty stacks do not count.
     */
    public static List<Integer> assign(List<Requirement> wanted, List<ItemStack> stacks) {
        if (stacks.stream().filter(stack -> !stack.isEmpty()).count() != wanted.size()) return null;
        List<Integer> used = new ArrayList<>();
        for (Requirement requirement : wanted) {
            int slot = 0;
            while (slot < stacks.size() && (used.contains(slot) || !requirement.matches(stacks.get(slot)))) slot++;
            if (slot == stacks.size()) return null;
            used.add(slot);
        }
        return used;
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
            return RegistryCompat.members(BuiltInRegistries.ITEM, tag).stream().map(item -> new ItemStack(item, count)).toList();
        }
        return items.stream().map(id -> new ItemStack(BuiltInRegistries.ITEM.get(id), count)).toList();
    }

    public ItemStack example() {
        return examples().stream().findFirst().orElse(ItemStack.EMPTY);
    }
}
