package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import java.util.Locale;

/**
 * Depths ghoul: some have a face, a name and a habit of the person they were, a few are babies. It breathes under water,
 * spreads the coralium plague, and hunts out of the liquid coralium in which it swims fast.
 */
public class DepthsGhoul extends AbstractGhoul {

    /** The people whom a depths ghoul may have been. The id stands for the skin and the loot table. */
    public enum Face {
        NOBODY("depths_ghoul", "ghoul.normal.idle", "dghead", null),
        PETE("depths_ghoul_pete", "ghoul.pete.idle", "phead", "misc.pete"),
        WILSON("depths_ghoul_wilson", "ghoul.wilson.idle", "whead", "misc.wilson"),
        ORANGE("depths_ghoul_orange", "ghoul.orange.idle", "ohead", "misc.orange");

        private static final Face[] ALL = values();

        public final String id;
        public final String head;
        private final String sound;
        /** What it still does now and then, or null. */
        private final String habit;

        Face(String id, String sound, String head, String habit) {
            this.id = id;
            this.sound = sound;
            this.head = head;
            this.habit = habit;
        }
    }

    private static final EntityDataAccessor<Integer> TYPE =
        SynchedEntityData.defineId(DepthsGhoul.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BABY =
        SynchedEntityData.defineId(DepthsGhoul.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation BABY_SPEED = ACRef.id("depths_ghoul_baby_speed");
    /** Together with the speed of a chase this makes a baby half as fast again as an adult that walks. */
    private static final double BABY_BONUS = 0.2D;
    private static final double SWIMMING = 0.035D;
    /** From how far it lifts its hat to somebody before it attacks. */
    private static final double GREETING = 7.0D;
    private static final int BETWEEN_HABITS = 400;

    private int habitAt;
    private LivingEntity greeted;

    public DepthsGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add(Face.PETE.habit).lasts(10, 34, 10).onCommand();
        moves().add(Face.WILSON.habit).lasts(12, 30, 12).onCommand();
        moves().add(Face.ORANGE.habit).lasts(12, 40, 12).onCommand();
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(TYPE, Face.NOBODY.ordinal());
        data.define(BABY, false);
    }

    public Face face() {
        return Face.ALL[entityData.get(TYPE)];
    }

    private void setFace(int face) {
        entityData.set(TYPE, Mth.clamp(face, 0, Face.ALL.length - 1));
    }

    @Override
    public boolean isBaby() {
        return entityData.get(BABY);
    }

    @Override
    public void setBaby(boolean baby) {
        entityData.set(BABY, baby);
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), BABY_SPEED, BABY_BONUS, baby);
        refreshDimensions();
    }

    @Override
    public void aiStep() {
        burnInSunlightWhenConfigured();
        super.aiStep();
    }

    private boolean isInCoralium() {
        return ModFluids.CORALIUM.is(level().getFluidState(blockPosition()).getType());
    }

    /** It leaps out of its element at whoever stands on the shore. */
    @Override
    protected boolean canPounce() {
        return super.canPounce() || isInCoralium();
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (moves().current() == null && getNavigation().isInProgress() && isInCoralium()) {
            setDeltaMovement(getDeltaMovement().add(Body.facing(this).scale(SWIMMING)));
        }
        if (face().habit != null && (tickCount + getId()) % 20 == 0) remember();
    }

    /** Now and then it does what the person did whom it was. Mr. Wilson never attacks anybody without a greeting. */
    private void remember() {
        LivingEntity target = getTarget();
        if (!onGround() || moves().current() != null || isAngry()) return;
        if (face() == Face.WILSON && target != null && target != greeted && Reach.gap(this, target) > GREETING && hasLineOfSight(target)) {
            greeted = target;
            moves().start(face().habit);
        } else if (target == null && tickCount > habitAt && getRandom().nextInt(10) == 0 && level().getNearestPlayer(this, 24.0D) != null) {
            habitAt = tickCount + BETWEEN_HABITS;
            getNavigation().stop();
            moves().start(face().habit);
        }
    }

    @Override
    protected Component getTypeName() {
        if (face() == Face.NOBODY) return super.getTypeName();
        return Component.translatable("entity.abyssalcraft.depths_ghoul." + face().name().toLowerCase(Locale.ROOT));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event(face().sound);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        if (getRandom().nextFloat() < 0.2F) setFace(getRandom().nextInt(Face.ALL.length));
        setBaby(getRandom().nextFloat() < 0.05F);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("GhoulType", face().ordinal());
        out.putBoolean("IsBaby", isBaby());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        if (in.has("GhoulType")) setFace(in.getInt("GhoulType"));
        setBaby(in.getBoolean("IsBaby"));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(35.0D, 6.0D);
    }

    @Override
    protected String lootTable() {
        return face().id;
    }

    @Override
    public void afterBlow(Entity target) {
        Infection.byCarrierOfCoralium(target);
    }
}
