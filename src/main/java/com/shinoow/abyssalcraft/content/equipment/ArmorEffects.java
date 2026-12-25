package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** What the armor of the mod does for its wearer. */
public final class ArmorEffects {

    /** The ticks from one refresh of the effects to the next. */
    private static final int REFRESH = 20;
    /** Longer than a refresh, so that no effect runs out before it is given again. */
    private static final int DURATION = REFRESH + 10;
    /** The view flickers during the last ten seconds of night vision. */
    private static final int NIGHT_VISION_DURATION = 260;
    private static final int BLESSING_DURATION = 60;
    /** One refresh in this many gives a blessing, which is as often as one tick in two hundred. */
    private static final int BLESSING_RARITY = 200 / REFRESH;

    private static final Map<EquipmentSlot, String> PIECES = Map.of(EquipmentSlot.HEAD, "_helmet",
        EquipmentSlot.CHEST, "_chestplate", EquipmentSlot.LEGS, "_leggings", EquipmentSlot.FEET, "_boots");

    private static final Map<String, List<Consumer<ServerPlayer>>> BY_ID = new HashMap<>();
    /** The same by item. It is filled at first use, when the items exist. */
    private static final Map<Item, List<Consumer<ServerPlayer>>> BY_ITEM = new IdentityHashMap<>();

    static {
        Consumer<ServerPlayer> waterBreathing = give(MobEffectCompat.quiet(MobEffects.WATER_BREATHING, DURATION, 0));
        Consumer<ServerPlayer> resistance = give(MobEffectCompat.quiet(MobEffects.DAMAGE_RESISTANCE, DURATION, 0));
        Consumer<ServerPlayer> fireResistance = give(MobEffectCompat.quiet(MobEffects.FIRE_RESISTANCE, DURATION, 0));
        Consumer<ServerPlayer> speed = give(MobEffectCompat.quiet(MobEffects.MOVEMENT_SPEED, DURATION, 0));
        Consumer<ServerPlayer> greatSpeed = give(MobEffectCompat.quiet(MobEffects.MOVEMENT_SPEED, DURATION, 1));
        Consumer<ServerPlayer> nightVision = give(MobEffectCompat.quiet(MobEffects.NIGHT_VISION, NIGHT_VISION_DURATION, 0));
        Consumer<ServerPlayer> surfaceVision = player -> {
            if (ACConfig.nightVisionEverywhere.get() || isOnSurface(player)) nightVision.accept(player);
        };
        Consumer<ServerPlayer> purgeCoralium = player -> MobEffectCompat.removeEffect(player, ACEffects.CORALIUM_PLAGUE);
        Consumer<ServerPlayer> purgeDread = player -> MobEffectCompat.removeEffect(player, ACEffects.DREAD_PLAGUE);
        Consumer<ServerPlayer> swimmingSpeed = give(MobEffectCompat.quiet(MobEffects.MOVEMENT_SPEED, DURATION, 2));
        Consumer<ServerPlayer> amphibiousSpeed = player -> {
            if (player.isInWater()) {
                swimmingSpeed.accept(player);
                waterBreathing.accept(player);
            } else {
                greatSpeed.accept(player);
            }
        };

        worn("abyssalnite_helmet", waterBreathing);
        worn("abyssalnite_boots", speed);

        worn("dreaded_abyssalnite_helmet", nightVision);
        worn("dreaded_abyssalnite_chestplate", fireResistance);
        worn("dreaded_abyssalnite_leggings", fireResistance);
        worn("dreaded_abyssalnite_boots", fireResistance);

        worn("refined_coralium_helmet", waterBreathing);
        worn("refined_coralium_chestplate", resistance);
        worn("refined_coralium_boots", speed);

        worn("plated_coralium_helmet", surfaceVision, purgeCoralium);
        worn("plated_coralium_boots", amphibiousSpeed);

        worn("depths_helmet", waterBreathing, surfaceVision, purgeCoralium);
        worn("depths_chestplate", resistance);
        worn("depths_leggings", give(MobEffectCompat.quiet(MobEffects.JUMP, DURATION, 1)));
        worn("depths_boots", greatSpeed);

        worn("dreadium_chestplate", resistance);
        worn("dreadium_boots", speed);

        worn("dreadium_samurai_helmet", surfaceVision, purgeDread);
        worn("dreadium_samurai_chestplate", resistance,
            give(MobEffectCompat.quiet(MobEffects.DAMAGE_BOOST, DURATION, 0)));
        worn("dreadium_samurai_leggings", give(MobEffectCompat.quiet(MobEffects.FIRE_RESISTANCE, DURATION, 1)));
        worn("dreadium_samurai_boots", greatSpeed);

        Consumer<ServerPlayer> greatFireResistance = give(MobEffectCompat.quiet(MobEffects.FIRE_RESISTANCE, DURATION, 2));
        worn("ethaxium_helmet",
            player -> {
                if (ACConfig.nightVisionEverywhere.get() || isOnSurface(player) && LevelCompat.isNight(player.level())) {
                    nightVision.accept(player);
                }
            },
            player -> player.removeEffect(MobEffects.HUNGER), player -> player.removeEffect(MobEffects.POISON),
            purgeCoralium, purgeDread);
        worn("ethaxium_chestplate",
            player -> {
                if (player.isOnFire() || LevelCompat.isUltraWarm(player.level(), player.blockPosition())) greatFireResistance.accept(player);
            },
            player -> MobEffectCompat.removeEffect(player, ACEffects.ANTIMATTER),
            blessing(MobEffectCompat.quiet(MobEffects.DAMAGE_BOOST, BLESSING_DURATION, 0)));
        worn("ethaxium_leggings", blessing(MobEffectCompat.quiet(MobEffects.REGENERATION, BLESSING_DURATION, 0)));
        worn("ethaxium_boots", amphibiousSpeed);
    }

