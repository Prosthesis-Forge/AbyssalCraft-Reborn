package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.DarknessWave;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimatableManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Sacthoth, the harbinger of doom. He fights with the Soul Reaper blade, and with the shadow from the second phase on. In
 * the last one he hides among false images of himself. He darkens the eyes of the players around and is weaker in the light.
 */
public final class SacthothBoss extends BossMob {

    public static final String BREATH = SacthothShadows.BREATH;
    static final String STUN = "misc.stun";
    private static final String STAGGER = "misc.stagger";
    private static final String DARKNESS = "misc.darkness";
    private static final String SNUFF = "misc.snuff";
    private static final String UNFOLD = "misc.unfold";
    private static final String SPLIT = "misc.split";

    /** Between two of these moves he makes a pause in which he only cuts. */
    private static final Set<String> HEAVY = Set.of(SacthothBlade.OVERHEAD, SacthothBlade.THRUST, SacthothShadows.AMBUSH,
        SacthothShadows.BREATH, SacthothShadows.HANDS, DARKNESS, SPLIT);
    private static final int PAUSE = 45;
    /** While he changes hardly anything hurts him, and while he is flat most of a blow meets the ground. */
    private static final Set<String> CHANGES = Set.of(UNFOLD, SPLIT, SacthothBlade.EMERGE, RestGoal.RISE);
    private static final float CHANGING = 0.1F;
    private static final float FLAT = 0.5F;
    /** So long after one parried blow the next one does not throw him off balance. */
    private static final int BALANCE = 100;

    private static final ResourceLocation WEAKNESS = ACRef.id("shadow_in_the_light");
    /** What he loses of his speed and of his blows in light of this strength. */
    private static final double LOSS = 1.0D / 6.0D;
    private static final int BRIGHT = 8;

    /** In ticks, from the beginning of the fight on. */
    private static final int FIRST_DARKNESS = 160;
    private static final int DARKNESS_PACE = 500;
    private static final int SNUFFING_PACE = 200;
    private static final int TORCHES = 4;
    private static final int TORCH_RANGE = 8;
    private static final float DISTRACTION = 20.0F;

    private static final int UNFOLDS = 30;
    private static final int SCATTERS = 35;

    /** How far players may go before he follows them, and how close to them he comes. */
    private static final double FARTHEST = 160.0D;
    private static final double FAR = 50.0D;
    private static final double FOLLOWED = 30.0D;
    /** How close somebody wakes him, and how long he waits for somebody before he rests. */
    private static final double WAKING = 24.0D;
    private static final int CALM = 300;
    private static final int SENSES = 10;

    private final SacthothBlade blade = new SacthothBlade(this, () -> strength(1.0F), this::loseBalance);
    private final SacthothShadows shadows = new SacthothShadows(this);
    private final SacthothImages images = new SacthothImages(this);
    /** The torches that he is putting out. */
    private final List<BlockPos> torches = new ArrayList<>();
    /** Where he appeared. He goes back there when nobody is left. */
    @Nullable
    private BlockPos home;
    private boolean lit;
    private boolean fighting;
    private int alone;
    private int nextHeavy;
    private int nextDarkness;
    private int nextSnuffing;
    private int balance;

