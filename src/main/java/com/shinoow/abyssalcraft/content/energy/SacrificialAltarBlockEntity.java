package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.core.block.BlockParticles;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;
import com.shinoow.abyssalcraft.core.energy.IEnergyCollector;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.energy.PEUtils;
import com.shinoow.abyssalcraft.core.machine.InventoryEnergyBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** Persistent life-force collection and one-slot PE output for every Sacrificial Altar tier. */
public final class SacrificialAltarBlockEntity extends InventoryEnergyBlockEntity
    implements IEnergyCollector, TickingBlockEntity {

    private static final float ITEM_TRANSFER_QUANTA = 20.0F;
    private final List<Mob> targets = new ArrayList<>();
    private int collectionLimit;
    private int cooldown;

    public SacrificialAltarBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.SACRIFICIAL_ALTAR_BE.get(), pos, state, 1, capacity(state));
    }

    @Override
    public void serverTick() {
        if (!(level instanceof ServerLevel server)) return;
        if (cooldown > 0) {
            if (--cooldown % 20 == 0) BlockParticles.show(server, worldPosition, 1.0D, ParticleTypes.LAVA);
            setChanged();
        }
        if (PEUtils.transferToItem(this, getStoredItem(), ITEM_TRANSFER_QUANTA) > 0) setChanged();
        collectDeadTargets();
        refreshTargets(server);
        if (collectionLimit >= getMaxEnergy() / 5) {
            collectionLimit = 0;
            cooldown = cooldownTicks(tier());
            setChanged();
        }
    }

    private void refreshTargets(ServerLevel level) {
        targets.removeIf(mob -> mob.isRemoved() && mob.isAlive());
        if (targets.size() >= maxTargets(tier())) return;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(8.0D, 3.0D, 8.0D))) {
            if (targets.size() >= maxTargets(tier())) break;
            if (validTarget(mob) && !targets.contains(mob)) targets.add(mob);
        }
    }

    private void collectDeadTargets() {
        for (int index = targets.size() - 1; index >= 0; index--) {
            Mob mob = targets.get(index);
            if (getContainedEnergy() < getMaxEnergy()) {
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20, 0, false, false));
            }
            if (!mob.isAlive()) {
                if (mob.getLastDamageSource() != null && cooldown == 0 && getContainedEnergy() < getMaxEnergy()) {
                    float collected = Math.min(mob.getMaxHealth(), getMaxEnergy() - getContainedEnergy());
                    addEnergy(collected);
                    collectionLimit += (int) mob.getMaxHealth();
                }
                targets.remove(index);
            }
        }
    }

    static boolean validTarget(Mob mob) {
        if (!mob.isAlive() || mob.isBaby() || CreatureKinds.isShadow(mob)) return false;
        return !CreatureTraits.isUndead(mob);
    }

    public static int capacity(EnergyTier tier) {
        return 5000 + 2500 * tier.ordinal();
    }

    public static int maxTargets(EnergyTier tier) {
        return tier.ordinal() + 1;
    }

    public static int cooldownTicks(EnergyTier tier) {
        return 1200 - 200 * tier.ordinal();
    }

    private EnergyTier tier() {
        return getBlockState().getBlock() instanceof SacrificialAltarBlock altar
            ? altar.tier()
            : EnergyTier.BASIC;
    }

    private static int capacity(BlockState state) {
        return capacity(state.getBlock() instanceof SacrificialAltarBlock altar
            ? altar.tier()
            : EnergyTier.BASIC);
    }

    @Override
    public boolean canAcceptPE() {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof IEnergyContainerItem;
    }

    @Override
    protected void saveEnergyData(DataWriter out) {
        out.putInt("CollectionLimit", collectionLimit);
        out.putInt("CoolDown", cooldown);
    }

    @Override
    protected void loadEnergyData(DataReader in) {
        collectionLimit = Math.max(0, in.getInt("CollectionLimit"));
        cooldown = Math.max(0, in.getInt("CoolDown"));
    }
}
