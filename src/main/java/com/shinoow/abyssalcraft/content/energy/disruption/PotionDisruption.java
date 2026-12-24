package com.shinoow.abyssalcraft.content.energy.disruption;

import java.util.List;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.core.energy.DeityType;

import com.shinoow.abyssalcraft.core.energy.disruption.Disruption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** A disruption that gives an effect to every creature in reach. */
public final class PotionDisruption extends Disruption {

    private final Supplier<MobEffectInstance> effect;

    public PotionDisruption(String name, DeityType deity, Supplier<MobEffectInstance> effect) {
        super(name, deity);
        this.effect = effect;
    }

    @Override
    public void disrupt(Level level, BlockPos pos, List<Player> players) {
        if (level.isClientSide()) {
            return;
        }
        AABB area = new AABB(pos).inflate(16);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            entity.addEffect(effect.get());
        }
    }
}
