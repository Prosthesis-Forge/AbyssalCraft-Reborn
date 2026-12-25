package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/** Watches for a player on behalf of an {@link EncounterSpawnerBlock}. A sealed one waits until its lair is opened. */
public final class EncounterSpawnerBlockEntity extends BlockEntityCompat implements TickingBlockEntity {

    private static final int INTERVAL = 10;

    private boolean sealed;

    public EncounterSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(StructureContent.ENCOUNTER_SPAWNER_BE.get(), pos, state);
    }

    public boolean isSealed() {
        return sealed;
    }

    public void unseal() {
        sealed = false;
        setChanged();
    }

    @Override
    public void serverTick() {
        if (sealed || !(level instanceof ServerLevel server) || server.getGameTime() % INTERVAL != 0
            || !(getBlockState().getBlock() instanceof EncounterSpawnerBlock block)) return;
        Encounter encounter = block.encounter();
        // Anything but a boss would vanish from a peaceful world at once, and its spawner with it.
        if (server.getDifficulty() == Difficulty.PEACEFUL && !encounter.isBoss()) return;
        Player player = server.getNearestPlayer(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D,
            encounter.range(), entity -> entity instanceof Player candidate && encounter.wakesFor(candidate, worldPosition));
        if (player != null) spawn(server, encounter);
    }

    private void spawn(ServerLevel server, Encounter encounter) {
        Mob creature = MobSpawnCompat.create(encounter.creature(), server);
        if (creature == null) return;
        creature.absMoveTo(worldPosition.getX() + 0.5D, worldPosition.getY(), worldPosition.getZ() + 0.5D,
            server.getRandom().nextFloat() * 360.0F, 0.0F);
        MobSpawnCompat.finalizeSpawn(server, creature, MobSpawnType.SPAWNER);
        creature.setPersistenceRequired();
        if (!server.addFreshEntity(creature)) return;
        server.removeBlock(worldPosition, false);
        Map<String, String> event = Map.of("boss", EntityType.getKey(creature.getType()).toString());
        for (Player player : server.players()) {
            if (encounter.wakesFor(player, worldPosition)
                && player.distanceToSqr(Vec3.atCenterOf(worldPosition)) < encounter.range() * encounter.range()) {
                Milestones.BOSS_AWAKENED.trigger(player, event);
            }
        }
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putBoolean("Sealed", sealed);
    }

    @Override
    protected void loadData(DataReader in) {
        sealed = in.getBoolean("Sealed");
    }
}
