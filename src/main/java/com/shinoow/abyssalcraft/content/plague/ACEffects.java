package com.shinoow.abyssalcraft.content.plague;

import java.util.List;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat.ACMobEffect;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.plague.PotionBrewingCompat;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.alchemy.Potion;

/** The plagues, their antidotes and the potions brewed from them. */
public final class ACEffects {

    private ACEffects() {}

    public static final ModRegistrar<MobEffect> EFFECTS = ModRegistrar.of(Registries.MOB_EFFECT, ModInfo.MOD_ID);
    public static final ModRegistrar<Potion> POTIONS = ModRegistrar.of(Registries.POTION, ModInfo.MOD_ID);

    // mob effects
    public static final Supplier<MobEffect> CORALIUM_PLAGUE = EFFECTS.register("coralium_plague",
            () -> new ACMobEffect(MobEffectCategory.HARMFUL, 0x00FFFF,
                    EffectHooks::coraliumTick));

    public static final Supplier<MobEffect> DREAD_PLAGUE = EFFECTS.register("dread_plague",
            () -> new ACMobEffect(MobEffectCategory.HARMFUL, 0xAD1313,
                    EffectHooks::dreadTick));

    public static final Supplier<MobEffect> ANTIMATTER = EFFECTS.register("antimatter",
            () -> new ACMobEffect(MobEffectCategory.HARMFUL, 0xFFFFFF,
                    EffectHooks::antimatterTick));

    // Antidotes: beneficial markers here; the plague-cure behaviour lands with the event handlers.
    public static final Supplier<MobEffect> CORALIUM_ANTIDOTE = EFFECTS.register("coralium_antidote",
            () -> new ACMobEffect(MobEffectCategory.BENEFICIAL, 0x00FF06, EffectHooks::coraliumAntidoteTick));

    public static final Supplier<MobEffect> DREAD_ANTIDOTE = EFFECTS.register("dread_antidote",
            () -> new ACMobEffect(MobEffectCategory.BENEFICIAL, 0x00FF06, EffectHooks::dreadAntidoteTick));

    // brewable potions
    public static final Supplier<Potion> CPLAGUE = POTIONS.register("cplague",
            () -> new Potion("cplague", MobEffectCompat.effectInstance(CORALIUM_PLAGUE, 3600, 0)));
    public static final Supplier<Potion> CPLAGUE_LONG = POTIONS.register("cplague_long",
            () -> new Potion("cplague", MobEffectCompat.effectInstance(CORALIUM_PLAGUE, 9600, 0)));
    public static final Supplier<Potion> DPLAGUE = POTIONS.register("dplague",
            () -> new Potion("dplague", MobEffectCompat.effectInstance(DREAD_PLAGUE, 3600, 0)));
    public static final Supplier<Potion> DPLAGUE_LONG = POTIONS.register("dplague_long",
            () -> new Potion("dplague", MobEffectCompat.effectInstance(DREAD_PLAGUE, 9600, 0)));
    public static final Supplier<Potion> DPLAGUE_STRONG = POTIONS.register("dplague_strong",
            () -> new Potion("dplague", MobEffectCompat.effectInstance(DREAD_PLAGUE, 432, 1)));
    public static final Supplier<Potion> ANTIMATTER_POTION = POTIONS.register("antimatter",
            () -> new Potion("antimatter", MobEffectCompat.effectInstance(ANTIMATTER, 3600, 0)));
    public static final Supplier<Potion> ANTIMATTER_LONG = POTIONS.register("antimatter_long",
            () -> new Potion("antimatter", MobEffectCompat.effectInstance(ANTIMATTER, 9600, 0)));

    public static final List<PotionBrewingCompat.Mix> BREWING = List.of(
        new PotionBrewingCompat.Mix("minecraft:awkward", "abyssalcraft:coralium_plagued_flesh", "abyssalcraft:cplague"),
        new PotionBrewingCompat.Mix("minecraft:awkward", "abyssalcraft:abyssal_ghoul_flesh", "abyssalcraft:cplague"),
        new PotionBrewingCompat.Mix("abyssalcraft:cplague", "minecraft:redstone", "abyssalcraft:cplague_long"),
        new PotionBrewingCompat.Mix("minecraft:awkward", "abyssalcraft:dread_fragment", "abyssalcraft:dplague"),
        new PotionBrewingCompat.Mix("abyssalcraft:dplague", "minecraft:redstone", "abyssalcraft:dplague_long"),
        new PotionBrewingCompat.Mix("abyssalcraft:dplague", "minecraft:glowstone_dust", "abyssalcraft:dplague_strong"));
}
