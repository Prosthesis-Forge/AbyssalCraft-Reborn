package com.shinoow.abyssalcraft.content.equipment.enchant;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import com.shinoow.abyssalcraft.platform.ACRef;

/** The enchantments of the mod. Their effects are in {@link EnchantmentEffects}. */
public final class ACEnchantments {

    private static final Definition BLINDING_LIGHT_VALUES =
        new Definition("blinding_light", Target.SHIELD, Rarity.COMMON, 1, 14, 0, 30, Group.NONE);
    private static final Definition CORALIUM_INFUSION_VALUES =
        new Definition("coralium_infusion", Target.WEAPON, Rarity.RARE, 1, 14, 0, 27, Group.INFUSION);
    private static final Definition DREAD_INFUSION_VALUES =
        new Definition("dread_infusion", Target.WEAPON, Rarity.RARE, 1, 14, 0, 27, Group.INFUSION);
    private static final Definition IRON_WALL_VALUES =
        new Definition("iron_wall", Target.CHEST_ARMOR, Rarity.UNCOMMON, 1, 14, 0, 30, Group.NONE);
    private static final Definition LIGHT_PIERCE_VALUES =
        new Definition("light_pierce", Target.WEAPON, Rarity.COMMON, 5, 5, 8, 20, Group.DAMAGE);
    private static final Definition MULTI_REND_VALUES =
        new Definition("multi_rend", Target.STAFF_OF_RENDING, Rarity.RARE, 1, 20, 0, 20, Group.NONE);
    private static final Definition SAPPING_VALUES =
        new Definition("sapping", Target.STAFF_OF_RENDING, Rarity.UNCOMMON, 3, 12, 8, 20, Group.NONE);

    public static final List<Definition> ALL = List.of(
        BLINDING_LIGHT_VALUES, CORALIUM_INFUSION_VALUES, DREAD_INFUSION_VALUES, IRON_WALL_VALUES, LIGHT_PIERCE_VALUES,
        MULTI_REND_VALUES, SAPPING_VALUES);

    public static final ResourceKey<Enchantment> BLINDING_LIGHT = BLINDING_LIGHT_VALUES.key();
    public static final ResourceKey<Enchantment> CORALIUM_INFUSION = CORALIUM_INFUSION_VALUES.key();
    public static final ResourceKey<Enchantment> DREAD_INFUSION = DREAD_INFUSION_VALUES.key();
    public static final ResourceKey<Enchantment> IRON_WALL = IRON_WALL_VALUES.key();
    public static final ResourceKey<Enchantment> LIGHT_PIERCE = LIGHT_PIERCE_VALUES.key();
    public static final ResourceKey<Enchantment> MULTI_REND = MULTI_REND_VALUES.key();
    public static final ResourceKey<Enchantment> SAPPING = SAPPING_VALUES.key();

    private ACEnchantments() {}

    /** The items that take an enchantment, and where they must be worn or held for it to work. */
    public enum Target { SHIELD, CHEST_ARMOR, WEAPON, STAFF_OF_RENDING }

    /** An item has only one enchantment of a group. {@code DAMAGE} is the group of sharpness, smite and the like. */
    public enum Group { NONE, DAMAGE, INFUSION }

    /** How often an enchantment is offered. The game makes the rarer ones dearer in the anvil. */
    public enum Rarity {
        COMMON(10, 1),
        UNCOMMON(5, 2),
        RARE(2, 4);

        private final int weight;
        private final int anvilCost;

        Rarity(int weight, int anvilCost) {
            this.weight = weight;
            this.anvilCost = anvilCost;
        }

        public int weight() {
            return weight;
        }

        public int anvilCost() {
            return anvilCost;
        }
    }

    /**
     * The values of an enchantment.
     *
     * @param cost the enchanting power that the first level needs
     * @param costPerLevel the power that each further level adds
     * @param costRange how far above its lowest power a level is still offered
     */
    public record Definition(String id, Target target, Rarity rarity, int levels, int cost, int costPerLevel, int costRange,
                             Group group) {

        public ResourceKey<Enchantment> key() {
            return ResourceKey.create(Registries.ENCHANTMENT, ACRef.id(id));
        }
    }
}
