package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.CorruptionRegistry;
import com.shinoow.abyssalcraft.content.creature.NaturalSpawns;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A dark offspring of Shub-Niggurath. It comes in dark nights and stands among the trees like a dead one, until somebody
 * is near enough. At new moon it calls the animals of the farms to its mother.
 */
public final class DarkOffspringMob extends EliteMob {

    private static final String SEIZE = "attack.seize";
    private static final String LIFT = "attack.lift";
    private static final String BELLOW = "misc.bellow";
    private static final String BARK = "abyssalcraft:dead_tree_log";

    private static final double WAKING = 6.0D;
    private static final int CALM = 100;
    private static final double STOMP_RADIUS = 2.75D;
    /** How far before its middle the front legs come down. */
    private static final double STOMP_PLACE = 1.2D;
    private static final int SIGN = 0x9BD03A;
    private static final double TENDRILS = 4.5D;
    /** The ticks in which the tendrils pull somebody up, and in which they hold and squeeze them. */
    private static final int PULLING = 6;
    private static final int SQUEEZING = 48;
    private static final int HELD = 62;
    /** So much damage to it frees whom it holds. */
    private static final float LOOSENING = 6.0F;
    private static final double HEARING = 16.0D;
    private static final int MOST_ANIMALS = 4;
    /** It calls every 60 to 90 seconds, and looks for animals again after 20 if there are none. */
    private static final int SILENCE = 1200;
    private static final int NEXT_TRY = 400;
    private static final int THUD = 15;

    private final Grip grip = new Grip(this, this::placeOfVictim);
    private Omen omen;
    private int silence = NEXT_TRY;
    /** It is about to call, and only has to finish what it does. */
    private boolean calls;

