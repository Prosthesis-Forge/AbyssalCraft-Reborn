package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.DragonBoss;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.dev.EntityDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.player.TeleportCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Single moves in the world, against an iron golem that stands still: what they do to the ground and to the air. */
final class FightGallery {

    private static final int TRAVEL = 200;
    /** How far the viewer stands away, and how high. */
    private static final double DISTANCE = 11.0D;
    private static final double HEIGHT = 4.0D;
    private static final float DOWN = 14.0F;
    /** Level ground of this size is looked for in steps, so many of them in every direction. */
    private static final int ARENA = 7;
    private static final int STEP = 12;
    private static final int STEPS = 6;
    private static final BlockPos MIDDLE = new BlockPos(72, 0, 72);
    /** So high the dragon is when she begins, unless she stands on the ground. */
    private static final double FLIGHT = 11.0D;

    private static final Map<ResourceKey<Level>, BlockPos> PLACES = new HashMap<>();
    private static MinecraftServer server;

    /**
     * @param data  what the creature is loaded with, such as the phase of a boss
     * @param ticks how long after the beginning of the move the picture is taken
     * @param gap   how far the victim stands away
     */
    private record Scene(ResourceKey<Level> dimension, Supplier<? extends EntityType<? extends Mob>> type, String data, String move, int ticks, double gap) {}

    private FightGallery() {}

