package com.shinoow.abyssalcraft.content.creature.move;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** What the moves of several creatures do to others and to the ground. */
public final class Blows {

    private static final ResourceLocation SHARE = ACRef.id("share_of_a_blow");

    private Blows() {}

    /**
     * Strikes as in melee, with everything that a blow of the creature does besides. Returns whether it hurt.
     *
     * @param share how much of the attack damage of the creature it deals; may be more than 1
     */
    public static boolean strike(Mob attacker, LivingEntity victim, float share) {
        AttributeInstance damage = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeCompat.setBonus(damage, SHARE, share - 1.0D, true);
        try {
            return DamageCompat.strike(attacker, victim);
        } finally {
            AttributeCompat.setBonus(damage, SHARE, 0.0D, false);
        }
    }

    /** Strikes the target if it is still there: before the creature and within reach. */
    public static boolean strikeTarget(Mob attacker, double reach, float share) {
        LivingEntity target = attacker.getTarget();
        return target != null && target.isAlive() && Reach.gap(attacker, target) <= reach
            && Reach.isAhead(attacker, target, 120.0D) && strike(attacker, target, share);
    }

    /** Strikes everyone of a list and returns how many it hurt. */
    public static int strikeAll(Mob attacker, List<LivingEntity> victims, float share) {
        int hurt = 0;
        for (LivingEntity victim : victims) if (strike(attacker, victim, share)) hurt++;
        return hurt;
    }

    /** Lets crumbs of the ground fly up in a ring, as a sign of a blow that shakes it. */
    public static void crack(Entity creature, Vec3 place, double radius) {
        int count = Mth.ceil(radius * 8.0D);
        for (int index = 0; index < count; index++) {
            double angle = Math.PI * 2.0D * index / count;
            crumbs(creature, place.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius), 3);
        }
    }

    /** Lets crumbs of the ground at a place fly up. */
    public static void crumbs(Entity creature, Vec3 place, int count) {
        Vec3 ground = Reach.onGround(creature.level(), place);
        BlockState block = creature.level().getBlockState(BlockPos.containing(ground.x, ground.y - 0.1D, ground.z));
        if (!block.isAir()) cloud(creature, new BlockParticleOption(ParticleTypes.BLOCK, block), ground.add(0.0D, 0.1D, 0.0D), count, 0.2D, 0.15D);
    }

    /** Lets pieces of a block fly from a place, given by its id because the names in the code of the game change. */
    public static void shards(Entity creature, String block, Vec3 place, int count, double size) {
        cloud(creature, new BlockParticleOption(ParticleTypes.BLOCK, BuiltInRegistries.BLOCK.get(ACRef.parse(block)).defaultBlockState()),
            place, count, size, 0.15D);
    }

    /** Makes a noise with a sound of the game, given by its id because the names in the code of the game change. */
    public static void sound(Entity creature, String sound, float volume, float pitch) {
        ResourceLocation id = ACRef.parse(sound);
        if (!BuiltInRegistries.SOUND_EVENT.containsKey(id)) ModInfo.LOGGER.error("There is no sound {}", id);
        creature.playSound(SoundEvent.createVariableRangeEvent(id), volume, pitch);
    }

    /** Shows particles in a cloud of so many blocks around a place to all players who are near. */
    public static void cloud(Entity creature, ParticleOptions particle, Vec3 place, int count, double size, double speed) {
        if (creature.level() instanceof ServerLevel level) {
            level.sendParticles(particle, place.x, place.y, place.z, count, size, size, size, speed);
        }
    }
}
