package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.misc.BlackHole;
import com.shinoow.abyssalcraft.content.creature.misc.Implosion;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.WitherSkullCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** J'zahar, the Gatekeeper of the Abyss, who fights with four spells besides fists and skulls. */
public final class JzaharBoss extends BossMob implements RangedAttackMob {

    private enum Spell {

        SHOUT("shout", "Uftoin...", 400),
        EARTHQUAKE("earthquake", "Shugnah throd!", 1000),
        IMPLOSION("implosion", "Nilgh'ri mtli!", 1200),
        BLACK_HOLE("black_hole", "Ph'nilgh'ri n'ghft!", 1600);

        private static final Spell[] ALL = values();

        private final String sound;
        private final String chant;
        private final int cooldown;

        Spell(String sound, String chant, int cooldown) {
            this.sound = sound;
            this.chant = chant;
            this.cooldown = cooldown;
        }
    }

    private static final TagKey<EntityType<?>> RIVALS = CreatureKinds.tag("rivals_of_jzahar");
    /** The pause between two spells. */
    private static final int PAUSE = 100;
    /** The earth quakes until so many ticks are left of the cooldown. */
    private static final int END_OF_QUAKE = 600;
    private static final int CHARGE = 30;
    private static final double REACH = 64.0D;
    private static final int DEATH_COLLAPSE = 400;
    private static final int DEATH_BLAST = 790;

    private final int[] cooldowns = new int[Spell.ALL.length];
    private int pause;
    /** The ticks until the shout breaks loose, or 0. */
    private int charge;
    private int invulnerable;
    private int silence;

