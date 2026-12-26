package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.PurgeHooks;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A dreadling: two people whom the plague has fused into one. Its long arm claws at whom it reaches, and its chest is a
 * mouth with which it throws itself at others. When it dies it swells and bursts into a mist of plague.
 */
public class Dreadling extends DreadFlesh {

    /** How close the open chest has to come to a body to bite it. */
    private static final double BITE = 1.0D;
    /** The tick of the leap in which the chest snaps shut. */
    private static final int SNAP = 3;
    private static final double MIST_RADIUS = 2.0D;
    private static final int MIST_TICKS = 120;
    private static final int MIST_PLAGUE_TICKS = 200;
    /** The tick of its death in which it bursts. */
    private static final int BURST = 17;

    private boolean bitten;

    public Dreadling(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.claw").lasts(9, 2, 10).reach(1.2D).turning(20.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 0.8F, 0.7F);
                Blows.strikeTarget(this, 2.0D, 1.0F);
            });
        moves().add("attack.maw").lasts(14, 8, 12).cooldown(90).reach(1.5D, 4.0D).turning(15.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Body.lunge(this, -0.3D, 0.1D);
                if (tick == 6) Blows.sound(this, "entity.zoglin.angry", 1.2F, 0.6F);
            })
            .acting(this::devour);
        moves().add(RestGoal.RISE).lasts(28, 0, 0).onCommand();
    }

    /** Leaps with an open chest that closes around the first body it meets. */
    private void devour(int tick) {
        LivingEntity target = getTarget();
        if (tick == 0) {
            bitten = false;
            Blows.sound(this, "entity.hoglin.attack", 1.0F, 0.7F);
            Body.leap(this, target == null ? position().add(Body.facing(this).scale(3.0D)) : target.position(), 0.3D, 0.9D);
        }
        if (tick == SNAP) Blows.sound(this, "entity.evoker_fangs.attack", 1.0F, 0.7F);
        if (tick < SNAP || bitten || target == null || Reach.gap(this, target) > BITE) return;
        bitten = true;
        Blows.strikeTarget(this, BITE, 1.4F);
    }

    @Override
    float voice() {
        return 0.8F;
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (!(level() instanceof ServerLevel level)) return;
        if (deathTime == 1) {
            Omen.mark(level, position(), MIST_RADIUS, BURST - 1, SIGN);
            Blows.sound(this, "entity.creeper.primed", 1.0F, 0.5F);
        }
        if (deathTime == BURST) burst(level);
    }

    private void burst(ServerLevel level) {
        Vec3 chest = position().add(0.0D, getBbHeight() * 0.5D, 0.0D);
        Blows.sound(this, "entity.slime.death_small", 1.5F, 0.5F);
        Blows.sound(this, "entity.turtle.egg_break", 1.5F, 0.5F);
        shred(chest, 40, 0.4D);
        if (ACConfig.no_potion_clouds.get() || PurgeHooks.isPurged(this)) return;
        AreaEffectCloud mist = new AreaEffectCloud(level, getX(), getY(), getZ());
        mist.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, MIST_PLAGUE_TICKS, 0));
        mist.setRadius((float) MIST_RADIUS);
        mist.setDuration(MIST_TICKS);
        mist.setWaitTime(0);
        mist.setRadiusPerTick(-0.5F / MIST_TICKS);
        level.addFreshEntity(mist);
    }
}
