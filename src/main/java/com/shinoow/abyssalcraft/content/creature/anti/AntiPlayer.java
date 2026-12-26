package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.ACMob;
import com.shinoow.abyssalcraft.content.creature.behavior.Hunting;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Hostile anti-matter copy of a player. It takes the looks of the one next to it, and whenever that one sneaks, jumps or
 * swings an arm, it does the same a second later. It seems to hold what they hold, in the other hand.
 */
public class AntiPlayer extends ACMob implements AntiEntity {

    /** The number of the entity whom it copies. No entity has the number 0. */
    private static final EntityDataAccessor<Integer> TWIN = SynchedEntityData.defineId(AntiPlayer.class, EntityDataSerializers.INT);
    /** In blocks: from how far it takes the looks of a player, and how far away that one may go. */
    private static final double NEAR = 32.0D;
    private static final double FAR = 48.0D;
    /** By so many blocks another player has to be closer than the one whom it copies. */
    private static final double CLOSER = 4.0D;

    private record Deed(boolean sneaks, boolean jumps, boolean swings) {}

    private record Hands(ItemStack main, ItemStack other) {}

    private final Annihilation annihilation = new Annihilation(this);
    private final Echo<Deed> deeds = new Echo<>();
    private final Echo<Hands> hands = new Echo<>();
    /** What it seems to hold, on a client. */
    @Nullable
    private Hands held;
    /** Where the player stood in the last tick, which tells a jump from a fall. */
    private double height;
    private boolean grounded;

    public AntiPlayer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setCanPickUpLoot(ACConfig.antiPlayersPickupLoot.get());
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(TWIN, 0);
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(2, new FlaringAttackGoal<>(this));
    }

    /** Sooner or later it turns against everything that is made of matter. */
    @Override
    protected void registerPrey() {
        super.registerPrey();
        Hunting.hunt(this, 100, other -> !(other instanceof AntiEntity));
    }

    /** The player whom it copies, or null. */
    @Nullable
    public Player twin() {
        return level().getEntity(entityData.get(TWIN)) instanceof Player player ? player : null;
    }

    @Override
    public Annihilation annihilation() {
        return annihilation;
    }

    @Override
    public void push(Entity other) {
        if (!annihilation.touch(other)) super.push(other);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        annihilation.tick();
        if (level().isClientSide()) copyHands();
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (!annihilation.show(event)) super.handleEntityEvent(event);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if ((tickCount + getId()) % 20 == 0) chooseTwin();
        copyDeeds();
    }

    private void chooseTwin() {
        Player twin = twin();
        if (twin != null && (twin.isSpectator() || distanceTo(twin) > FAR)) twin = null;
        Player nearest = level().getNearestPlayer(getX(), getY(), getZ(), NEAR, EntitySelector.NO_SPECTATORS);
        if (nearest != null && (twin == null || distanceTo(nearest) + CLOSER < distanceTo(twin))) twin = nearest;
        entityData.set(TWIN, twin == null ? 0 : twin.getId());
        if (twin != null) setLeftHanded(twin.getMainArm() == HumanoidArm.RIGHT);
    }

    private void copyDeeds() {
        Player twin = twin();
        if (twin == null) {
            deeds.forget();
            setPose(Pose.STANDING);
            return;
        }
        boolean jumps = grounded && !twin.onGround() && twin.getY() > height + 0.05D;
        height = twin.getY();
        grounded = twin.onGround();
        Deed deed = deeds.pass(new Deed(twin.isCrouching(), jumps, EntityCompat.isSwinging(twin)));
        if (deed == null) return;
        setPose(deed.sneaks ? Pose.CROUCHING : Pose.STANDING);
        if (deed.jumps && onGround()) getJumpControl().jump();
        if (deed.swings && !EntityCompat.isSwinging(this)) EntityCompat.swing(this, InteractionHand.MAIN_HAND);
    }

    private void copyHands() {
        Player twin = twin();
        if (twin == null) {
            hands.forget();
            held = null;
            return;
        }
        Hands before = hands.pass(new Hands(twin.getMainHandItem().copy(), twin.getOffhandItem().copy()));
        if (before != null) held = before;
    }

    /** On a client empty hands show what the player held. The server knows nothing of it, so nobody can get at it. */
    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        ItemStack own = super.getItemBySlot(slot);
        if (held == null || !own.isEmpty()) return own;
        return slot == EquipmentSlot.MAINHAND ? held.main : slot == EquipmentSlot.OFFHAND ? held.other : own;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("antiplayer.hurt");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(30.0D, 3.0D, 0.25D);
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