    public DarkOffspringMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.SHUB_OFFSPRING);
        moves().add("attack.lash").lasts(10, 2, 10).reach(2.0D).turning(20.0F, 0.0F)
            .onStart(() -> Blows.sound(this, "block.wood.hit", 0.8F, 0.5F))
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 1.0F, 0.6F);
                Blows.strikeTarget(this, 2.8D, 1.0F);
            });
        moves().add("attack.stomp").lasts(20, 2, 18).cooldown(140).reach(2.5D).turning(12.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.goat.screaming.prepare_ram", 1.5F, 0.5F);
                if (tick == 6) omen = Omen.mark((ServerLevel) level(), placeOfStomp(), STOMP_RADIUS, 14, SIGN);
                if (tick >= 6 && omen != null) omen.setPos(placeOfStomp());
            })
            .hits(this::stomp)
            .onEnd(() -> {
                if (omen != null) omen.discard();
            });
        moves().add(SEIZE).lasts(16, 6, 12).cooldown(180).reach(1.5D, 4.0D).turning(14.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "block.wood.break", 1.0F, 0.5F);
            })
            .acting(tick -> {
                if (tick == 0) seize();
                if (tick == 5 && grip.victim() != null) moves().start(LIFT);
            });
        moves().add(LIFT).lasts(PULLING, SQUEEZING, 12).onCommand().turning(0.0F, 0.0F).acting(this::squeeze);
        moves().add(BELLOW).lasts(24, 10, 16).onCommand()
            .windingUp(tick -> {
                if (tick == 4) Blows.sound(this, "entity.goat.screaming.prepare_ram", 2.0F, 0.4F);
            })
            .hits(this::bellow);
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(26, 0, 0).onCommand().windingUp(tick -> {
            if (tick == 8 || tick == 15) Blows.sound(this, "block.wood.break", 1.2F, 0.5F);
            if (tick == 8) Blows.shards(this, BARK, new Vec3(getX(), getY(0.5D), getZ()), 16, 0.4D);
        });
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM, () -> onGround() && !isInWater() && !calls));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return super.checkSpawnRules(level, spawnType) && getY() >= level.getSeaLevel()
            && level instanceof ServerLevel actual && LevelCompat.isNight(actual)
            && getRandom().nextFloat() < NaturalSpawns.moonDarkness(actual, blockPosition()) + 0.01F;
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (grip.victim() != null && !moves().is(SEIZE) && !moves().is(LIFT)) grip.release();
        grip.tick();
        listen((ServerLevel) level());
    }

    // Fighting

    private Vec3 placeOfStomp() {
        return Reach.before(this, STOMP_PLACE);
    }

    private void stomp() {
        Vec3 place = placeOfStomp();
        Blows.sound(this, "entity.generic.explode", 0.6F, 1.2F);
        Blows.crack(this, place, STOMP_RADIUS);
        for (LivingEntity victim : Reach.near(this, place, STOMP_RADIUS)) {
            if (Blows.strike(this, victim, 1.25F)) Body.knock(victim, position(), 0.6D, 0.4D);
        }
    }

    private void seize() {
        Blows.sound(this, "entity.fishing_bobber.throw", 1.2F, 0.4F);
        LivingEntity target = getTarget();
        if (target == null || !Reach.isAhead(this, target, 50.0D) || !hasLineOfSight(target)
            || !Blows.strikeTarget(this, TENDRILS, 0.5F) || !target.isAlive() || !canLift(target)) return;
        target.stopRiding();
        grip.seize(target, HELD, LOOSENING);
    }

    private static boolean canLift(LivingEntity victim) {
        return victim.getBbWidth() <= 1.0F && victim.getBbHeight() <= 2.2F;
    }

    /** The tendrils draw the victim near, and then hold them up before the skull. */
    private Vec3 placeOfVictim() {
        boolean lifted = moves().is(LIFT);
        return position().add(Body.facing(this).scale(lifted ? 1.7D : 2.2D)).add(0.0D, lifted ? 1.4D : 0.5D, 0.0D);
    }

    private void squeeze(int tick) {
        LivingEntity victim = grip.victim();
        if (victim == null) {
            moves().stop();
        } else if (tick == SQUEEZING - 1) {
            grip.release();
            Blows.sound(this, "entity.player.attack.sweep", 1.0F, 0.5F);
            Body.knock(victim, position(), 0.9D, 0.4D);
        } else if (tick % 10 == 0) {
            Blows.sound(this, "block.wood.hit", 1.0F, 0.5F);
            Blows.strike(this, victim, 0.25F);
        }
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        float before = getHealth();
        boolean hurt = super.takeDamage(source, amount);
        if (hurt && grip.victim() != null) grip.hurt(before - getHealth());
        return hurt;
    }

    // The call

    /** At new moon it calls as soon as there is somebody to hear it. A resting one gets up first. */
    private void listen(ServerLevel level) {
        if (calls) {
            if (moves().current() != null) return;
            calls = false;
            silence = SILENCE + getRandom().nextInt(SILENCE / 2);
            moves().start(BELLOW);
        } else if (--silence <= 0) {
            silence = NEXT_TRY;
            calls = LevelCompat.isNight(level) && NaturalSpawns.moonDarkness(level, blockPosition()) > 0.99F
                && LevelCompat.canMobsGrief(level) && !animals(level).isEmpty();
        }
    }

    /** The ordinary animals of a farm nearby. Those that somebody has named, leashed or ridden are not among them. */
    private List<Animal> animals(ServerLevel level) {
        return level.getEntitiesOfClass(Animal.class, getBoundingBox().inflate(HEARING), animal -> animal.isAlive()
            && CorruptionRegistry.evilForm(animal.getType()) != null && !animal.hasCustomName() && !animal.isLeashed()
            && !animal.isVehicle() && !animal.isPassenger());
    }

    private void bellow() {
        ServerLevel level = (ServerLevel) level();
        Blows.sound(this, "entity.goat.screaming.ambient", 4.0F, 0.4F);
        Blows.sound(this, "entity.goat.screaming.long_jump", 4.0F, 0.5F);
        if (!LevelCompat.canMobsGrief(level)) return;
        animals(level).stream().limit(MOST_ANIMALS).forEach(animal -> corrupt(level, animal));
    }

    private void corrupt(ServerLevel level, Animal animal) {
        Mob evil = MobSpawnCompat.spawnInPlaceOf(level, animal, CorruptionRegistry.evilForm(animal.getType()));
        if (evil == null) return;
        evil.setPersistenceRequired();
        Blows.cloud(evil, ParticleTypes.LARGE_SMOKE, new Vec3(evil.getX(), evil.getY(0.5D), evil.getZ()), 16, 0.4D, 0.02D);
        animal.discard();
    }

    // Look and voice

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    /** It falls like a tree. */
    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (deathTime != THUD || level().isClientSide()) return;
        Blows.sound(this, "block.wood.break", 1.5F, 0.4F);
        Blows.shards(this, BARK, position().subtract(Body.facing(this).scale(1.2D)).add(0.0D, 0.4D, 0.0D), 40, 0.6D);
    }

    /** A dead tree makes no noise. */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return moves().is(RestGoal.REST) ? null : ModSounds.vanilla("entity.goat.screaming.ambient");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.vanilla("entity.goat.screaming.hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.vanilla("entity.goat.screaming.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return ModSounds.vanilla("block.wood.step");
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }

    /** Far too low for a goat. */
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.55F;
    }
}