    static List<Gallery.Picture> pictures() {
        server = StructureGallery.prepare();
        List<Scene> scenes = List.of(
            new Scene(ACDimensions.OMOTHOL, BossEntities.JZAHAR, "{Phase:1}", "attack.overhead", 19, 5.0D),
            new Scene(ACDimensions.OMOTHOL, BossEntities.JZAHAR, "{Phase:1}", "attack.shard", 24, 8.0D),
            new Scene(ACDimensions.OMOTHOL, BossEntities.JZAHAR, "{Phase:2}", "attack.gates", 24, 9.0D),
            new Scene(ACDimensions.OMOTHOL, BossEntities.JZAHAR, "{Phase:2}", "attack.earthquake", 36, 8.0D),
            new Scene(ACDimensions.OMOTHOL, BossEntities.JZAHAR, "{Phase:2}", "attack.black_hole", 100, 9.0D),
            new Scene(ACDimensions.OMOTHOL, BossEntities.JZAHAR, "{Phase:3}", "attack.slam", 16, 6.0D),
            new Scene(ACDimensions.DARK_REALM, BossEntities.SACTHOTH, "{Phase:1}", "attack.overhead", 28, 5.0D),
            new Scene(ACDimensions.DARK_REALM, BossEntities.SACTHOTH, "{Phase:1}", "misc.darkness", 48, 7.0D),
            new Scene(ACDimensions.DARK_REALM, BossEntities.SACTHOTH, "{Phase:1}", "misc.darkness", 64, 7.0D),
            new Scene(ACDimensions.DARK_REALM, BossEntities.SACTHOTH, "{Phase:2}", "attack.breath", 36, 7.0D),
            new Scene(ACDimensions.DARK_REALM, BossEntities.SACTHOTH, "{Phase:2}", "attack.hands", 40, 8.0D),
            new Scene(ACDimensions.DARK_REALM, BossEntities.SACTHOTH, "{Phase:3}", "misc.split", 60, 8.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.DRAGON_BOSS, "{Phase:1}", "attack.dive", 42, 14.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.DRAGON_BOSS, "{Phase:1}", "attack.strafe", 50, 14.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.DRAGON_BOSS, "{Phase:2,Grounded:1b}", "attack.breath", 44, 7.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.DRAGON_BOSS, "{Phase:2,Grounded:1b}", "attack.slam", 18, 3.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.DRAGON_BOSS, "{Phase:3}", "attack.crystals", 32, 9.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.DRAGON_BOSS, "{Phase:3}", "attack.leap", 28, 9.0D),
            new Scene(ACDimensions.ABYSSAL_WASTELAND, BossEntities.SKELETON_GOLIATH, "{}", "attack.sweep", 22, 4.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:1}", "attack.spit", 40, 7.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:1}", "attack.birth", 90, 8.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:1}", "attack.breath", 60, 4.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:1}", "attack.slam", 24, 6.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:1}", "attack.slam", 34, 6.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:2}", "attack.fog", 100, 6.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.CHAGAROTH, "{Phase:3}", "attack.wave", 110, 6.0D),
            new Scene(ACDimensions.DREADLANDS, BossEntities.DREADGUARD, "{}", "attack.breath", 40, 6.0D),
            new Scene(ACDimensions.DREADLANDS, CommonEntities.LESSER_DREADBEAST, "{}", "attack.charge", 22, 9.0D));
        List<Gallery.Picture> pictures = new ArrayList<>();
        for (Scene scene : scenes) {
            String name = scene.type.get().getDescriptionId().replaceAll(".*\\.", "") + scene.move.replaceAll(".*\\.", "-") + "-" + scene.ticks;
            // Every step waits as long as the last one, so the way there takes several of them.
            List<Runnable> steps = new ArrayList<>();
            steps.add(StructureGallery.onServer(player -> look(player, scene.dimension)));
            for (int waited = scene.ticks; waited < TRAVEL; waited += scene.ticks) steps.add(() -> {});
            steps.add(StructureGallery.onServer(player -> begin(player, scene)));
            pictures.add(new Gallery.Picture(name, scene.ticks, steps));
        }
        return pictures;
    }

    private static void look(ServerPlayer player, ResourceKey<Level> dimension) {
        ServerLevel level = server.getLevel(dimension);
        BlockPos place = PLACES.computeIfAbsent(dimension, key -> findPlace(level));
        level.getEntitiesOfClass(Mob.class, new AABB(place).inflate(64.0D)).forEach(Entity::discard);
        player.setYRot(0.0F);
        player.setXRot(DOWN);
        TeleportCompat.teleport(player, level, place.getX() + 0.5D, place.getY() + HEIGHT, place.getZ() + 0.5D - DISTANCE);
    }

    /** The most level piece of dry ground around. Nothing is as level as the void, but nobody can stand there. */
    private static BlockPos findPlace(ServerLevel level) {
        BlockPos best = MIDDLE;
        int least = Integer.MAX_VALUE;
        for (int x = -STEPS; x <= STEPS; x++) {
            for (int z = -STEPS; z <= STEPS; z++) {
                BlockPos place = ground(level, MIDDLE.getX() + x * STEP, MIDDLE.getZ() + z * STEP);
                int uneven = Math.abs(x) + Math.abs(z);
                for (int side = -ARENA; side <= ARENA; side++) {
                    for (int far = -ARENA * 2; far <= ARENA; far++) {
                        BlockPos there = ground(level, place.getX() + side, place.getZ() + far);
                        int difference = Math.abs(there.getY() - place.getY());
                        uneven += difference * difference + (level.getFluidState(there.below()).isEmpty() ? 0 : 50)
                            + (level.getBlockState(there.below()).isAir() ? 1000 : 0);
                    }
                }
                if (uneven >= least) continue;
                least = uneven;
                best = place;
            }
        }
        return best;
    }

    private static BlockPos ground(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static void begin(ServerPlayer player, Scene scene) {
        ServerLevel level = (ServerLevel) player.level();
        BlockPos place = PLACES.get(scene.dimension);
        level.getEntitiesOfClass(Mob.class, new AABB(place).inflate(64.0D)).forEach(Entity::discard);
        Mob creature = MobSpawnCompat.create(scene.type.get(), level);
        Mob victim = MobSpawnCompat.create(EntityType.IRON_GOLEM, level);
        double apart = scene.gap + (creature.getBbWidth() + victim.getBbWidth()) / 2.0D;
        EntityDevCompat.load(creature, scene.data);
        // The viewer looks south, where the east is on the left.
        put(level, creature, place, apart / 2.0D, 90.0F);
        put(level, victim, place, -apart / 2.0D, -90.0F);
        victim.setNoAi(true);
        if (creature instanceof DragonBoss dragon && !dragon.isGrounded()) dragon.setPos(dragon.position().add(0.0D, FLIGHT, 0.0D));
        creature.setTarget(victim);
        ((Performer) creature).moves().start(scene.move);
    }

    private static void put(ServerLevel level, Mob mob, BlockPos place, double east, float yaw) {
        BlockPos ground = ground(level, (int) Math.floor(place.getX() + 0.5D + east), place.getZ());
        mob.setPos(place.getX() + 0.5D + east, ground.getY(), place.getZ() + 0.5D);
        mob.setYRot(yaw);
        mob.yBodyRot = mob.yBodyRotO = yaw;
        mob.setYHeadRot(yaw);
        level.addFreshEntity(mob);
    }
}
