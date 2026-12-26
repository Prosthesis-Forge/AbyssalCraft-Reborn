package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.creature.projectile.GateShard;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import javax.annotation.Nullable;
import java.util.List;

/**
 * J'zahar, the Gatekeeper of the Abyss. First he fights like the scholar that he was, with his staff; then he lets go of it
 * and opens the Necronomicon; and at last his robe tears, and what comes out is the gate that he guards. How he fights is
 * in {@link JzaharFight}, {@link JzaharSpells} and {@link JzaharStaff}.
 */
public final class JzaharBoss extends BossMob {

    public static final String PHASE_TWO = "misc.phase_two";
    public static final String PHASE_THREE = "misc.phase_three";

    /** Whether the sigil around him turns away every blow. */
    private static final EntityDataAccessor<Boolean> SIGIL =
        SynchedEntityData.defineId(JzaharBoss.class, EntityDataSerializers.BOOLEAN);
    /** The last sweep of his free staff, see {@link JzaharStaff}. */
    private static final EntityDataAccessor<Integer> SWEEP =
        SynchedEntityData.defineId(JzaharBoss.class, EntityDataSerializers.INT);

    private static final TagKey<EntityType<?>> RIVALS = CreatureKinds.tag("rivals_of_jzahar");
    private static final int SIGN = 0x9A5CF0;
    private static final double REACH = 64.0D;

    /** So many ticks after a blow the sigil protects him. */
    private static final int PROTECTED = 20;
    /** A move after which he recovers for at least so many ticks leaves him without the sigil. */
    private static final int OPENING = 22;
    /** The pause between two heavy moves, and that in the last phase. */
    private static final int REST = 30;
    private static final int LAST_REST = 16;

    /** How much larger his true form is. */
    public static final float GROWTH = 1.33F;
    private static final EntityDimensions TRUE_SIZE = EntityDimensions.scalable(2.0F, 7.6F);

    private static final double WAKING = 12.0D;
    private static final int CALM = 60;

    /** The tick of his death in which light begins to break out of him. */
    public static final int DEATH_COLLAPSE = 200;
    private static final int DEATH_BLAST = 390;
    /** How far from his skin the last blast reaches. */
    private static final double DEATH_REACH = 3.0D;

    private final Omens omens = new Omens(this, SIGN);
    private final JzaharFight fight = new JzaharFight(this, omens);
    private final JzaharSpells spells = new JzaharSpells(this, omens);
    private final JzaharStaff staff = new JzaharStaff(this);
    private int invulnerable;
    private int silence;
    private int restedAt;
    private boolean grown;
    /** Where he sits when nobody disturbs him. */
    @Nullable
    private BlockPos home;
    @Nullable
    private Omen grave;

