package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Hunting;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import com.shinoow.abyssalcraft.platform.world.ItemParticleCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * Cha'garoth, who has grown into the wall of his pit and never leaves it. Each of his three heads can be broken for a
 * while, the tentacles in his wall can be hit after they have struck, and in the last phase his heart lies bare now and
 * then. What he does is in {@link ChagarothFight}.
 */
public final class ChagarothBoss extends BossMob implements EntityPartCompat.Parent {

    private static final EntityDataAccessor<Integer> BROKEN = SynchedEntityData.defineId(ChagarothBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LASHING = SynchedEntityData.defineId(ChagarothBoss.class, EntityDataSerializers.INT);

    /** A player who comes this close wakes him, and after so many ticks without anybody to fight he sleeps. */
    private static final double WAKING = 20.0D;
    private static final int CALM = 300;
    /** What a blow into his bare heart does more. */
    private static final float INTO_THE_HEART = 1.75F;
    /** What he feels while he changes. */
    private static final float WHILE_CHANGING = 0.1F;

    /** He turns his wall only for somebody who stands so many degrees beside its middle, and then slowly. */
    private static final float BESIDE = 25.0F;
    private static final float TURNED = 4.0F;
    private static final float TURNING = 1.2F;
    private static final float TURNING_ROUND = 2.5F;
    /** How far the heads turn away from the middle of his body. */
    private static final float NECK = 75.0F;

    /** The ticks in which a head rises that has hung down. */
    private static final int MENDING = 30;
    /** The model takes up so much space to each side of him, and above and below his feet. */
    private static final double WALL = 5.0D;
    private static final double CREST = 7.0D;
    private static final double FOOT = 2.0D;

    private final ChagarothFight fight;
    private final EntityPartCompat.Part<?>[] parts;
    private final EntityPartCompat.Part<?> heart;
    private final Vec3[] headPlaces = new Vec3[ChagarothHead.values().length];
    private boolean turning;
    private boolean intoHeart;

    // What only a client needs.
    private int brokenBefore;
    private final int[] mending = new int[headPlaces.length];
    private final int[] changes = new int[headPlaces.length];
    private float attention = 1.0F;
    private float attentionBefore = 1.0F;

    public ChagarothBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.CHAGAROTH);
        fight = new ChagarothFight(this);
        parts = new EntityPartCompat.Part<?>[headPlaces.length + 3];
        for (ChagarothHead head : ChagarothHead.values()) {
            parts[head.ordinal()] = new EntityPartCompat.Part<>(this, head.id() + "_head", head.width, head.height);
        }
        heart = parts[headPlaces.length] = new EntityPartCompat.Part<>(this, "heart", 1.3F, 1.4F);
        parts[headPlaces.length + 1] = new EntityPartCompat.Part<>(this, "right_wall", 2.4F, 3.0F);
        parts[headPlaces.length + 2] = new EntityPartCompat.Part<>(this, "left_wall", 2.4F, 3.0F);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(BROKEN, 0);
        data.define(LASHING, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new RestGoal<>(this, WAKING, CALM, () -> true));
        Fighting.stand(this, goalSelector);
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        registerPrey();
    }

    /** Nobody but the carriers of the dread plague is safe from Cha'garoth. */
    @Override
    protected void registerPrey() {
        super.registerPrey();
        Hunting.hunt(this, 10, other -> !EffectHooks.isDreadCarrier(other));
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        moves().start(RestGoal.RISE);
    }

    /** His body and his wall are one, and turn only when he wants to. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                yBodyRot = getYRot();
                yHeadRot = Mth.rotateIfNecessary(yHeadRot, yBodyRot, NECK);
            }
        };
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        setDeltaMovement(0.0D, Math.min(0.0D, getDeltaMovement().y), 0.0D);
        setSprinting(false);
        regenerate(ACConfig.chagarothHealingPace, ACConfig.chagarothHealingAmount);
        fight.tick();
    }

    @Override
    protected void beginPhase(int phase) {
        fight.beginPhase(phase);
    }

    @Override
    protected void tickACDeath(int deathTick) {
        fight.die(deathTick);
    }

    /** Turns body and wall a bit towards somebody. */
    void turnTo(Entity target) {
        float wanted = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        float off = Mth.wrapDegrees(wanted - getYRot());
        turning = Math.abs(off) > (turning ? TURNED : BESIDE);
        if (!turning) return;
        float most = Math.abs(off) > 90.0F ? TURNING_ROUND : TURNING;
        setYRot(getYRot() + Mth.clamp(off, -most, most));
    }

    // Damage

    @Override
    protected boolean takeBlow(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity offender) fight.notice(offender);
        boolean changing = moves().is(ChagarothFight.SECOND) || moves().is(ChagarothFight.THIRD);
        return super.takeBlow(source, changing ? amount * WHILE_CHANGING : amount);
    }

    @Override
    protected float heaviestBlow() {
        return intoHeart ? super.heaviestBlow() * INTO_THE_HEART : super.heaviestBlow();
    }

    @Override
    public boolean hurtPart(EntityPartCompat.Part<?> part, DamageSource source, float amount) {
        float before = getHealth();
        intoHeart = part == heart && isHeartBare();
        boolean hurt = takeDamage(source, intoHeart ? amount * INTO_THE_HEART : amount);
        if (hurt && intoHeart) fight.bleedHeart(part.position().add(0.0D, 0.7D, 0.0D));
        intoHeart = false;
        for (ChagarothHead head : ChagarothHead.values()) {
            if (hurt && parts[head.ordinal()] == part) fight.wound(head, before - getHealth());
        }
        return hurt;
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public EntityPartCompat.Part<?>[] getParts() {
        return parts;
    }

    @Override
    public void afterBlow(Entity target) {
        Infection.dread(target);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    // Places

    @Override
    public void aiStep() {
        super.aiStep();
        for (ChagarothHead head : ChagarothHead.values()) {
            Vec3 goal = fight.placeOf(head);
            Vec3 before = headPlaces[head.ordinal()];
            Vec3 now = before == null ? goal : before.lerp(goal, 0.3D);
            headPlaces[head.ordinal()] = now;
            put(parts[head.ordinal()], place(now).subtract(0.0D, head.height * 0.5D, 0.0D));
        }
        put(heart, place(new Vec3(0.0D, 4.0D, isHeartBare() ? 13.0D : 0.0D)));
        put(parts[headPlaces.length + 1], place(new Vec3(-32.0D, -4.0D, -20.0D)));
        put(parts[headPlaces.length + 2], place(new Vec3(32.0D, -4.0D, -20.0D)));
    }

    private void put(EntityPartCompat.Part<?> part, Vec3 place) {
        part.setPos(place);
        part.setYRot(getYRot());
    }

    /** A place on his body. It is given in pixels of the model: to his left, up, and before him. */
    Vec3 place(Vec3 onModel) {
        double angle = yBodyRot * Mth.DEG_TO_RAD;
        double left = onModel.x / 16.0D;
        double ahead = onModel.z / 16.0D;
        return new Vec3(getX() + Math.cos(angle) * left - Math.sin(angle) * ahead, getY() + onModel.y / 16.0D,
            getZ() + Math.sin(angle) * left + Math.cos(angle) * ahead);
    }

    /** Where the middle of a head is. */
    Vec3 headPlace(ChagarothHead head) {
        Vec3 place = headPlaces[head.ordinal()];
        return place(place == null ? fight.placeOf(head) : place);
    }

    @Override
    public AABB drawnBox() {
        return new AABB(getX() - WALL, getY() - FOOT, getZ() - WALL, getX() + WALL, getY() + CREST, getZ() + WALL);
    }

    // What everybody can see

    public boolean isBroken(ChagarothHead head) {
        return (entityData.get(BROKEN) & head.bit()) != 0;
    }

    void setBroken(ChagarothHead head, boolean broken) {
        int others = entityData.get(BROKEN) & ~head.bit();
        entityData.set(BROKEN, broken ? others | head.bit() : others);
    }

    /** Whether one of the eight tentacles in his wall, counted from 0, is out to strike somebody. */
    public boolean isLashing(int tentacle) {
        return (entityData.get(LASHING) & 1 << tentacle) != 0;
    }

    void setLashing(int tentacles) {
        entityData.set(LASHING, tentacles);
    }

    /** Whether his chest is open, so that one gets at the heart. */
    public boolean isHeartBare() {
        return (moves().is(ChagarothFight.BARE) || moves().is(ChagarothFight.THIRD)) && moves().phase() == Moves.Phase.ACTING;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        attentionBefore = attention;
        attention = Mth.clamp(attention + (fight.isAttentive() ? 0.1F : -0.1F), 0.0F, 1.0F);
        int broken = entityData.get(BROKEN);
        for (ChagarothHead head : ChagarothHead.values()) {
            int index = head.ordinal();
            if (mending[index] > 0) mending[index]--;
            if (((broken ^ brokenBefore) & head.bit()) == 0) continue;
            changes[index]++;
            mending[index] = isBroken(head) ? 0 : MENDING;
        }
        brokenBefore = broken;
        if (moves().is(ChagarothFight.BREATH) && moves().phase() == Moves.Phase.ACTING && ACConfig.particleEntity.get()) showBreath();
    }

    /** How much the heads turn to whom he looks at, from 0 to 1. Only a client knows. */
    public float attention(float partialTick) {
        return Mth.lerp(partialTick, attentionBefore, attention);
    }

    /** Blows crumbs and flames out of the mouth of the middle head, in the direction in which it breathes now. */
    private void showBreath() {
        Vec3 way = Vec3.directionFromRotation(14.0F, yHeadRot + ChagarothFight.sweep(moves().time(0.0F)));
        Vec3 mouth = place(new Vec3(0.0D, 22.0D, 0.0D)).add(way.multiply(1.0D, 0.0D, 1.0D).normalize().scale(2.7D));
        for (int index = 0; index < 26; index++) {
            boolean flame = index % 5 == 0;
            ParticleOptions particle = flame ? ParticleTypes.FLAME : crumbs(index % 2 == 0 ? "dread_fragment" : "dreaded_shard_of_abyssalnite");
            Vec3 speed = way.add(random.nextGaussian() * 0.15D, random.nextGaussian() * 0.09D, random.nextGaussian() * 0.15D)
                .scale(flame ? 0.35D : 0.35D + random.nextDouble() * 0.55D);
            level().addParticle(particle, mouth.x + random.nextGaussian() * 0.2D, mouth.y + random.nextGaussian() * 0.2D,
                mouth.z + random.nextGaussian() * 0.2D, speed.x, speed.y, speed.z);
        }
    }

    private static ParticleOptions crumbs(String item) {
        return ItemParticleCompat.crumbs(new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id(item))));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
        for (ChagarothHead head : ChagarothHead.values()) {
            CreatureAnimations.over(this, controllers, head.id() + "_neck", () -> hanging(head));
        }
    }

    /** What a broken head does whatever the others are doing, or null for a head that is whole. */
    private CreatureAnimations.Cue hanging(ChagarothHead head) {
        if (isDeadOrDying()) return null;
        int change = changes[head.ordinal()];
        if (isBroken(head)) return new CreatureAnimations.Cue("broken." + head.id(), true, change);
        return mending[head.ordinal()] == 0 ? null : new CreatureAnimations.Cue("mending." + head.id(), false, change);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        fight.save(out);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        fight.load(in);
    }

    /** Lets shreds of his flesh fly from a place. */
    void shred(Vec3 place, int count, double size) {
        Blows.shards(this, "minecraft:nether_wart_block", place, count, size);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return moves().is(RestGoal.REST) ? null : ModSounds.event("dreadguard.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadguard.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadguard.death");
    }
}
