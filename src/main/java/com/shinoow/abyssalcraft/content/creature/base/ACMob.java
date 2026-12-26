package com.shinoow.abyssalcraft.content.creature.base;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.MonsterCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** The base of the hostile creatures. Unless told otherwise they walk up to players and hit them. */
public class ACMob extends MonsterCompat {

    /** The breath that the creature attacks with, or null. */
    @Nullable
    private Breath breath;

    public ACMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        registerAttack();
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        registerPrey();
    }

    /** How the creature gets at its target. */
    protected void registerAttack() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
    }

    /** Whom the creature attacks without a reason. What it hunts besides players is a matter of {@code Hunting}. */
    protected void registerPrey() {
        addPlayersAsPrey();
    }

    protected final void addPlayersAsPrey() {
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Gives the creature a breath to attack with. */
    protected final void breathes(Breath.Kind kind) {
        breath = new Breath(this, kind);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (breath != null) breath.tick();
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == Breath.EVENT && breath != null) breath.show();
        else super.handleEntityEvent(event);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (breath != null) out.putInt("Breath", breath.timer());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        if (breath != null && in.has("Breath")) breath.setTimer(in.getInt("Breath"));
    }

    @Override
    public void beforeBlow(Entity target) {
        Hardcore.pierce(this, target, piercingDamage());
    }

    /** What its steps sound like, or null for the sound of the ground. */
    @Nullable
    protected SoundEvent stepSound() {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState ground) {
        SoundEvent sound = stepSound();
        if (sound == null) super.playStepSound(pos, ground);
        else playSound(sound, 0.15F, 1.0F);
    }

    /** The damage that passes through armor in hardcore mode. */
    protected float piercingDamage() {
        return 1.5F;
    }

    public static AttributeSupplier.Builder createAttributes(double health, double damage, double speed) {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, health)
            .add(Attributes.ATTACK_DAMAGE, damage)
            .add(Attributes.MOVEMENT_SPEED, speed);
    }
}
