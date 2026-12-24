package com.shinoow.abyssalcraft.content.creature.ghoul;

import java.util.Locale;
import net.minecraft.util.Mth;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.core.registry.ModSounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** Depths ghoul: some have a face and a name, a few are babies. It breathes under water and spreads the coralium plague. */
public class DepthsGhoul extends AbstractGhoul {

    /** The people whom a depths ghoul may have been. The id stands for the skin and the loot table. */
    public enum Face {
        NOBODY("depths_ghoul", "ghoul.normal.idle", "dghead"),
        PETE("depths_ghoul_pete", "ghoul.pete.idle", "phead"),
        WILSON("depths_ghoul_wilson", "ghoul.wilson.idle", "whead"),
        ORANGE("depths_ghoul_orange", "ghoul.orange.idle", "ohead");

        private static final Face[] ALL = values();

        public final String id;
        public final String head;
        private final String sound;

        Face(String id, String sound, String head) {
            this.id = id;
            this.sound = sound;
            this.head = head;
        }
    }

    private static final EntityDataAccessor<Integer> TYPE =
        SynchedEntityData.defineId(DepthsGhoul.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BABY =
        SynchedEntityData.defineId(DepthsGhoul.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation BABY_SPEED = ACRef.id("depths_ghoul_baby_speed");

    public DepthsGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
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
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), BABY_SPEED, 0.5D, baby);
        refreshDimensions();
    }

    @Override
    public void aiStep() {
        burnInSunlightWhenConfigured();
        super.aiStep();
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
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) Infection.byCarrierOfCoralium(target);
        return hurt;
    }
}
