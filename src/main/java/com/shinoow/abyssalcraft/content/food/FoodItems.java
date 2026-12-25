package com.shinoow.abyssalcraft.content.food;

import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.item.CraftingToolItem;
import com.shinoow.abyssalcraft.platform.item.FoodCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Food, plates and antidotes. */
public final class FoodItems {

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    /** How long the effects of most food last. */
    private static final int LONG = 600;
    private static final int PLATE_STACK = 4;
    private static final int WASHCLOTH_USES = 20;

    private static final Consumer<LivingEntity> NOTHING = eater -> {};
    private static final Consumer<LivingEntity> HUNGER = effect(MobEffectCompat.vanillaEffect(MobEffects.HUNGER, LONG, 1));
    private static final Consumer<LivingEntity> FOUL =
        HUNGER.andThen(effect(MobEffectCompat.vanillaEffect(MobEffects.CONFUSION, LONG, 0)));
    private static final Consumer<LivingEntity> CORALIUM = plague(ACEffects.CORALIUM_PLAGUE, EffectHooks::isCoraliumImmune);
    private static final Consumer<LivingEntity> DREAD = plague(ACEffects.DREAD_PLAGUE, EffectHooks::isDreadImmune);
    private static final Consumer<LivingEntity> DARKNESS =
        effect(MobEffectCompat.vanillaEffect(MobEffects.BLINDNESS, LONG, 0))
            .andThen(effect(MobEffectCompat.vanillaEffect(MobEffects.NIGHT_VISION, LONG, 0)));
    private static final Consumer<LivingEntity> SATURATION =
        effect(MobEffectCompat.vanillaEffect(MobEffects.SATURATION, LONG, 1));
    private static final Consumer<LivingEntity> WHOLESOME =
        SATURATION.andThen(effect(MobEffectCompat.vanillaEffect(MobEffects.REGENERATION, LONG, 0)));

    public static final Supplier<Item> GENERIC_MEAT = food("generic_meat", 4, 0.4F, NOTHING);
    public static final Supplier<Item> COOKED_GENERIC_MEAT = food("cooked_generic_meat", 9, 0.9F, NOTHING);
    public static final Supplier<Item> CORALIUM_PLAGUED_FLESH =
        food("coralium_plagued_flesh", 2, 0.1F, FOUL.andThen(CORALIUM));
    public static final Supplier<Item> CORALIUM_PLAGUED_FLESH_ON_A_BONE =
        food("coralium_plagued_flesh_on_a_bone", 2, 0.1F, FOUL.andThen(CORALIUM), Items.BONE);
    public static final Supplier<Item> GHOUL_FLESH = food("ghoul_flesh", 2, 0.1F, FOUL);
    public static final Supplier<Item> ABYSSAL_GHOUL_FLESH =
        food("abyssal_ghoul_flesh", 2, 0.1F, FOUL.andThen(CORALIUM));
    public static final Supplier<Item> DREADED_GHOUL_FLESH = food("dreaded_ghoul_flesh", 2, 0.1F, FOUL.andThen(DREAD));
    public static final Supplier<Item> OMOTHOL_GHOUL_FLESH =
        food("omothol_ghoul_flesh", 3, 0.3F, FoodItems::eatOmotholFlesh);
    public static final Supplier<Item> SHADOW_GHOUL_FLESH =
        food("shadow_ghoul_flesh", 2, 0.1F, FOUL.andThen(DARKNESS));

    /** Antimatter food does the opposite of what the real thing does. */
    public static final Supplier<Item> ANTI_BEEF = food("anti_beef", 0, 0.0F, HUNGER);
    public static final Supplier<Item> ANTI_CHICKEN = food("anti_chicken", 0, 0.0F, HUNGER);
    public static final Supplier<Item> ANTI_PORK = food("anti_pork", 0, 0.0F, HUNGER);
    public static final Supplier<Item> ROTTEN_ANTI_FLESH = food("rotten_anti_flesh", 0, 0.0F, SATURATION);
    public static final Supplier<Item> ROTTEN_ANTI_FLESH_ON_A_BONE =
        food("rotten_anti_flesh_on_a_bone", 0, 0.0F, WHOLESOME, () -> MiscItems.ANTI_BONE.get());
    public static final Supplier<Item> ANTI_SPIDER_EYE = food("anti_spider_eye", 0, 0.0F,
        effect(MobEffectCompat.vanillaEffect(MobEffects.REGENERATION, 400, 0)));
    public static final Supplier<Item> ANTI_PLAGUED_FLESH = food("anti_plagued_flesh", 0, 0.0F, WHOLESOME);
    public static final Supplier<Item> ANTI_GHOUL_FLESH = food("anti_ghoul_flesh", 0, 0.0F, WHOLESOME);