    private ArmorEffects() {}

    @SafeVarargs
    private static void worn(String item, Consumer<ServerPlayer>... effects) {
        BY_ID.put(item, List.of(effects));
    }

    private static Consumer<ServerPlayer> give(MobEffectInstance effect) {
        return player -> player.addEffect(new MobEffectInstance(effect));
    }

    private static Consumer<ServerPlayer> blessing(MobEffectInstance effect) {
        return player -> {
            if (player.getRandom().nextInt(BLESSING_RARITY) == 0) player.addEffect(new MobEffectInstance(effect));
        };
    }

    private static boolean isOnSurface(ServerPlayer player) {
        return player.level().dimension().equals(Level.OVERWORLD);
    }

    public static void tick(ServerPlayer player) {
        if (player.tickCount % REFRESH == 0) refresh(player);
    }

    public static void refresh(ServerPlayer player) {
        if (!ACConfig.armorPotionEffects.get()) return;
        if (BY_ITEM.isEmpty()) BY_ID.forEach((id, effects) -> BY_ITEM.put(BuiltInRegistries.ITEM.get(ACRef.id(id)), effects));
        for (EquipmentSlot slot : PIECES.keySet()) {
            for (Consumer<ServerPlayer> effect : BY_ITEM.getOrDefault(player.getItemBySlot(slot).getItem(), List.of())) {
                effect.accept(player);
            }
        }
    }

    /** What is left of the damage. Plated coralium also strikes back. */
    public static float modifyDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount <= 0.0F || !ACConfig.armorPotionEffects.get()) return amount;
        if (source.getEntity() instanceof LivingEntity attacker && !source.is(DamageTypes.THORNS)
                && wears(victim, EquipmentSlot.CHEST, "plated_coralium") && victim.getRandom().nextBoolean()) {
            attacker.hurt(victim.damageSources().thorns(victim), 1.0F);
        }
        if (source.is(ACDamageTypes.DREAD) && wearsAll(victim, "dreadium_samurai")) return amount * 0.5F;
        if (source.is(ACDamageTypes.ACID) && wearsAll(victim, "ethaxium")) return 0.0F;
        return amount;
    }

    private static boolean wearsAll(LivingEntity wearer, String set) {
        return PIECES.keySet().stream().allMatch(slot -> wears(wearer, slot, set));
    }

    private static boolean wears(LivingEntity wearer, EquipmentSlot slot, String set) {
        return wearer.getItemBySlot(slot).is(BuiltInRegistries.ITEM.get(ACRef.id(set + PIECES.get(slot))));
    }
}
