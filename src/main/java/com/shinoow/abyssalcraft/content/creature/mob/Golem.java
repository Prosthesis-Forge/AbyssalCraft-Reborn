package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * A golem of abyssalnite. The pure ones are old guards: they sit like statues, hunt the dreaded ones, and leave players
 * alone who neither hurt them nor take the ore that they guard. The crystals on their backs protect them until somebody
 * smashes them from behind.
 */
public class Golem extends ModeledMob {

    private static final EntityDataAccessor<Integer> CRYSTALS = SynchedEntityData.defineId(Golem.class, EntityDataSerializers.INT);
    private static final ResourceLocation CRYSTAL_ARMOR = ACRef.id("crystals_of_a_golem");
    private static final int ALL_CRYSTALS = 3;
    private static final double ARMOR_OF_A_CRYSTAL = 2.0D;
    /** A weaker blow breaks no crystal. */
    private static final float BREAKING_BLOW = 2.0F;
    /** From how many degrees on somebody stands behind the golem. */
    private static final double BACK = 100.0D;
    private static final double WATCH = 16.0D;
    private static final double SLAM_RADIUS = 2.5D;
    private static final int CALM = 200;

    private Omen omen;

    public Golem(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.punch").lasts(11, 2, 11).reach(1.5D).turning(20.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.iron_golem.attack", 1.0F, 0.8F);
                Blows.strikeTarget(this, 2.2D, 1.0F);
            });
        moves().add("attack.slam").lasts(20, 2, 16).cooldown(120).reach(0.0D, 3.0D).turning(12.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 4) Blows.sound(this, "entity.iron_golem.repair", 1.0F, 0.5F);
                if (tick == 10) omen = Omen.mark((ServerLevel) level(), Reach.before(this, 2.0D), SLAM_RADIUS, 10, signColor());
                if (tick >= 10 && omen != null) omen.setPos(Reach.before(this, 2.0D));
            })
            .hits(this::slam)
            .onEnd(() -> {
                if (omen != null) omen.discard();
            });
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(26, 0, 0).onCommand();
        setCrystals(ALL_CRYSTALS);
    }

    private void slam() {
        Vec3 place = Reach.before(this, 2.0D);
        Blows.sound(this, "entity.generic.explode", 0.6F, 1.4F);
        Blows.crack(this, place, SLAM_RADIUS);
        for (LivingEntity victim : Reach.near(this, place, SLAM_RADIUS)) {
            if (Blows.strike(this, victim, 1.25F)) Body.knock(victim, place, 0.5D, 0.45D);
        }
    }

    /** The colour of the marks on the ground and of the crystals. */
    protected int signColor() {
        return 0xB79CF2;
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(CRYSTALS, 0);
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, 0.0D, CALM, this::seesNoEnemy));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    /** It does not start a fight with players. */
    @Override
    protected void registerPrey() {}

    private boolean seesNoEnemy() {
        return onGround() && ((tickCount + getId()) % 20 > 1
            || level().getEntitiesOfClass(Dreaded.class, getBoundingBox().inflate(WATCH * 0.5D), Entity::isAlive).isEmpty());
    }

    /** Turns the golems around against a player who takes their ore. */
    public static void guard(Player thief, BlockPos pos, Block block) {
        String id = BuiltInRegistries.BLOCK.getKey(block).getPath();
        if (thief.isCreative() || OreBlocks.all().stream().noneMatch(ore -> "abyssalnite".equals(ore.material()) && ore.id().equals(id))) return;
        for (Golem golem : thief.level().getEntitiesOfClass(Golem.class, new AABB(pos).inflate(WATCH))) {
            if (golem.getTarget() == null && golem.canAttack(thief)) golem.setTarget(thief);
        }
    }

    public int crystals() {
        return entityData.get(CRYSTALS);
    }

    private void setCrystals(int crystals) {
        entityData.set(CRYSTALS, crystals);
        if (!level().isClientSide()) {
            AttributeCompat.setBonus(getAttribute(Attributes.ARMOR), CRYSTAL_ARMOR, crystals * armorOfACrystal(), crystals > 0);
        }
    }

    protected double armorOfACrystal() {
        return ARMOR_OF_A_CRYSTAL;
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt && amount >= BREAKING_BLOW && crystals() > 0 && isBehind(source.getSourcePosition())) {
            setCrystals(crystals() - 1);
            Blows.sound(this, "block.amethyst_cluster.break", 1.5F, 0.8F);
            shatter(12);
        }
        return hurt;
    }

    private boolean isBehind(Vec3 place) {
        if (place == null) return false;
        Vec3 way = place.subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
        return way.dot(Body.facing(this)) < Math.cos(Math.toRadians(BACK));
    }

    protected void shatter(int count) {
        Vec3 back = position().add(Body.facing(this).scale(-0.4D)).add(0.0D, getBbHeight() * 0.85D, 0.0D);
        Blows.shards(this, crystalBlock(), back, count, 0.25D);
    }

    protected String crystalBlock() {
        return "minecraft:amethyst_block";
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("Crystals", crystals());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        if (in.has("Crystals")) setCrystals(in.getInt("Crystals"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    /**
     * One that the dread has taken. It attacks everybody, its blows pass on the plague, and what has grown into its arm
     * lashes out. When it dies its crystals burst.
     */
    public static final class Dreaded extends Golem {

        private static final double BURST_RADIUS = 3.0D;
        private static final int BURST = 17;

        public Dreaded(EntityType<? extends Monster> type, Level level) {
            super(type, level);
            moves().add("attack.lash").lasts(14, 4, 12).cooldown(70).reach(1.5D, 4.0D).turning(20.0F, 0.0F)
                .hits(() -> {
                    Blows.sound(this, "entity.player.attack.sweep", 1.0F, 0.5F);
                    Blows.strikeAll(this, Reach.ahead(this, 4.5D, 130.0D), 0.75F);
                });
        }

        @Override
        protected int signColor() {
            return 0xE0561E;
        }

        @Override
        protected double armorOfACrystal() {
            return 0.0D;
        }

        @Override
        protected String crystalBlock() {
            return "minecraft:orange_stained_glass";
        }

        @Override
        protected void registerAttack() {
            Fighting.begin(this, goalSelector, 1.0D);
        }

        @Override
        protected void registerPrey() {
            addPlayersAsPrey();
        }

        @Override
        public void afterBlow(Entity target) {
            Infection.dread(target);
        }

        @Override
        protected void tickDeath() {
            super.tickDeath();
            if (!(level() instanceof ServerLevel level) || crystals() == 0) return;
            if (deathTime == 1) Omen.mark(level, position(), BURST_RADIUS, BURST - 1, signColor());
            if (deathTime != BURST) return;
            Blows.sound(this, "block.amethyst_cluster.break", 2.0F, 0.5F);
            shatter(60);
            Blows.strikeAll(this, Reach.near(this, position(), BURST_RADIUS), 0.25F * crystals());
        }
    }
}
