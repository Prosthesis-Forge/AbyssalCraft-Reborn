package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.world.ItemParticleCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * A guard of Cha'garoth, whose armor has grown into its flesh. As long as it does not strike, its shield takes most of
 * what comes from the front; its back is bare, and so is the mouth in its chest while it breathes dread. It does not go
 * far from its post.
 */
public final class DreadguardMob extends DreadMinion {

    private static final String BREATH = "attack.breath";
    private static final ResourceLocation BARE = ACRef.id("bare_flesh_of_a_dreadguard");

    private static final double SWEEP = 3.0D;
    private static final double CLEAVE_AHEAD = 2.2D;
    private static final double CLEAVE_RADIUS = 1.8D;
    /** The distance at which the breath no longer hurts. It takes that much, less the distance of the victim. */
    private static final float BREATH_RANGE = 4.5F;

    /** What the shield lets through. */
    private static final float BEHIND_THE_SHIELD = 0.4F;
    /** The shield covers so many degrees to each side, and from that many on somebody stands behind the guard. */
    private static final double COVERED = 75.0D;
    private static final double BACK = 105.0D;

    /** Whoever is farther from its post than this is none of its business. */
    private static final double WATCH = 24.0D;
    private static final double AT_POST = 1.5D;
    /** After so many ticks without finding the way back it stands guard where it is. */
    private static final int LOST = 400;

    /** How much of the way the shield covers in a tick when it goes up or down. */
    private static final float RAISING = 0.2F;

    @Nullable
    private BlockPos post;
    @Nullable
    private Omen omen;
    private float guarded;
    private float guardedBefore;

