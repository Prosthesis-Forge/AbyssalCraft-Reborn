package com.shinoow.abyssalcraft.content.energy.disruption;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.core.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.energy.DeityType;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The disruptions that wild energy can cause. */
public final class Disruptions {

    private Disruptions() {}

    public static void bootstrap() {
        DisruptionHandler handler = DisruptionHandler.instance();

        handler.registerDisruption(new LightningDisruption("lightning", null));

        // Potion family.
        handler.registerDisruption(new PotionDisruption("poisonPotion", null,
            () -> new MobEffectInstance(MobEffects.POISON, 600)));
        handler.registerDisruption(new PotionDisruption("slownessPotion", null,
            () -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600)));
        handler.registerDisruption(new PotionDisruption("weaknessPotion", null,
            () -> new MobEffectInstance(MobEffects.WEAKNESS, 600)));
        handler.registerDisruption(new PotionDisruption("witherPotion", null,
            () -> new MobEffectInstance(MobEffects.WITHER, 600)));
        // Coralium plague.
        handler.registerDisruption(new PotionDisruption("coraliumPotion", null,
            () -> MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 600, 0)));

        // Player-targeted family.
        handler.registerDisruption(new PlayerDisruption("freeze", null,
            (player, level) -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 14))));
        handler.registerDisruption(new PlayerDisruption("randomTeleport", null,
            Disruptions::teleportRandomly));
        handler.registerDisruption(new PlayerDisruption("famineAzathoth", DeityType.AZATHOTH,
            (player, level) -> player.getFoodData().setFoodLevel(0)));
        handler.registerDisruption(new PlayerDisruption("famineShuNiggurath", DeityType.SHUBNIGGURATH,
            (player, level) -> player.getFoodData().setFoodLevel(0)));

        handler.registerDisruption(new SpawnDisruption("spawnShoggoth", null,
            ShoggothEntities.LESSER_SHOGGOTH, 1));
        handler.registerDisruption(new SwarmDisruption("swarmShadow", null,
            CommonEntities.SHADOW_CREATURE, CommonEntities.SHADOW_MONSTER, CommonEntities.SHADOW_BEAST));
        handler.registerDisruption(new SwarmDisruption("swarmSheep", DeityType.SHUBNIGGURATH,
            DemonEntities.EVIL_SHEEP, () -> EntityType.SHEEP));
        handler.registerDisruption(new SpawnDisruption("spawnShubOffspring", DeityType.SHUBNIGGURATH,
            BossEntities.SHUB_OFFSPRING, 1));
        handler.registerDisruption(new DisplaceEntitiesDisruption());
        handler.registerDisruption(new PotentialEnergyDisruption());
        handler.registerDisruption(new DrainNearbyPEDisruption());
        handler.registerDisruption(new AnimalCorruptionDisruption());
        handler.registerDisruption(new OozeDisruption());
        handler.registerDisruption(new RandomMobDisruption("randomSwarm", 4));
        handler.registerDisruption(new RandomMobDisruption("randomSpawn", 1));
        handler.registerDisruption(new SacrificeCorruptionDisruption(
            "sacrificeCorruptionJzahar", DeityType.JZAHAR));
        handler.registerDisruption(new SacrificeCorruptionDisruption(
            "sacrificeCorruptionYogSothoth", DeityType.YOGSOTHOTH));
        handler.registerDisruption(new FireDisruption());
        handler.registerDisruption(new FireRainDisruption());
        handler.registerDisruption(new InvisibleSwarmDisruption(
            "invisibleSwarmHastur", DeityType.HASTUR));
        handler.registerDisruption(new InvisibleSwarmDisruption(
            "invisibleSwarmNyarlathotep", DeityType.NYARLATHOTEP));
    }

    /** {@code DisruptionTeleportRandomly}: fling the player up to 32 blocks away (vanilla ender maths). */
    private static void teleportRandomly(Player player, Level level) {
        double x = player.getX() + (level.random.nextDouble() - 0.5D) * 64.0D;
        double y = player.getY() + (level.random.nextInt(64) - 32);
        double z = player.getZ() + (level.random.nextDouble() - 0.5D) * 64.0D;
        player.randomTeleport(x, y, z, true);
    }
}
