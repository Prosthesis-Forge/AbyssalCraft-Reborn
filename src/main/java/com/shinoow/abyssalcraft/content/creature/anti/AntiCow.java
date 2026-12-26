package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Anti-matter Cow.
 *
 * <p>Extends vanilla {@link Cow}, inheriting panic / mate / tempt-with-wheat / follow-parent behaviour. Drops {@code
 * anti_beef} + leather (loot table {@code entities/anticow}).
 */
public class AntiCow extends Cow implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiCow(EntityType<? extends Cow> type, Level level) {
        super(type, level);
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
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (!annihilation.show(event)) super.handleEntityEvent(event);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BackwardsControl(this);
    }

    @Override
    public AntiCow getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return MobSpawnCompat.create(AntiEntities.ANTI_COW.get(), level);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.BUCKET) && !player.getAbilities().instabuild && !isBaby()) {
            player.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
            ItemStack filled = new ItemStack(ModFluids.ANTIMATTER.bucket());
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, filled));
            return InteractionCompat.success(level());
        }
        return super.mobInteract(player, hand);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Cow.createAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.20D);
    }
}
