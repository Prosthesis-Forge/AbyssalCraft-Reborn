package com.shinoow.abyssalcraft.content.ritual.behavior;

import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.ritual.Ceremony;
import com.shinoow.abyssalcraft.content.ritual.Ritual;
import com.shinoow.abyssalcraft.content.ritual.Ritual.Kind;
import com.shinoow.abyssalcraft.content.ritual.Rituals;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** What rituals do to items, creatures and the weather. Those that build or open something are in the world module. */
public final class RitualActions {

    private static final int PLAGUE_TICKS = 400;
    private static final int WEATHER_TICKS = 6000;
    /** One in this many newborn animals has a young shoggoth for company. */
    private static final int SHOGGOTH_CHANCE = 4;

    private static final Map<ResourceLocation, Predicate<LivingEntity>> IMMUNITIES = Map.of(
        ACRef.id("coralium_plague"), EffectHooks::isCoraliumImmune,
        ACRef.id("dread_plague"), EffectHooks::isDreadImmune,
        ACRef.id("antimatter"), EffectHooks::isAntimatterImmune);

    private RitualActions() {}

    public static void register() {
        Rituals.register(Kind.INFUSION, RitualActions::always, ceremony -> ceremony.altar().setCenterItem(result(ceremony)));
        Rituals.register(Kind.CREATION, RitualActions::always, ceremony -> ceremony.altar().setCenterItem(result(ceremony)));
        Rituals.register(Kind.TRANSFORMATION, RitualActions::always, ceremony -> ceremony.altar().fillPedestals(result(ceremony)));
        Rituals.register(Kind.SUMMON, RitualActions::always, RitualActions::summon);
        Rituals.register(Kind.BREEDING, ceremony -> !animals(ceremony).isEmpty(), RitualActions::breed);
        Rituals.register(Kind.DREAD_SPAWN, ceremony -> !spawn(ceremony).isEmpty(), RitualActions::doubleSpawn);
        Rituals.register(Kind.POTION_AOE, RitualActions::always, RitualActions::infect);
        Rituals.register(Kind.WEATHER, ceremony -> ceremony.level().getBiome(ceremony.pos()).value().hasPrecipitation(),
            RitualActions::changeWeather);
        Rituals.register(Kind.MASS_ENCHANTING, RitualActions::canEnchant, RitualActions::enchant);
        Rituals.register(Kind.RESURRECTION, Resurrection::isPossible, Resurrection::perform);
        changeBiome(Kind.CLEANSING, ACConfig.cleansingRitualRange);
        changeBiome(Kind.CORRUPTION, ACConfig.corruptionRitualRange);
        changeBiome(Kind.INFESTING, ACConfig.infestingRitualRange);
        changeBiome(Kind.CURING, ACConfig.curingRitualRange);
        changeBiome(Kind.PURGING, ACConfig.purgingRitualRange);
    }

    private static void changeBiome(Kind kind, Supplier<Integer> range) {
        Rituals.register(kind, ceremony -> BiomeRitualTasks.canStart(kind, ceremony.level(), ceremony.pos()),
            ceremony -> BiomeRitualTasks.get(ceremony.level()).add(kind, ceremony.level(), ceremony.pos(), range.get()));
    }

    private static boolean always(Ceremony ceremony) {
        return true;
    }

    private static ItemStack result(Ceremony ceremony) {
        Ritual ritual = ceremony.ritual();
        ItemStack result = new ItemStack(BuiltInRegistries.ITEM.get(ritual.result()));
        if (ritual.keepsData()) ItemDataCompat.upgrade(ceremony.altar().getCenterItem(), result);
        return result;
    }

    private static void summon(Ceremony ceremony) {
        ServerLevel level = ceremony.level();
        if (!(MobSpawnCompat.create(BuiltInRegistries.ENTITY_TYPE.get(ceremony.ritual().targets().get(0)), level) instanceof Mob mob)) {
            throw new IllegalStateException("Nothing answers " + ceremony.ritual().id());
        }
        ceremony.putOnAltar(mob, level.getRandom().nextFloat() * 360.0F);
        MobSpawnCompat.finalizeSpawn(level, mob, MobSpawnType.TRIGGERED);
        if (!level.addFreshEntity(mob)) throw new IllegalStateException("Nothing comes to " + ceremony.ritual().id());
        mob.setPortalCooldown();
        summoned(ceremony.player(), mob);
    }

    private static void summoned(Player player, Mob mob) {
        if (player instanceof ServerPlayer server) CriteriaTriggers.SUMMONED_ENTITY.trigger(server, mob);
    }

    private static List<Animal> animals(Ceremony ceremony) {
        return ceremony.level().getEntitiesOfClass(Animal.class, ceremony.surroundings(), LivingEntity::isAlive);
    }