    public JzaharBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.JZAHAR);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(SIGIL, false);
        data.define(SWEEP, 0);
    }

    @Override
    protected void registerAttack() {
        Fighting.stand(this, goalSelector);
        goalSelector.addGoal(2, new JzaharPaceGoal(this));
        goalSelector.addGoal(3, new RestGoal<>(this, WAKING, CALM, this::isHome));
        goalSelector.addGoal(4, new JzaharHomeGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    /** He gets up when somebody calls him. */
    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        moves().start(RestGoal.RISE);
    }

    @Override
    public void tick() {
        super.tick();
        boolean grows = phase() == 3 && !(moves().is(PHASE_THREE) && moves().time(0.0F) < JzaharFight.TEARING);
        if (grows != grown) {
            grown = grows;
            refreshDimensions();
        }
        if (isAlive() && isStaffFree()) staff.tick();
    }

    @Override
    @Nullable
    protected EntityDimensions bodySize() {
        return grown ? TRUE_SIZE : null;
    }

    @Override
    protected void beginPhase(int phase) {
        moves().start(phase == 2 ? PHASE_TWO : PHASE_THREE);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        regenerate(ACConfig.jzaharHealingPace, ACConfig.jzaharHealingAmount);
        if (home == null && onGround()) home = blockPosition();
        if (invulnerable > 0) invulnerable--;
        if (silence > 0) silence--;
        if (tickCount % 20 == 0) {
            banishRivals();
            talkToCreativePlayer();
        }
        fight.tick();
        // In the last phase the spells come half as often again.
        spells.tick(strength() * (phase() == 3 && tickCount % 2 == 0 ? 2 : 1));
        entityData.set(SIGIL, isProtected());
    }

    /** In hardcore mode the spells come twice as often and hurt twice as much. */
    static int strength() {
        return ACConfig.hardcoreMode.get() ? 2 : 1;
    }

    /** Turns to the target, by so many degrees at most. */
    void aim(float degrees) {
        if (getTarget() != null) Body.turn(this, getTarget(), degrees);
    }

    /** Whether he can make a heavy move again. */
    boolean isRested() {
        return tickCount >= restedAt;
    }

    /** He has made a heavy move. */
    void tire() {
        restedAt = tickCount + (phase() == 3 ? LAST_REST : REST);
    }

    /** Somebody has broken his spell or his grip. */
    void stagger() {
        Blows.sound(this, "block.beacon.deactivate", 3.0F, 1.4F);
        Blows.sound(this, "entity.elder_guardian.hurt", 3.0F, 0.6F);
        moves().start(JzaharFight.STUNNED);
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == Breath.EVENT) Breath.blow(this, 1.5D, ParticleTypes.POOF, 300, 0.2D, 0.3D, 1.7D);
        else super.handleEntityEvent(event);
    }

    // The staff

    /** Whether the staff goes around him by itself. */
    public boolean isStaffFree() {
        return phase() == 2 && !(moves().is(PHASE_TWO) && moves().time(0.0F) < JzaharFight.LETTING_GO);
    }

    boolean canSweep() {
        return !moves().is(PHASE_TWO) && !moves().is(JzaharFight.STUNNED) && !spells.isStamping();
    }

    boolean isSweeping() {
        return isStaffFree() && staff.lying(0.0F) > 0.0F;
    }

    int sweep() {
        return entityData.get(SWEEP);
    }

    void showSweep(int sweep) {
        entityData.set(SWEEP, sweep);
    }

    /** Where the free staff is, in degrees like those of his body. */
    public float staffAngle(float partialTick) {
        return staff.angle(partialTick);
    }

    /** How far the free staff lies down, from 0 to 1. */
    public float staffLying(float partialTick) {
        return staff.lying(partialTick);
    }

    // His seat

    @Nullable
    BlockPos home() {
        return home;
    }

    boolean isHome() {
        return home != null && home.distToCenterSqr(getX(), home.getY() + 0.5D, getZ()) < 2.25D
            && Math.abs(getY() - home.getY()) < 2.0D;
    }

    // Words

    /** Other bosses are not allowed near J'zahar. Of two gatekeepers only the older one stays. */
    private void banishRivals() {
        for (Mob rival : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(REACH), this::isRival)) {
            say(Component.translatable("message.abyssalcraft.jzahar.banish", rival.getDisplayName()));
            ((ServerLevel) level()).sendParticles(ParticleTypes.EXPLOSION_EMITTER, rival.getX(), rival.getY(0.5D), rival.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
            rival.discard();
        }
    }

    private boolean isRival(Mob mob) {
        return mob != this && mob.isAlive() && EntityTypeCompat.is(mob.getType(), RIVALS)
            && !(mob instanceof JzaharBoss other && other.tickCount > tickCount);
    }

    private void talkToCreativePlayer() {
        if (silence > 0 || !ACConfig.showBossDialogs.get() || !ACConfig.jzaharBreaksFourthWall.get()) return;
        Player player = level().getNearestPlayer(this, 5.0D);
        if (player == null || !player.isCreative()) return;
        silence = 1200;
        player.sendSystemMessage(speech(Component.translatable("message.abyssalcraft.jzahar.creative.1", player.getName())));
        player.sendSystemMessage(speech(Component.translatable("message.abyssalcraft.jzahar.creative.2")));
    }

    // Damage

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    protected float heaviestBlow() {
        return 20.0F;
    }

    @Override
    protected boolean takeBlow(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.LAVA) || source.is(DamageTypes.EXPLOSION)
                || source.is(DamageTypes.PLAYER_EXPLOSION) || source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.INDIRECT_MAGIC)) return false;
        if (source.is(DamageTypeTags.IS_FALL)) return false;
        // His own shard goes through his sigil.
        if (isProtected() && !(source.getDirectEntity() instanceof GateShard && !isChanging())) {
            if (source.getEntity() != null) Blows.sound(this, "block.amethyst_block.hit", 2.0F, 0.6F);
            return false;
        }
        float before = getHealth();
        if (!super.takeBlow(source, amount)) return false;
        if (!isOpen()) invulnerable = PROTECTED;
        fight.hurt(before - getHealth());
        return true;
    }

    private boolean isProtected() {
        return isChanging() || invulnerable > 0 && !isOpen();
    }

    private boolean isChanging() {
        return moves().is(PHASE_TWO) || moves().is(PHASE_THREE);
    }

    /** While he recovers from a heavy move, is stunned or chants a great spell, nothing protects him. */
    private boolean isOpen() {
        Move move = moves().current();
        return move != null && (moves().is(JzaharFight.STUNNED) || spells.isChanting()
            || moves().phase() == Moves.Phase.RECOVERING && move.length() - move.windUp() - move.active() >= OPENING);
    }

    /** Whether one can see the sigil that turns away every blow. */
    public boolean hasSigil() {
        return entityData.get(SIGIL);
    }

    // Death

    @Override
    protected void tickACDeath(int deathTick) {
        if (!(level() instanceof ServerLevel server)) return;
        fallApart(deathTick);
        if (deathTick >= DEATH_COLLAPSE && deathTick < DEATH_BLAST && (grave == null || grave.isRemoved())) {
            grave = Omen.mark(server, position(), deathRadius(), DEATH_BLAST - deathTick, SIGN);
        }
        if (deathTick == DEATH_COLLAPSE + 10) playSound(ModSounds.event("jzahar.charge"), 1.0F, 1.0F);
        if (deathTick > DEATH_COLLAPSE && deathTick < getACDeathDuration()) {
            double speed = 0.05D + (deathTick - DEATH_COLLAPSE) * 0.0001D;
            for (Entity entity : server.getEntities(this, getBoundingBox().inflate(32.0D))) {
                Vec3 pull = position().subtract(entity.position()).normalize()
                    .scale(speed * Math.max(0.0D, (32.0D - entity.distanceTo(this)) / 32.0D));
                entity.push(pull.x, pull.y, pull.z);
            }
        }
        if (deathTick == DEATH_BLAST) finishGatekeeperDeath(server);
    }

    /** First the gate breaks, if he has become one, then the scholar falls to dust, and at last the eye closes over him. */
    private void fallApart(int deathTick) {
        Vec3 middle = position().add(0.0D, 3.0D, 0.0D);
        if (phase() == 3 && (deathTick == 40 || deathTick == 76 || deathTick == 112)) {
            Blows.sound(this, "entity.wither.break_block", 2.0F, 0.6F);
            Blows.shards(this, "minecraft:polished_blackstone", middle, 40, 1.0D);
        }
        if (deathTick == 150) Blows.sound(this, "block.end_portal.spawn", 3.0F, 0.6F);
        if (deathTick == 216) {
            Blows.sound(this, "entity.elder_guardian.death", 3.0F, 0.5F);
            Blows.shards(this, "minecraft:soul_sand", position().add(0.0D, 1.2D, 0.0D), 60, 0.7D);
        }
        if (deathTick == 332) Blows.sound(this, "block.beacon.deactivate", 4.0F, 0.5F);
    }

    private void finishGatekeeperDeath(ServerLevel server) {
        if (LevelCompat.canMobsGrief(server)) {
            for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-9, -9, -9), blockPosition().offset(9, 9, 9))) {
                var state = server.getBlockState(pos);
                if (!state.isAir() && !state.hasBlockEntity() && state.getBlock().getExplosionResistance() < 600000.0F) {
                    server.destroyBlock(pos, false, this, 512);
                }
            }
        }
        for (Entity entity : server.getEntities(this, getBoundingBox().inflate(DEATH_REACH, 1.0D, DEATH_REACH), this::isInBlast)) {
            if (entity instanceof ServerPlayer player) {
                player.setHealth(1.0F);
                addDeathEffects(player);
                DimensionTeleport.teleport(player, ACDimensions.DARK_REALM);
            } else if (entity instanceof LivingEntity || entity instanceof ItemEntity) {
                entity.discard();
            }
        }
    }

    private double deathRadius() {
        return getBbWidth() * 0.5D + DEATH_REACH;
    }

    /** The blast reaches just as far as the sign on the ground. */
    private boolean isInBlast(Entity entity) {
        return entity.position().subtract(position()).horizontalDistance() - entity.getBbWidth() * 0.5D <= deathRadius();
    }

    private static void addDeathEffects(ServerPlayer player) {
        for (var effect : List.of(MobEffects.BLINDNESS, MobEffects.NIGHT_VISION, MobEffects.CONFUSION, MobEffects.MOVEMENT_SLOWDOWN,
                MobEffects.DIG_SLOWDOWN, MobEffects.WEAKNESS, MobEffects.HUNGER, MobEffects.POISON)) {
            player.addEffect(new MobEffectInstance(effect, 2400, 5));
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 255));
    }

    // Data

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        spells.save(out);
        out.putInt("Invulnerable", invulnerable);
        out.putInt("Silence", silence);
        out.putPos("Home", home);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        spells.load(in);
        invulnerable = Math.min(in.getInt("Invulnerable"), PROTECTED);
        silence = in.getInt("Silence");
        home = in.getPos("Home");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("jzahar.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("jzahar.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("jzahar.death");
    }
}
