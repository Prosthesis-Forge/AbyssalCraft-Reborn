package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Its head is only a lure. The wool of its chest opens, and tongues haul in what stands before the mouth behind it. */
public final class DemonSheep extends DemonAnimal {

    private static final double REACH = 4.5D;
    /** The tick of the grip in which the tongues have reached their full length. */
    private static final int CATCH = 2;
    private static final int SWALLOW = 9;
    /** How fast it hauls, in blocks per tick. */
    private static final double HAUL = 0.42D;

    private final List<LivingEntity> caught = new ArrayList<>();

    public DemonSheep(EntityType<? extends Monster> type, Level level) {
        super(type, level, AnimalKind.SHEEP, 64);
        moves().add("attack.bite").lasts(9, 2, 10).reach(1.0D).turning(20.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 1) openWool(0.8F);
            })
            .hits(() -> {
                snap(0.8F);
                Blows.strikeTarget(this, 1.6D, 1.0F);
            });
        moves().add("attack.tongue").lasts(18, 10, 16).cooldown(110).reach(1.5D, 4.2D).turning(12.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) openWool(1.3F);
                if (tick == 12) Blows.sound(this, "entity.ravager.ambient", 0.8F, 0.6F);
            })
            .acting(this::haul)
            .onEnd(caught::clear);
    }

    private void openWool(float volume) {
        Blows.sound(this, "entity.sheep.shear", volume, 0.5F);
        Blows.sound(this, "entity.warden.heartbeat", volume, 1.4F);
        Blows.shards(this, kind().hide(), Reach.before(this, 0.7D).add(0.0D, 0.8D, 0.0D), 6, 0.2D);
    }

    private void snap(float volume) {
        Blows.sound(this, "entity.evoker_fangs.attack", volume, 0.6F);
        playSound(kind().ambient(), volume, 0.4F);
    }

    /** A shield keeps the tongues off. */
    private void haul(int tick) {
        if (tick == 0) Blows.sound(this, "entity.frog.tongue", 1.6F, 0.5F);
        if (tick == CATCH) {
            for (LivingEntity victim : Reach.ahead(this, REACH, 40.0D)) {
                if (hasLineOfSight(victim) && Blows.strike(this, victim, 0.5F)) caught.add(victim);
            }
            if (!caught.isEmpty()) Blows.sound(this, "entity.slime.attack", 1.2F, 0.6F);
        } else if (tick > CATCH && tick < SWALLOW) {
            caught.forEach(this::pull);
        } else if (tick == SWALLOW) {
            snap(1.2F);
            for (LivingEntity victim : Reach.ahead(this, 1.3D, 110.0D)) {
                if (!caught.contains(victim)) continue;
                DamageCompat.endCooldown(victim);
                Blows.strike(this, victim, 1.0F);
            }
        }
    }

    private void pull(LivingEntity victim) {
        double share = 1.0D - Mth.clamp(victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0D, 1.0D);
        if (!victim.isAlive() || Reach.gap(this, victim) < 0.4D || share == 0.0D) return;
        Vec3 way = position().subtract(victim.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(HAUL * share);
        EntityCompat.push(victim, way.x, Math.min(victim.getDeltaMovement().y, 0.1D), way.z);
    }

    /** One mouth after the other yawns. */
    @Override
    protected void showHabit(int tick) {
        if (tick == 10 || tick == 22 || tick == 38) Blows.sound(this, "entity.ravager.ambient", 0.35F, 0.5F + tick * 0.01F);
        if (tick == 19 || tick == 32 || tick == 50) Blows.sound(this, "entity.evoker_fangs.attack", 0.4F, 0.8F);
    }
}
