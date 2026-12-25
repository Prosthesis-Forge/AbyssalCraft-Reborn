package com.shinoow.abyssalcraft.platform.dev;

import com.shinoow.abyssalcraft.platform.creature.SpawnPool;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.List;

//? if forge {
import net.minecraftforge.event.ForgeEventFactory;
//?} else {
/*import net.neoforged.neoforge.event.EventHooks;
*///?}

/** Asks the game which creatures it could let appear. */
public final class SpawnDevCompat {

    /** A creature and the object by which the game knows its choice again. */
    public record Choice(EntityType<?> type, int weight, Object identity) {}

    private SpawnDevCompat() {}

    public static List<Choice> choices(ServerLevel level, BlockPos pos, MobCategory category) {
        var ofBiome = SpawnPool.ofBiome(level.getBiome(pos).value(), category);
        //? if forge {
        var all = ForgeEventFactory.getPotentialSpawns(level, category, pos, ofBiome);
        //?} else {
        /*var all = EventHooks.getPotentialSpawns(level, category, pos, ofBiome);
        *///?}
        return all.unwrap().stream().map(entry -> new Choice(SpawnPool.type(entry), SpawnPool.weight(entry), entry)).toList();
    }
}
