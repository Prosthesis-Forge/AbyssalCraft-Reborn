package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.NaturalSpawns;
import com.shinoow.abyssalcraft.content.creature.base.ACMob;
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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A hostile farm animal that turns into its demon form when it is killed or sheared. A sheep that has killed a player
 * wears the skin of the last one instead of its wool.
 */
public class EvilAnimal extends ACMob implements ShearableCompat {

    private final AnimalKind kind;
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
    protected SoundEvent getAmbientSound() {
        return kind.ambient();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return kind.death();
    }

    @Override
    protected SoundEvent stepSound() {
        return kind.step();
    }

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
}