    public DreadguardMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.DREADGUARD);
        moves().add("attack.sweep").lasts(12, 2, 12).reach(2.2D).turning(15.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "item.armor.equip_chain", 1.0F, 0.6F);
            })
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 1.2F, 0.6F);
                Blows.strikeAll(this, Reach.ahead(this, SWEEP, 150.0D), 1.0F);
            });
        moves().add("attack.cleave").lasts(22, 2, 20).cooldown(120).reach(3.0D).turning(10.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.ravager.attack", 1.2F, 0.5F);
                if (tick == 8) omen = Omen.mark((ServerLevel) level(), Reach.before(this, CLEAVE_AHEAD), CLEAVE_RADIUS, 14, SIGN);
                if (tick > 8 && omen != null) omen.setPos(Reach.before(this, CLEAVE_AHEAD));
            })
            .hits(this::cleave)
            .onEnd(() -> {
                if (omen != null) omen.discard();
                omen = null;
            });
        moves().add(BREATH).lasts(20, 60, 10).cooldown(200).reach(3.0D).turning(10.0F, 3.0F)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(this, "entity.warden.sonic_charge", 1.0F, 0.6F);
            })
            .acting(this::breathe);
        moves().add(RestGoal.RISE).lasts(34, 0, 0).onCommand();
    }

    private void cleave() {
        Vec3 place = Reach.before(this, CLEAVE_AHEAD);
        Blows.sound(this, "entity.generic.explode", 0.7F, 1.3F);
        Blows.sound(this, "item.trident.hit_ground", 1.2F, 0.6F);
        Blows.crack(this, place, CLEAVE_RADIUS);
        for (LivingEntity victim : Reach.near(this, place, CLEAVE_RADIUS)) {
            if (Blows.strike(this, victim, 1.5F)) Body.knock(victim, position(), 0.4D, 0.3D);
        }
    }

    private void breathe(int tick) {
        if (tick % 5 != 0) return;
        if (tick < 40) playSound(ModSounds.event("dreadguard.barf"), 0.5F + getRandom().nextFloat(), 0.3F + getRandom().nextFloat() * 0.6F);
        DamageSource breath = ACDamageTypes.source(this, ACDamageTypes.DREAD);
        for (LivingEntity victim : Reach.ahead(this, BREATH_RANGE, 80.0D)) {
            float amount = BREATH_RANGE - distanceTo(victim);
            if (amount <= 0.0F || EffectHooks.isDreadImmune(victim) || !hasLineOfSight(victim)) continue;
            if (DamageCompat.hurt(victim, breath, amount)) Infection.dread(victim);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        guardedBefore = guarded;
        guarded = Mth.clamp(guarded + (isAggressive() && moves().current() == null && isAlive() ? RAISING : -RAISING), 0.0F, 1.0F);
        if (moves().is(BREATH) && moves().phase() == Moves.Phase.ACTING && ACConfig.particleEntity.get()) showBreath();
    }

    /** How far it has raised its shield, from 0 to 1. Only a client knows. */
    public float guarded(float partialTick) {
        return Mth.lerp(partialTick, guardedBefore, guarded);
    }

    /** Blows crumbs out of the chest, about as far as the breath hurts. */
    private void showBreath() {
        Vec3 way = Body.facing(this);
        Vec3 mouth = position().add(way.scale(0.4D)).add(0.0D, getBbHeight() * 0.68D, 0.0D);
        for (int index = 0; index < 12; index++) {
            ParticleOptions particle = index % 4 == 0 ? ParticleTypes.FLAME
                : crumbs(index % 2 == 0 ? "dread_fragment" : "dreaded_shard_of_abyssalnite");
            Vec3 speed = way.add(random.nextGaussian() * 0.2D, random.nextGaussian() * 0.12D - 0.05D, random.nextGaussian() * 0.2D)
                .scale(index % 4 == 0 ? 0.2D : 0.3D + random.nextDouble() * 0.3D);
            level().addParticle(particle, mouth.x + random.nextGaussian() * 0.15D, mouth.y + random.nextGaussian() * 0.15D,
                mouth.z + random.nextGaussian() * 0.15D, speed.x, speed.y, speed.z);
        }
    }

    private static ParticleOptions crumbs(String item) {
        return ItemParticleCompat.crumbs(new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id(item))));
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        Vec3 origin = level().isClientSide() ? null : Reach.origin(source);
        if (origin == null) return super.takeDamage(source, amount);
        // Whoever shoots at it from afar does not find its back for long.
        if (getTarget() == null && source.getEntity() != null) Body.turn(this, source.getEntity(), 90.0F);
        if (moves().is(BREATH) || Reach.isBehind(this, origin, BACK)) return takeBare(source, amount);
        if (moves().current() != null || source.is(DamageTypeTags.BYPASSES_SHIELD) || Reach.isBehind(this, origin, COVERED)) {
            return super.takeDamage(source, amount);
        }
        boolean hurt = super.takeDamage(source, amount * BEHIND_THE_SHIELD);
        if (hurt) {
            Blows.sound(this, "item.shield.block", 1.2F, 0.7F);
            Blows.cloud(this, ParticleTypes.CRIT, position().add(Body.facing(this).scale(0.8D)).add(0.0D, getBbHeight() * 0.55D, 0.0D),
                12, 0.25D, 0.4D);
        }
        return hurt;
    }

    /** Where there is no plate its armor counts only half. */
    private boolean takeBare(DamageSource source, float amount) {
        AttributeCompat.setBonus(getAttribute(Attributes.ARMOR), BARE, -0.5D, true);
        try {
            return super.takeDamage(source, amount);
        } finally {
            AttributeCompat.setBonus(getAttribute(Attributes.ARMOR), BARE, 0.0D, false);
        }
    }

    @Override
    protected void registerAttack() {
        super.registerAttack();
        goalSelector.addGoal(4, new PostGoal());
    }

    /** It leaves those alone who are too far from its post, so that nobody can lead it away. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target != null && isFarFromPost(target.position()) ? null : target);
    }

    private boolean isFarFromPost(Vec3 place) {
        return post != null && post.distToCenterSqr(place) > WATCH * WATCH;
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (post == null && onGround()) post = blockPosition();
        LivingEntity target = getTarget();
        if (target != null && isFarFromPost(target.position())) setTarget(null);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putPos("Post", post);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        post = in.getPos("Post");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("dreadguard.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadguard.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadguard.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }

    /** Goes back to its post when there is nobody to fight, and stays there. */
    private final class PostGoal extends Goal {

        private int searching;

        private PostGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() == null && post != null;
        }

        @Override
        public void start() {
            searching = 0;
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            if (post == null || post.distToCenterSqr(getX(), getY() + 0.5D, getZ()) < AT_POST * AT_POST) {
                searching = 0;
            } else if (++searching > LOST / 2) {
                post = blockPosition();
                getNavigation().stop();
            } else if (searching % 10 == 1 && getNavigation().isDone()) {
                getNavigation().moveTo(post.getX() + 0.5D, post.getY(), post.getZ() + 0.5D, 1.0D);
            }
        }
    }
}