    public static final Supplier<Item> IRON_PLATE = ITEMS.register("iron_plate", () -> new Item(ItemCompat.properties()));
    public static final Supplier<Item> DIRTY_PLATE = ITEMS.register("dirty_plate", () -> new Item(ItemCompat.properties()));
    public static final Supplier<Item> WASHCLOTH = ITEMS.register("washcloth",
        () -> new CraftingToolItem(ItemCompat.properties().durability(WASHCLOTH_USES)));
    public static final Supplier<Item> FRIED_EGG = food("fried_egg", 5, 0.6F, NOTHING);
    public static final Supplier<Item> MRE = plate("mre", 20, 1.0F);
    public static final Supplier<Item> PORK_ON_A_PLATE = plate("pork_on_a_plate", 16, 1.6F);
    public static final Supplier<Item> CHICKEN_ON_A_PLATE = plate("chicken_on_a_plate", 12, 1.2F);
    public static final Supplier<Item> FISH_ON_A_PLATE = plate("fish_on_a_plate", 10, 1.2F);
    public static final Supplier<Item> FRIED_EGG_ON_A_PLATE = plate("fried_egg_on_a_plate", 10, 1.2F);
    public static final Supplier<Item> BEEF_ON_A_PLATE = plate("beef_on_a_plate", 6, 0.6F);

    public static final Supplier<Item> CORALIUM_ANTIDOTE = ITEMS.register("coralium_antidote",
        () -> new AntidoteItem(ACEffects.CORALIUM_PLAGUE, ACEffects.CORALIUM_ANTIDOTE));
    public static final Supplier<Item> DREAD_ANTIDOTE = ITEMS.register("dread_antidote",
        () -> new AntidoteItem(ACEffects.DREAD_PLAGUE, ACEffects.DREAD_ANTIDOTE));

    private FoodItems() {}

    private static Supplier<Item> food(String id, int nutrition, float saturation, Consumer<LivingEntity> effect) {
        return food(id, nutrition, saturation, effect, Items.AIR);
    }

    private static Supplier<Item> food(String id, int nutrition, float saturation, Consumer<LivingEntity> effect,
                                       ItemLike leftover) {
        return ITEMS.register(id, () -> new FoodItem(
            ItemCompat.properties().food(FoodCompat.food(nutrition, saturation)), effect, leftover));
    }

    private static Supplier<Item> plate(String id, int nutrition, float saturation) {
        return ITEMS.register(id, () -> new FoodItem(ItemCompat.properties().stacksTo(PLATE_STACK)
            .food(FoodCompat.food(nutrition, saturation)), NOTHING, () -> DIRTY_PLATE.get()));
    }

    private static Consumer<LivingEntity> effect(MobEffectInstance effect) {
        return eater -> eater.addEffect(new MobEffectInstance(effect));
    }

    private static Consumer<LivingEntity> plague(Supplier<MobEffect> plague, Predicate<LivingEntity> immune) {
        return eater -> {
            if (!immune.test(eater)) eater.addEffect(MobEffectCompat.effectInstance(plague, LONG, 0));
        };
    }

    /** Milder for whoever is used to coralium, and at times it takes the light away for a moment. */
    private static void eatOmotholFlesh(LivingEntity eater) {
        int relief = EffectHooks.isCoraliumImmune(eater) ? 100 : 0;
        eater.addEffect(MobEffectCompat.vanillaEffect(MobEffects.WEAKNESS, 100, 0));
        eater.addEffect(MobEffectCompat.vanillaEffect(MobEffects.HUNGER, 400 - relief, 1));
        eater.addEffect(MobEffectCompat.vanillaEffect(MobEffects.CONFUSION, 300 - relief, 0));
        if (eater.getRandom().nextBoolean()) {
            eater.addEffect(MobEffectCompat.vanillaEffect(MobEffects.BLINDNESS, 40, 0));
            eater.addEffect(MobEffectCompat.vanillaEffect(MobEffects.NIGHT_VISION, 40, 0));
        }
    }
}
