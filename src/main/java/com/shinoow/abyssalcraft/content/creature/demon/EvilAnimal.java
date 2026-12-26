package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.NaturalSpawns;
import com.shinoow.abyssalcraft.content.creature.base.ACMob;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.network.EvilSheepMessage;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.ShearableCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * A hostile farm animal that turns into its demon form when it is killed or sheared. It looks like any other, but it makes
 * no sound, stares at players with only its head turning, and comes closer while nobody looks. Once hurt it attacks
 * openly. A sheep that has killed a player wears the skin of the last one instead of its wool.
 */
public class EvilAnimal extends ACMob implements ShearableCompat {

    /** From how far away a player can watch it. */
    private static final double SIGHT = 32.0D;
    /** A player sees it whose view points at it within 60 degrees; this is the cosine of that. */
    private static final double VIEW = 0.5D;
    /** How long it stays angry after a blow, in ticks. */
    private static final int ANGER = 200;

    private final AnimalKind kind;
    private boolean watched;
    private int angryUntil;
    @Nullable
    private UUID killedPlayerId;
    private String killedPlayerName = "";

    public EvilAnimal(EntityType<? extends Monster> type, Level level, AnimalKind kind) {
        super(type, level);
        this.kind = kind;
    }

    public AnimalKind kind() {
        return kind;
    }

    @Nullable
    public UUID killedPlayerId() {
        return killedPlayerId;
    }

    public String killedPlayerName() {
        return killedPlayerName;
    }

    public void setKilledPlayer(UUID playerId, String playerName) {
        killedPlayerId = playerId;
        killedPlayerName = playerName == null ? "" : playerName;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Creep());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true) {
            @Override
            public boolean canUse() {
                return attacksOpenly() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return attacksOpenly() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return !watched && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !watched && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F, 1.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        registerPrey();
    }

    /** It pretends only to players, and only until one of them has hurt it. */
    private boolean attacksOpenly() {
        return getTarget() != null && (!(getTarget() instanceof Player) || tickCount < angryUntil);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if ((tickCount + getId()) % 4 == 0) watched = isWatched();
    }

    private boolean isWatched() {
        for (Player player : level().players()) {
            if (player.isSpectator() || !player.isAlive() || player.distanceToSqr(this) > SIGHT * SIGHT) continue;
            Vec3 way = getEyePosition().subtract(player.getEyePosition()).normalize();
            if (player.getViewVector(1.0F).dot(way) > VIEW && hasLineOfSight(player)) return true;
        }
        return false;
    }

    /** While it stands, only its head turns, however far. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                double dx = getX() - xo;
                double dz = getZ() - zo;
                if (isAggressive() || dx * dx + dz * dz > 2.5E-7D) super.clientTick();
            }
        };
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt && isAlive() && source.getEntity() instanceof LivingEntity) {
            if (tickCount >= angryUntil) {
                Blows.shards(this, kind.hide(), position().add(0.0D, getBbHeight() * 0.6D, 0.0D), 12, getBbWidth() * 0.4D);
                playSound(kind.ambient(), 1.2F, 0.4F);
            }
            angryUntil = tickCount + ANGER;
        }
        return hurt;
    }

    /** The demon animal that takes its place wears its hide for a moment, so nothing may lie beside it. */
    @Override
    protected void tickDeath() {
        if (!level().isClientSide() && !level().getEntitiesOfClass(DemonAnimal.class, getBoundingBox(),
                animal -> animal.distanceToSqr(this) < 0.01D).isEmpty()) {
            remove(RemovalReason.KILLED);
        } else {
            super.tickDeath();
        }
    }

    @Override
    public void afterBlow(Entity target) {
        if (kind == AnimalKind.SHEEP && target instanceof Player player && !player.isAlive()) {
            setKilledPlayer(player.getUUID(), player.getScoreboardName());
            syncKilledPlayer();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && kind == AnimalKind.SHEEP && killedPlayerId != null && tickCount % 100 == 0) {
            syncKilledPlayer();
        }
    }

    private void syncKilledPlayer() {
        if (!(level() instanceof ServerLevel server) || killedPlayerId == null) return;
        for (ServerPlayer player : server.players()) {
            if (player.distanceToSqr(this) <= 16384.0D) {
                ACNetwork.sendToPlayer(player, new EvilSheepMessage(killedPlayerId, killedPlayerName, getId()));
            }
        }
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putUuid("PlayerUUID", killedPlayerId);
        if (!killedPlayerName.isEmpty()) out.putString("PlayerName", killedPlayerName);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        killedPlayerId = in.getUuid("PlayerUUID");
        killedPlayerName = in.getString("PlayerName");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return kind.death();
    }

    /** One does not hear it come. */
    @Override
    protected void playStepSound(BlockPos pos, BlockState ground) {}

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        if (!super.checkSpawnRules(level, spawnType)) return false;
        if (!ACConfig.evilAnimalNewMoonSpawning.get()) return true;
        return level instanceof ServerLevel actual && LevelCompat.isNight(actual)
            && NaturalSpawns.moonDarkness(actual, blockPosition()) == 1.0F;
    }

    @Override
    public boolean acIsShearable(Player player, ItemStack item, Level level, BlockPos pos) {
        return isAlive();
    }

    @Override
    public List<ItemStack> acOnSheared(Player player, ItemStack item, Level level,
                                      BlockPos pos) {
        return shear(player);
    }

    private List<ItemStack> shear(Player player) {
        int count = 1 + getRandom().nextInt(3);
        List<ItemStack> drops = new ArrayList<>(count);
        for (int index = 0; index < count; index++) drops.add(new ItemStack(shearingDrop()));
        playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
        playSound(SoundEvents.GHAST_HURT, 1.0F, 0.2F);
        if (level() instanceof ServerLevel server) {
            MobSpawnCompat.spawnInPlaceOf(server, this, DemonEntities.demonType(kind).get());
            discard();
        }
        return drops;
    }

    private Item shearingDrop() {
        return switch (kind) {
            case CHICKEN -> Items.FEATHER;
            case COW -> Items.LEATHER;
            case PIG -> Items.PORKCHOP;
            case SHEEP -> killedPlayerId == null ? Items.WHITE_WOOL : Items.ROTTEN_FLESH;
        };
    }

    /** Stands still while somebody looks, and otherwise comes closer and strikes. */
    private final class Creep extends Goal {

        private static final double SPEED = 1.2D;
        private static final double REACH = 0.9D;
        private static final int PAUSE = 30;
        private int nextBlow;

        private Creep() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return getTarget() instanceof Player player && player.isAlive() && !attacksOpenly();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            getLookControl().setLookAt(target, 30.0F, 60.0F);
            boolean near = Reach.gap(EvilAnimal.this, target) < REACH;
            if (watched || near || tickCount < nextBlow) getNavigation().stop();
            else if ((tickCount + getId()) % 5 == 0) getNavigation().moveTo(target, SPEED);
            if (watched || !near || tickCount < nextBlow || !hasLineOfSight(target)) return;
            nextBlow = tickCount + PAUSE;
            Blows.strike(EvilAnimal.this, target, 1.0F);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }
}