    public JzaharBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.JZAHAR);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1.1D, 40, 20.0F) {
            @Override
            public boolean canUse() {
                return keepsDistance() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return keepsDistance() && super.canContinueToUse();
            }
        });
    }

    /** Whether the target is too far away or too high for the fists. */
    private boolean keepsDistance() {
        LivingEntity target = getTarget();
        return target != null && (distanceToSqr(target) > 28.0D || !target.onGround() || target.getY() > getY() + 4.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        regenerate(ACConfig.jzaharHealingPace, ACConfig.jzaharHealingAmount);
        if (invulnerable > 0) invulnerable--;
        if (silence > 0) silence--;
        if (tickCount % 20 == 0) {
            banishRivals();
            talkToCreativePlayer();
        }
        int step = strength();
        for (int spell = 0; spell < cooldowns.length; spell++) cooldowns[spell] = Math.max(0, cooldowns[spell] - step);
        pause = Math.max(0, pause - step);
        if (cooldowns[Spell.EARTHQUAKE.ordinal()] > END_OF_QUAKE) quake();
        if (charge > 0) {
            charge = Math.max(0, charge - step);
            if (charge == 0) shout();
        }
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) castSpell(target);
    }

    /** In hardcore mode the spells come twice as often and hurt twice as much. */
    private static int strength() {
        return ACConfig.hardcoreMode.get() ? 2 : 1;
    }

    // Spells

    private void castSpell(LivingEntity target) {
        if (isReady(Spell.SHOUT) && distanceToSqr(target) <= 9216.0D && getRandom().nextInt(20) == 0) {
            begin(Spell.SHOUT);
            charge = CHARGE;
        }
        if (isReady(Spell.EARTHQUAKE) && target.onGround() && getRandom().nextInt(400 / strength()) == 0) begin(Spell.EARTHQUAKE);
        if (isReady(Spell.IMPLOSION)) {
            begin(Spell.IMPLOSION);
            Implosion implosion = MobSpawnCompat.create(MiscEntities.IMPLOSION.get(), level());
            implosion.setOwner(this);
            conjure(implosion, target, 0);
        }
        if (isReady(Spell.BLACK_HOLE) && !ACConfig.no_black_holes.get() && getRandom().nextInt(800) == 0) {
            begin(Spell.BLACK_HOLE);
            BlackHole hole = MobSpawnCompat.create(MiscEntities.BLACK_HOLE.get(), level());
            hole.setOwner(this);
            conjure(hole, target, 5);
        }
    }

    private boolean isReady(Spell spell) {
        return pause == 0 && cooldowns[spell.ordinal()] == 0;
    }

    private void begin(Spell spell) {
        cooldowns[spell.ordinal()] = spell.cooldown;
        pause = PAUSE;
        swing(InteractionHand.MAIN_HAND);
        playSound(ModSounds.event("jzahar." + spell.sound), 5.0F, 1.0F);
        say(Component.literal(spell.chant));
    }

    /** Lets something appear up to 9 blocks farther from the target than the least distance. */
    private void conjure(Entity thing, LivingEntity target, int least) {
        thing.absMoveTo(target.getX() + offset(least), target.getY() + 2.0D, target.getZ() + offset(least));
        level().levelEvent(null, 3000, thing.blockPosition(), 0);
        level().addFreshEntity(thing);
    }

    private int offset(int least) {
        int distance = least + getRandom().nextInt(10);
        return getRandom().nextBoolean() ? distance : -distance;
    }

    private void shout() {
        playSound(ModSounds.event("jzahar.blast"), 5.0F, 1.0F);
        say(Component.literal("...mglagln!"));
        level().broadcastEntityEvent(this, Breath.EVENT);
        Vec3 look = getViewVector(1.0F);
        AABB area = getBoundingBox().inflate(REACH).move(look.scale(REACH / 2.0D));
        for (Entity victim : level().getEntities(this, area, JzaharBoss::isStranger)) {
            double velocity = 2.0D + getRandom().nextDouble() * 8.0D;
            Vec3 force = look.add(getRandom().nextGaussian() * 0.075D, getRandom().nextGaussian() * 0.075D,
                getRandom().nextGaussian() * 0.075D).multiply(velocity, velocity * 0.25D, velocity);
            victim.push(force.x, force.y, force.z);
            victim.hurt(damageSources().flyIntoWall(), (float) velocity * 2.0F * strength());
        }
    }

    private void quake() {
        for (Entity victim : level().getEntities(this, getBoundingBox().inflate(REACH), JzaharBoss::isStranger)) {
            if (!(victim instanceof LivingEntity living) || !living.onGround()) continue;
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3));
            living.push(getRandom().nextDouble() * 0.1D - 0.05D, 0.0D, getRandom().nextDouble() * 0.1D - 0.05D);
            if (getRandom().nextInt(5) != 0) continue;
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20, 3));
            living.push(0.0D, 0.5D, 0.0D);
            living.hurt(damageSources().hotFloor(), strength());
        }
    }

    private static boolean isStranger(Entity entity) {
        return !(entity instanceof LivingEntity living && CreatureKinds.isEldritch(living));
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == Breath.EVENT) Breath.blow(this, 5.0D, ParticleTypes.POOF, 1000, 0.075D, 2.0D, 20.0D);
        else super.handleEntityEvent(event);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        Vec3 direction = new Vec3(target.getX() - getX(),
            target.getY() + target.getEyeHeight() * 0.35D - (getY() + 3.0D), target.getZ() - getZ());
        WitherSkull skull = WitherSkullCompat.create(level(), this, direction);
        skull.setDangerous(getRandom().nextFloat() < 0.001F);
        skull.absMoveTo(getX(), getY() + 3.0D, getZ(), getYRot(), getXRot());
        level().levelEvent(null, 1014, blockPosition(), 0);
        level().addFreshEntity(skull);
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
        return mob != this && mob.isAlive() && mob.getType().is(RIVALS)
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
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && getY() <= 0.0D && !level().isClientSide()) {
            discard();
            return false;
        }
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.LAVA) || source.is(DamageTypes.EXPLOSION)
                || source.is(DamageTypes.PLAYER_EXPLOSION) || source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.INDIRECT_MAGIC)) return false;
        if (invulnerable > 10) return false;
        if (amount >= 20.0F) amount = 5.0F + getRandom().nextInt(5);
        if (amount > 0.0F) invulnerable = 30;
        return super.hurt(source, amount);
    }

    // Death

    @Override
    protected void tickACDeath(int deathTick) {
        if (!(level() instanceof ServerLevel server)) return;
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

    private void finishGatekeeperDeath(ServerLevel server) {
        if (LevelCompat.canMobsGrief(server)) {
            for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-9, -9, -9), blockPosition().offset(9, 9, 9))) {
                var state = server.getBlockState(pos);
                if (!state.isAir() && !state.hasBlockEntity() && state.getBlock().getExplosionResistance() < 600000.0F) {
                    server.destroyBlock(pos, false, this, 512);
                }
            }
        }
        for (Entity entity : server.getEntities(this, getBoundingBox().inflate(3.0D, 1.0D, 3.0D))) {
            if (entity instanceof ServerPlayer player) {
                player.setHealth(1.0F);
                addDeathEffects(player);
                DimensionTeleport.teleport(player, ACDimensions.DARK_REALM);
            } else if (entity instanceof LivingEntity || entity instanceof ItemEntity) {
                entity.discard();
            }
        }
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
        for (Spell spell : Spell.ALL) out.putInt(spell.sound, cooldowns[spell.ordinal()]);
        out.putInt("Pause", pause);
        out.putInt("Charge", charge);
        out.putInt("Invulnerable", invulnerable);
        out.putInt("Silence", silence);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        for (Spell spell : Spell.ALL) cooldowns[spell.ordinal()] = in.getInt(spell.sound);
        pause = in.getInt("Pause");
        charge = in.getInt("Charge");
        invulnerable = in.getInt("Invulnerable");
        silence = in.getInt("Silence");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }
}
