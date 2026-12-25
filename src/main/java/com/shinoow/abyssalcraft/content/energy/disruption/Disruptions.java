package com.shinoow.abyssalcraft.content.energy.disruption;

import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.disruption.Disruption;
import com.shinoow.abyssalcraft.core.world.Lightning;
import com.shinoow.abyssalcraft.platform.creature.SpawnPool;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.FireballCompat;
import com.shinoow.abyssalcraft.platform.entity.IgniteCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Everything that can go wrong when energy is drawn without a Place of Power. */
public final class Disruptions {

    private static final int SWARM = 4;
    private static final int TELEPORT_RANGE = 32;

    public static final List<Disruption> ALL = List.of(
        any("lightning", (level, pos, players) -> Lightning.strike(level, pos, false)),
        players("fire", null, player -> IgniteCompat.ignite(player, 20)),
        any("fireRain", (level, pos, players) -> rainFire(level, pos)),
        players("freeze", null, player -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 14))),
        effect("poisonPotion", () -> new MobEffectInstance(MobEffects.POISON, 600)),
        effect("slownessPotion", () -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600)),
        effect("weaknessPotion", () -> new MobEffectInstance(MobEffects.WEAKNESS, 600)),
        effect("witherPotion", () -> new MobEffectInstance(MobEffects.WITHER, 600)),
        effect("coraliumPotion", () -> MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 600, 0)),
        players("randomTeleport", null, Disruptions::teleport),
        any("displace", (level, pos, players) -> displace(level, pos)),
        players("potentialEnergy", null, EnergyLoss::first),
        any("potentialEnergyDrain", EnergyLoss::around),
        any("ooze", (level, pos, players) -> ooze(level, pos)),
        new Disruption("animalCorruption", DeityType.SHUBNIGGURATH, Corruption::animals),
        swarm("spawnShoggoth", null, 1, ShoggothEntities.LESSER_SHOGGOTH),
        swarm("swarmShadow", null, SWARM, CommonEntities.SHADOW_CREATURE, CommonEntities.SHADOW_MONSTER, CommonEntities.SHADOW_BEAST),
        any("randomSwarm", (level, pos, players) -> randomMonsters(level, pos, SWARM)),
        any("randomSpawn", (level, pos, players) -> randomMonsters(level, pos, 1)),
        players("famineAzathoth", DeityType.AZATHOTH, player -> player.getFoodData().setFoodLevel(0)),
        players("famineShubNiggurath", DeityType.SHUBNIGGURATH, player -> player.getFoodData().setFoodLevel(0)),
        swarm("swarmSheep", DeityType.SHUBNIGGURATH, SWARM, DemonEntities.EVIL_SHEEP, () -> EntityType.SHEEP),
        swarm("spawnShubOffspring", DeityType.SHUBNIGGURATH, 1, BossEntities.SHUB_OFFSPRING),
        new Disruption("sacrificeCorruptionJzahar", DeityType.JZAHAR, Corruption::sacrifices),
        new Disruption("sacrificeCorruptionYogSothoth", DeityType.YOGSOTHOTH, Corruption::sacrifices),
        new Disruption("invisibleSwarmHastur", DeityType.HASTUR, Disruptions::unseen),
        new Disruption("invisibleSwarmNyarlathotep", DeityType.NYARLATHOTEP, Disruptions::unseen));

    private Disruptions() {}

    private static Disruption any(String name, Disruption.Deed deed) {
        return new Disruption(name, null, deed);
    }

    /** Something that happens to every player nearby. */
    private static Disruption players(String name, @Nullable DeityType deity, Consumer<Player> deed) {
        return new Disruption(name, deity, (level, pos, players) -> players.forEach(deed));
    }

    /** An effect on everything that lives nearby. */
    private static Disruption effect(String name, Supplier<MobEffectInstance> effect) {
        return any(name, (level, pos, players) -> nearby(level, pos).forEach(entity -> entity.addEffect(effect.get())));
    }

    /** Creatures that appear nearby, so many of each kind. */
    @SafeVarargs
    private static Disruption swarm(String name, @Nullable DeityType deity, int each, Supplier<? extends EntityType<?>>... kinds) {
        return new Disruption(name, deity, (level, pos, players) -> {
            for (Supplier<? extends EntityType<?>> kind : kinds) {
                for (int index = 0; index < each; index++) MobSpawnCompat.spawnNear(level, pos, kind.get());
            }
        });
    }

    private static List<LivingEntity> nearby(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(16.0D));
    }

    /** Large fireballs fall down in eight places around, each of them in half of all cases. */
    private static void rainFire(ServerLevel level, BlockPos pos) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            if ((x != 0 || z != 0) && level.getRandom().nextBoolean()) {
                FireballCompat.drop(level, Vec3.atLowerCornerOf(pos).add(x * 2.5D, 10.0D, z * 2.5D));
            }
        }
    }

    private static void teleport(Player player) {
        EntityCompat.blink(player, player.getX() + offset(player), player.getY() + offset(player), player.getZ() + offset(player));
    }

    private static double offset(Player player) {
        return (player.getRandom().nextDouble() * 2.0D - 1.0D) * TELEPORT_RANGE;
    }

    /** Everyone changes places with someone else. */
    private static void displace(ServerLevel level, BlockPos pos) {
        List<LivingEntity> entities = nearby(level, pos);
        for (LivingEntity entity : entities) {
            LivingEntity other = entities.get(level.getRandom().nextInt(entities.size()));
            Vec3 place = entity.position();
            entity.teleportTo(other.getX(), other.getY(), other.getZ());
            other.teleportTo(place.x, place.y, place.z);
        }
    }

    /** Shoggoth ooze grows within two to five blocks, densest right around the place. */
    private static void ooze(ServerLevel level, BlockPos pos) {
        int radius = 2 + level.getRandom().nextInt(4);
        BoundingBox around = new BoundingBox(pos).inflatedBy(1);
        BlockState ooze = ShoggothBlocks.SHOGGOTH_OOZE.get().defaultBlockState();
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
            if (!(around.isInside(target) && level.getRandom().nextBoolean()) && level.getRandom().nextInt(3) != 0) continue;
            BlockState state = level.getBlockState(target);
            if (state.is(ooze.getBlock())) {
                int layers = Math.min(SnowLayerBlock.MAX_HEIGHT, state.getValue(SnowLayerBlock.LAYERS) + 1);
                level.setBlockAndUpdate(target, state.setValue(SnowLayerBlock.LAYERS, layers));
            } else if (state.canBeReplaced() && state.getFluidState().isEmpty() && ooze.canSurvive(level, target)) {
                level.setBlockAndUpdate(target, ooze.setValue(SnowLayerBlock.LAYERS, 1 + level.getRandom().nextInt(5)));
            }
        }
    }

    /** Monsters of the biome, except for the lesser dreadbeast. */
    private static void randomMonsters(ServerLevel level, BlockPos pos, int count) {
        Biome biome = level.getBiome(pos).value();
        for (int index = 0; index < count; index++) {
            SpawnPool.pick(biome, MobCategory.MONSTER, level.getRandom())
                .filter(type -> type != CommonEntities.LESSER_DREADBEAST.get())
                .ifPresent(type -> MobSpawnCompat.spawnNear(level, pos, type));
        }
    }

    /** Two to five endermen that nobody can see for ten minutes. */
    private static void unseen(ServerLevel level, BlockPos pos, List<? extends Player> players) {
        for (int count = 2 + level.getRandom().nextInt(4); count > 0; count--) {
            MobSpawnCompat.spawnNear(level, pos, EntityType.ENDERMAN, enderman ->
                enderman.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 12000, 0, false, false)));
        }
    }
}
