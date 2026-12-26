package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * A fist of Cha'garoth, which crawls on its fingers. It slaps, closes around somebody and squeezes until something hurts
 * it, or digs itself in and breaks out of the ground under its target.
 */
public final class ChagarothFistMob extends DreadMinion {

    private static final String SQUEEZE = "attack.squeeze";
    private static final String BURROW = "attack.burrow";

    private static final double GRASP = 2.2D;
    /** Whoever is wider does not fit between its fingers. */
    private static final float WIDEST = 1.5F;
    /** It squeezes once in so many ticks, each time harder. */
    private static final int PULSE = 10;
    private static final int PULSES = 5;

    /** The times of the burrowing, in ticks: it is gone, the ground cracks, it no longer follows, it is there again. */
    private static final int GONE = 14;
    private static final int CRACKING = 36;
    private static final int STAYING = 44;
    private static final int BACK = 53;
    private static final int BREAKING_OUT = 56;
    private static final double DIGGING_SPEED = 0.45D;
    private static final double BREACH = 1.8D;

    private final Grip grip = new Grip(this, () -> position().add(Body.facing(this).scale(0.95D)).add(0.0D, 0.4D, 0.0D));
    @Nullable
    private Omen omen;

    public ChagarothFistMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.CHAGAROTH_FIST);
        moves().add("attack.slap").lasts(10, 2, 12).reach(1.4D).turning(20.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.spider.ambient", 0.8F, 0.5F);
            })
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.knockback", 1.2F, 0.6F);
                Blows.crumbs(this, Reach.before(this, 1.2D), 10);
                Blows.strikeAll(this, Reach.ahead(this, 1.9D, 110.0D), 1.0F);
            });
        moves().add("attack.grab").lasts(14, 2, 12).cooldown(160).reach(GRASP).turning(15.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.ravager.attack", 1.0F, 0.6F);
                if (tick == 12) Body.lunge(this, 0.4D, 0.12D);
            })
            .hits(this::grab);
        moves().add(SQUEEZE).lasts(PULSE * (PULSES + 1), 0, 8).onCommand().turning(0.0F, 0.0F)
            .windingUp(this::squeeze)
            .onEnd(grip::release);
        moves().add(BURROW).lasts(BREAKING_OUT, 3, 16).cooldown(200).reach(3.0D, 12.0D).turning(0.0F, 0.0F)
            .when(target -> onGround() && !isPassenger() && !isInWater())
            .windingUp(this::burrow)
            .hits(this::breakOut)
            .onEnd(() -> {
                if (omen != null) omen.discard();
                omen = null;
            });
        moves().add(RestGoal.RISE).lasts(30, 0, 0).onCommand();
    }

    private void grab() {
        Blows.sound(this, "entity.player.attack.sweep", 1.0F, 0.5F);
        LivingEntity target = getTarget();
        if (!Blows.strikeTarget(this, GRASP + 0.2D, 0.5F) || !target.isAlive() || target.getBbWidth() > WIDEST) return;
        target.stopRiding();
        grip.seize(target, PULSE * (PULSES + 1) + 2, 0.0F);
        moves().start(SQUEEZE);
    }

    private void squeeze(int tick) {
        LivingEntity victim = grip.victim();
        if (victim == null) {
            moves().stop();
        } else if (tick % PULSE == 0 && tick > 0) {
            int pulse = tick / PULSE;
            Blows.sound(this, "entity.turtle.egg_crack", 1.2F, 0.4F + pulse * 0.1F);
            Blows.strike(this, victim, 0.05F + pulse * 0.1F);
        } else if (tick == PULSE * (PULSES + 1) - 1) {
            grip.release();
            Body.knock(victim, position(), 0.8D, 0.3D);
        }
    }

    /** Digs itself in, comes after its target below the ground, and lets the ground crack where it will break out. */
    private void burrow(int tick) {
        if (tick == 0) Blows.sound(this, "entity.warden.dig", 1.0F, 1.4F);
        if (tick % 2 == 0) Blows.crumbs(this, position(), tick < GONE ? 12 : 6);
        if (tick < GONE || tick >= BREAKING_OUT) return;
        if (tick < STAYING) dig();
        if (tick % 6 == 0) Blows.sound(this, "item.shovel.flatten", 0.8F, 0.5F);
        if (tick == CRACKING) omen = Omen.mark((ServerLevel) level(), position(), BREACH, BREAKING_OUT - CRACKING, SIGN);
        else if (omen != null) omen.setPos(position());
    }

    /** It stays under the ground on which others stand, and does not cross a gap or come out where it has no room. */
    private void dig() {
        LivingEntity target = getTarget();
        if (target == null) return;
        Vec3 way = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
        if (way.length() > DIGGING_SPEED) way = way.normalize().scale(DIGGING_SPEED);
        // From two blocks below on it finds steps, but not the floor above a low ceiling.
        Vec3 next = Reach.onGround(level(), position().add(way.x, -2.0D, way.z));
        AABB box = getBoundingBox().move(next.subtract(position())).deflate(0.01D);
        if (!level().noCollision(this, box) || level().noCollision(this, box.move(0.0D, -0.2D, 0.0D))) return;
        setPos(next.x, next.y, next.z);
        Body.turn(this, target, 20.0F);
    }

    private void breakOut() {
        Blows.sound(this, "entity.generic.explode", 0.7F, 1.2F);
        Blows.sound(this, "entity.warden.emerge", 0.8F, 1.6F);
        Blows.crack(this, position(), BREACH);
        Blows.crumbs(this, position(), 30);
        for (LivingEntity victim : Reach.near(this, position(), BREACH)) {
            if (Blows.strike(this, victim, 1.2F)) Body.knock(victim, position(), 0.35D, 0.7D);
        }
    }

    /** Whether it is under the ground, where nothing gets at it. */
    public boolean isBelow() {
        float time = moves().time(0.0F);
        return moves().is(BURROW) && time >= GONE && time < BACK;
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        if (isBelow() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        boolean hurt = super.takeDamage(source, amount);
        if (hurt) grip.hurt(amount);
        return hurt;
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !isBelow();
    }

    @Override
    public boolean isPushable() {
        return super.isPushable() && !isBelow();
    }

    @Override
    protected void doPush(Entity other) {
        if (!isBelow()) super.doPush(other);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        grip.tick();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isBelow() ? null : ModSounds.event("dreadspawn.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadspawn.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadspawn.death");
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SPIDER_STEP;
    }
}