    public SacthothBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.SACTHOTH);
        blade.learn(target -> !hasPlans(), this::mayDoMore);
        shadows.learn(target -> phase() >= 2 && !images.areThere() && mayDoMore(target));
        moves().add(DARKNESS).lasts(40, 2, 26).onCommand()
            .onStart(() -> nextDarkness = tickCount + DARKNESS_PACE)
            .windingUp(this::swell)
            .hits(() -> {
                Blows.sound(this, "entity.warden.sonic_boom", 3.0F, 0.4F);
                if (level() instanceof ServerLevel server) DarknessWave.release(server, position());
            });
        moves().add(SNUFF).lasts(24, 2, 12).onCommand()
            .breaksAt(DISTRACTION, () -> Blows.sound(this, "entity.phantom.flap", 1.0F, 1.2F))
            .onStart(() -> nextSnuffing = tickCount + SNUFFING_PACE)
            .windingUp(this::chokeTorches)
            .hits(this::snuffTorches)
            .onEnd(torches::clear);
        moves().add(UNFOLD).lasts(56, 0, 0).onCommand().windingUp(this::unfold);
        moves().add(SPLIT).lasts(36, 0, 0).onCommand()
            .onStart(() -> Blows.sound(this, "entity.illusioner.prepare_blindness", 2.5F, 0.4F));
        moves().add(STUN).lasts(0, 0, 74).onCommand().onStart(() -> Blows.sound(this, "entity.warden.attack_impact", 2.0F, 0.4F));
        moves().add(STAGGER).lasts(0, 0, 46).onCommand();
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(48, 0, 0).onCommand().windingUp(tick -> {
            if (tick == 0) Blows.sound(this, "block.sculk_catalyst.bloom", 2.0F, 0.3F);
            if (tick == 30) Blows.sound(this, "entity.phantom.flap", 2.0F, 0.4F);
        });
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM, this::onGround));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    /** What a move makes of the damage of a blow here. */
    float strength(float share) {
        return lit ? share * (float) (1.0D - LOSS) : share;
    }

    /** Whether he lies on the ground as a flat shadow. */
    public boolean isFlat(float partialTick) {
        return moves().is(RestGoal.REST) || moves().is(SPLIT) && moves().time(partialTick) >= SCATTERS - 1
            || blade.isSunk(partialTick) || shadows.isSunk(partialTick);
    }

    /** Whether he is about to do something that must not wait any longer. */
    private boolean hasPlans() {
        return !images.areThere() && (tickCount >= nextDarkness || phase() == 3 && images.mayAppear());
    }

    private boolean mayDoMore(LivingEntity target) {
        return tickCount >= nextHeavy && !hasPlans();
    }

    @Override
    protected void beginPhase(int phase) {
        moves().start(phase == 2 ? UNFOLD : SPLIT);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        regenerate(ACConfig.sacthothHealingPace, ACConfig.sacthothHealingAmount);
        if (home == null) home = blockPosition();
        blade.follow();
        images.tick();
        Move move = moves().current();
        if (move != null && HEAVY.contains(move.animation())) nextHeavy = tickCount + PAUSE;
        if (moves().is(SPLIT) && moves().time(0.0F) >= SCATTERS) images.scatter();
        if ((tickCount + getId()) % SENSES == 0) {
            feelLight();
            followDistantPlayer();
            goHome();
        }
        if (getTarget() == null) return;
        if (!fighting) {
            fighting = true;
            nextDarkness = tickCount + FIRST_DARKNESS;
        }
        if (moves().current() == null) decide();
    }

    /** Begins what does not depend on where the target stands. */
    private void decide() {
        if (images.areThere()) return;
        if (phase() == 3 && images.mayAppear()) moves().start(SPLIT);
        else if (tickCount >= nextDarkness) moves().start(DARKNESS);
        else if (lit && tickCount >= nextSnuffing && (tickCount + getId()) % SENSES == 0) lookForTorches();
    }

    // ---------------------------------------------------------------- light and darkness

    private void feelLight() {
        boolean now = level().getMaxLocalRawBrightness(blockPosition()) >= BRIGHT;
        if (now == lit) return;
        lit = now;
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), WEAKNESS, -LOSS, lit);
    }

    /** The heart of the darkness beats, faster and louder. */
    private void swell(int tick) {
        if (tick == 0) Blows.sound(this, "entity.warden.sonic_charge", 3.0F, 0.4F);
        if (tick % (tick < 20 ? 10 : 5) == 0) {
            Blows.sound(this, "entity.warden.heartbeat", 1.5F + tick * 0.08F, 0.5F + tick * 0.01F);
        }
        if (tick % 2 == 0) {
            Blows.cloud(this, ParticleTypes.REVERSE_PORTAL, position().add(0.0D, 2.4D, 0.0D), 6 + tick / 2, 1.5D, 0.1D);
        }
    }

    private void lookForTorches() {
        if (!(level() instanceof ServerLevel server) || !LevelCompat.canMobsGrief(server)) return;
        nextSnuffing = tickCount + SENSES * 2;
        torches.clear();
        BlockPos here = blockPosition();
        BlockPos.betweenClosedStream(here.offset(-TORCH_RANGE, -2, -TORCH_RANGE), here.offset(TORCH_RANGE, 5, TORCH_RANGE))
            .filter(this::isTorch).limit(TORCHES).forEach(pos -> torches.add(pos.immutable()));
        if (!torches.isEmpty()) moves().start(SNUFF);
    }

    private boolean isTorch(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return state.getBlock() instanceof TorchBlock && !(state.getBlock() instanceof RedstoneTorchBlock);
    }

    /** The flames go down and smoke, so that one sees which ones he means. */
    private void chokeTorches(int tick) {
        if (tick == 2) Blows.sound(this, "entity.evoker.prepare_attack", 1.0F, 0.5F);
        if (tick % 4 != 0) return;
        for (BlockPos torch : torches) {
            Blows.cloud(this, ParticleTypes.LARGE_SMOKE, Vec3.atCenterOf(torch), 2 + tick / 6, 0.1D, 0.02D);
        }
    }

    private void snuffTorches() {
        if (torches.isEmpty() || !(level() instanceof ServerLevel server) || !LevelCompat.canMobsGrief(server)) return;
        Blows.sound(this, "block.fire.extinguish", 1.5F, 0.6F);
        for (BlockPos torch : torches) if (isTorch(torch)) server.destroyBlock(torch, true, this);
    }

    // ---------------------------------------------------------------- the turns of the fight

    /** He wraps himself up and tears open. That pushes everybody away but does not hurt. */
    private void unfold(int tick) {
        if (tick < UNFOLDS && tick % 6 == 0) Blows.sound(this, "entity.warden.heartbeat", 2.0F, 0.5F + tick * 0.02F);
        if (tick != UNFOLDS) return;
        Blows.sound(this, "entity.warden.roar", 2.5F, 0.6F);
        Blows.cloud(this, ParticleTypes.LARGE_SMOKE, position().add(0.0D, 2.0D, 0.0D), 50, 1.2D, 0.12D);
        for (LivingEntity foe : Reach.around(this, 5.0D)) Body.knock(foe, position(), 1.0D, 0.3D);
    }

    /** Somebody has thrown the blade back with a shield. */
    private void loseBalance() {
        if (tickCount < balance) return;
        balance = tickCount + BALANCE;
        moves().start(STAGGER);
    }

    @Override
    protected boolean takeBlow(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_WALL)) {
            findWayOut();
            return false;
        }
        if (SacthothBlade.isEvaded(source)) {
            if (!level().isClientSide()) blade.evade(source);
            return false;
        }
        Move move = moves().current();
        float share = move != null && CHANGES.contains(move.animation()) ? CHANGING : isFlat(0.0F) ? FLAT : 1.0F;
        boolean hurt = super.takeBlow(source, amount * share);
        if (hurt && share == 1.0F && source.getEntity() != null) images.countBlow();
        return hurt;
    }

    @Override
    public void afterBlow(Entity target) {
        if (target instanceof LivingEntity living) living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    // ---------------------------------------------------------------- where he goes

    @Override
    public boolean onClimbable() {
        return horizontalCollision;
    }

    /** Whoever runs away finds him before them, but not close. */
    private void followDistantPlayer() {
        if (moves().current() != null) return;
        Player player = level().getNearestPlayer(this, FARTHEST);
        if (player == null || player.isCreative() || player.isSpectator() || distanceTo(player) < FAR) return;
        Vec3 way = position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
        teleport(player.position().add(way.lengthSqr() < 1.0D ? Vec3.ZERO : way.normalize().scale(FOLLOWED)));
    }

    /** When nobody has been near for a while, he goes back to where he appeared. There he lies down. */
    private void goHome() {
        boolean left = getTarget() == null && level().players().stream()
            .noneMatch(player -> canAttack(player) && player.distanceToSqr(this) < FAR * FAR);
        alone = left ? alone + SENSES : 0;
        if (alone < CALM - SENSES * 2) return;
        fighting = false;
        Vec3 place = Vec3.atBottomCenterOf(home);
        if (alone < CALM && position().distanceTo(place) > 4.0D) teleport(place);
    }

    private void findWayOut() {
        for (double range = 2.0D; range <= 32.0D; range *= 1.3D) {
            if (teleport(position().add((getRandom().nextDouble() - 0.5D) * 2.0D * range, getRandom().nextDouble() * range,
                (getRandom().nextDouble() - 0.5D) * 2.0D * range))) return;
        }
    }

    private boolean teleport(Vec3 place) {
        Vec3 old = position();
        if (!EntityCompat.blink(this, place.x, place.y, place.z)) return false;
        level().playSound(null, old.x, old.y, old.z, SoundEvents.ENDERMAN_TELEPORT, getSoundSource(), 1.0F, 1.0F);
        playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        return true;
    }

    // ---------------------------------------------------------------- coming and dying

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        moves().start(RestGoal.RISE);
    }

    /** His mantle comes apart into the smaller shadows, his robe into the larger ones, and the beast remains. */
    @Override
    protected void tickACDeath(int deathTick) {
        if (!(level() instanceof ServerLevel server)) return;
        if (deathTick == 98 || deathTick == 158) Blows.sound(this, "entity.phantom.flap", 2.0F, 0.4F);
        if (deathTick >= 100 && deathTick <= 110) letGo(server, CommonEntities.SHADOW_CREATURE.get(), deathTick);
        if (deathTick >= 160 && deathTick <= 165) letGo(server, CommonEntities.SHADOW_MONSTER.get(), deathTick);
        if (deathTick == 192) Blows.sound(this, "block.anvil.land", 1.5F, 0.5F);
        if (deathTick == 200) letGo(server, CommonEntities.SHADOW_BEAST.get(), deathTick);
    }

    /** Lets a shadow go on the side of the body where the mantle has just come off. */
    private void letGo(ServerLevel level, EntityType<? extends Mob> type, int deathTick) {
        Mob shadow = MobSpawnCompat.create(type, level);
        if (shadow == null) return;
        Vec3 aside = Body.facing(this).yRot((float) Math.toRadians(deathTick % 2 == 0 ? 90.0D : -90.0D)).scale(1.4D);
        Vec3 place = Reach.onGround(level, position().add(aside));
        if (!SacthothBlade.hasRoom(shadow, place)) place = position();
        shadow.absMoveTo(place.x, place.y, place.z, getYRot(), getXRot());
        MobSpawnCompat.finalizeSpawn(level, shadow, MobSpawnType.SPAWNER);
        level.addFreshEntity(shadow);
        Blows.cloud(this, ParticleTypes.LARGE_SMOKE, place.add(0.0D, 1.0D, 0.0D), 10, 0.4D, 0.04D);
    }

    // ---------------------------------------------------------------- data, sounds and animations

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putPos("Home", home);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        home = in.getPos("Home");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    /** The steps of the true one can be heard. */
    @Override
    protected void playStepSound(BlockPos pos, BlockState ground) {
        Blows.sound(this, "entity.warden.step", 0.7F, 1.3F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("sacthoth.death");
    }
}
