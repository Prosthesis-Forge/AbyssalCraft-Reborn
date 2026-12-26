package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import net.minecraft.world.phys.Vec3;

/**
 * The moves of a greater dread spawn. It bites, and spits slugs out of a sac at its throat, which swells and glows
 * before. A blow at that time bursts the sac over the creature itself.
 */
final class DreadSpitter {

    static final String SPIT = "attack.spit";
    /** A weaker blow does not burst the sac. */
    private static final float BURSTING_BLOW = 3.0F;
    private static final float PAIN = 8.0F;
    /** How far to the side the three slugs fly, in degrees. */
    private static final float[] FAN = {0.0F, 9.0F, -9.0F};

    private final DreadSpawn creature;
    /** Its own spittle hurts it one tick later than the blow, which would protect it otherwise. */
    private boolean burst;

    DreadSpitter(DreadSpawn creature) {
        this.creature = creature;
        creature.moves().add("attack.bite").lasts(10, 2, 12).reach(1.3D).turning(18.0F, 0.0F).when(target -> creature.isFree())
            .hits(() -> {
                Blows.sound(creature, "entity.evoker_fangs.attack", 1.0F, 0.8F);
                Blows.strikeAll(creature, Reach.ahead(creature, 1.9D, 100.0D), 1.0F);
            });
        creature.moves().add(SPIT).lasts(24, 3, 16).cooldown(70).reach(3.0D, 14.0D).turning(12.0F, 3.0F).when(target -> creature.isFree())
            .windingUp(tick -> {
                if (tick % 6 == 0) Blows.sound(creature, "entity.slime.squish", 1.2F, 0.5F + tick * 0.03F);
            })
            .acting(tick -> creature.spit(1.1D, FAN[tick]))
            .breaksAt(BURSTING_BLOW, this::burst);
        creature.moves().add(DreadSpawn.BIRTH).lasts(24, 0, 10).onCommand().windingUp(tick -> {
            if (tick == 23) creature.giveBirth();
        });
        creature.moves().add(DreadSpawn.STUNNED).lasts(40, 0, 0).onCommand();
    }

    private void burst() {
        burst = true;
        Vec3 throat = creature.position().add(Body.facing(creature).scale(0.7D)).add(0.0D, 0.5D, 0.0D);
        Blows.sound(creature, "entity.slime.death", 1.5F, 0.6F);
        Blows.sound(creature, "block.lava.extinguish", 0.8F, 0.8F);
        Blows.shards(creature, "minecraft:orange_stained_glass", throat, 30, 0.3D);
        creature.shred(throat, 16, 0.3D);
        creature.moves().start(DreadSpawn.STUNNED);
    }

    void tick() {
        if (!burst) return;
        burst = false;
        DamageCompat.endCooldown(creature);
        DamageCompat.hurt(creature, creature.damageSources().generic(), PAIN);
    }
}
