package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;

/** Calls shadows in the dark until its energy is used up. */
public final class IdolOfFadingBlockEntity extends EnergyBlockEntity implements TickingBlockEntity {

    public static final int MAX_ENERGY = 1000;
    private static final int INTERVAL = 200;
    private static final float LEAST_ENERGY = 100.0F;
    private static final double PLAYER_RANGE = 32.0D;

    private int cooldown;

    public IdolOfFadingBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.IDOL_OF_FADING_BE.get(), pos, state, MAX_ENERGY);
    }

    @Override
    public void serverTick() {
        if (++cooldown < INTERVAL) return;
        cooldown = 0;
        if (level instanceof ServerLevel server && canSummon(server)) summon(server);
    }

    private boolean canSummon(ServerLevel level) {
        BlockPos above = worldPosition.above();
        return getContainedEnergy() >= LEAST_ENERGY && level.getDifficulty() != Difficulty.PEACEFUL
            && LevelCompat.canMobsSpawn(level)
            && !level.canSeeSky(above) && level.isEmptyBlock(above) && level.isEmptyBlock(above.above())
            && level.hasNearbyAlivePlayer(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), PLAYER_RANGE);
    }

    /** Calls a shadow. The larger ones come less often and cost more. */
    public void summon(ServerLevel level) {
        if (level.getRandom().nextInt(10) == 0) summon(level, CommonEntities.SHADOW_BEAST.get(), 100.0F);
        else if (level.getRandom().nextInt(3) == 0) summon(level, CommonEntities.SHADOW_MONSTER.get(), 50.0F);
        else summon(level, CommonEntities.SHADOW_CREATURE.get(), 25.0F);
    }

    private void summon(ServerLevel level, EntityType<? extends Mob> type, float cost) {
        Mob shadow = MobSpawnCompat.create(type, level);
        shadow.absMoveTo(worldPosition.getX() + 0.5D, worldPosition.getY() + 1.0D, worldPosition.getZ() + 0.5D,
            level.getRandom().nextFloat() * 360.0F, 0.0F);
        MobSpawnCompat.finalizeSpawn(level, shadow, MobSpawnType.SPAWNER);
        if (level.addFreshEntity(shadow)) consumeEnergy(cost);
    }

    @Override
    protected void saveEnergyData(DataWriter out) {
        out.putInt("Cooldown", cooldown);
    }

    @Override
    protected void loadEnergyData(DataReader in) {
        cooldown = in.getInt("Cooldown");
    }
}