    private static void breed(Ceremony ceremony) {
        ServerLevel level = ceremony.level();
        Map<EntityType<?>, List<Animal>> herds = new LinkedHashMap<>();
        for (Animal animal : animals(ceremony)) herds.computeIfAbsent(animal.getType(), type -> new ArrayList<>()).add(animal);
        for (List<Animal> herd : herds.values()) {
            for (int index = 0; index + 1 < herd.size(); index += 2) {
                Animal parent = herd.get(index);
                AgeableMob child = parent.getBreedOffspring(level, herd.get(index + 1));
                if (child == null) continue;
                child.setBaby(true);
                child.absMoveTo(parent.getX(), parent.getY(), parent.getZ(), parent.getYRot(), parent.getXRot());
                level.addFreshEntity(child);
                if (level.getRandom().nextInt(SHOGGOTH_CHANCE) == 0) summoned(ceremony.player(), join(ShoggothEntities.LESSER_SHOGGOTH.get(), parent, true));
            }
            // The bigger the herd, the more likely one of it is lost.
            if (herd.size() > 2 && level.getRandom().nextInt(Math.max(1, 10 - herd.size() / 5)) == 0) {
                corrupt(herd.get(level.getRandom().nextInt(herd.size())));
            }
        }
    }

    private static void corrupt(Animal victim) {
        EntityType<? extends Mob> evil = victim instanceof Cow ? DemonEntities.EVIL_COW.get()
            : victim instanceof Chicken ? DemonEntities.EVIL_CHICKEN.get()
            : victim instanceof Pig ? DemonEntities.EVIL_PIG.get()
            : victim instanceof Sheep ? DemonEntities.EVIL_SHEEP.get() : null;
        if (evil != null) {
            join(evil, victim, false);
            victim.discard();
        } else if (victim instanceof Horse || victim instanceof Ocelot || victim instanceof Wolf || victim instanceof Rabbit) {
            DamageCompat.kill(victim);
        }
    }

    /** Puts a new creature where another one is. */
    private static <T extends Mob> T join(EntityType<T> type, Mob other, boolean baby) {
        ServerLevel level = (ServerLevel) other.level();
        T mob = MobSpawnCompat.create(type, level);
        mob.absMoveTo(other.getX(), other.getY(), other.getZ(), other.getYRot(), other.getXRot());
        MobSpawnCompat.finalizeSpawn(level, mob, MobSpawnType.TRIGGERED);
        if (baby) mob.setBaby(true);
        level.addFreshEntity(mob);
        return mob;
    }

    private static List<Mob> spawn(Ceremony ceremony) {
        return ceremony.level().getEntitiesOfClass(Mob.class, ceremony.surroundings(), mob -> mob.isAlive()
            && ceremony.ritual().targets().contains(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType())));
    }

    private static void doubleSpawn(Ceremony ceremony) {
        for (Mob original : spawn(ceremony)) {
            if (!(MobSpawnCompat.create(original.getType(), ceremony.level()) instanceof Mob copy)) continue;
            copy.absMoveTo(original.getX(), original.getY(), original.getZ(), original.getYRot(), original.getXRot());
            ceremony.level().addFreshEntity(copy);
        }
    }

    private static void infect(Ceremony ceremony) {
        ResourceLocation id = ceremony.ritual().targets().get(0);
        MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(id);
        for (LivingEntity victim : ceremony.level().getEntitiesOfClass(LivingEntity.class, ceremony.surroundings(),
                entity -> entity != ceremony.player() && entity.isAlive() && !IMMUNITIES.get(id).test(entity))) {
            victim.addEffect(MobEffectCompat.effectInstance(() -> effect, PLAGUE_TICKS, 0));
        }
    }

    /** From clear sky to rain, to a thunderstorm and back. */
    private static void changeWeather(Ceremony ceremony) {
        ServerLevel level = ceremony.level();
        LevelCompat.setWeather(level, WEATHER_TICKS, !level.isThundering(), level.isRaining() && !level.isThundering());
    }

    private static boolean canEnchant(Ceremony ceremony) {
        ItemStack item = ceremony.altar().getCenterItem();
        return EnchantmentDataCompat.canStore(item) && (ACConfig.enchantBooks.get() || !item.is(Items.BOOK))
            && ceremony.offerings().stream().allMatch(book -> !EnchantmentDataCompat.read(book).isEmpty()
                && (ACConfig.enchantMergedBooks.get() || !EnchantmentDataCompat.hasRepairCost(book)));
    }

    /** Adds up the levels of the eight books on the item. */
    private static void enchant(Ceremony ceremony) {
        int highest = ACConfig.enchantmentMaxLevel.get();
        Map<ResourceLocation, Integer> levels = new LinkedHashMap<>();
        for (ItemStack book : ceremony.offerings()) {
            EnchantmentDataCompat.read(book).forEach((id, level) ->
                levels.merge(id, Math.min(level, highest), (first, second) -> Math.min(first + second, highest)));
        }
        ceremony.altar().setCenterItem(EnchantmentDataCompat.apply(ceremony.altar().getCenterItem(), levels,
            ceremony.level().registryAccess()));
    }
}
