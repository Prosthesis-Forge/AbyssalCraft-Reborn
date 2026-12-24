package com.shinoow.abyssalcraft.content.ritual.behavior;

import java.util.function.IntPredicate;
import java.util.function.Predicate;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.ritual.Ceremony;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.ItemNameCompat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;

/** Brings back a named creature. After many times something else answers to its name. */
public final class Resurrection {

    private static final String TIMES = "Reanimations";

    private Resurrection() {}

    static boolean isPossible(Ceremony ceremony) {
        ItemStack name = ceremony.altar().getCenterItem();
        if (!ItemNameCompat.hasCustomName(name)) return false;
        NecromancyData.Entry entry = NecromancyData.get(ceremony.level()).find(name.getHoverName().getString());
        return entry != null && ceremony.offerings().stream().filter(stack -> !stack.isEmpty())
            .allMatch(stack -> crystalSize(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()) == entry.crystalSize());
    }

    static void perform(Ceremony ceremony) {
        ServerLevel level = ceremony.level();
        perform(ceremony, times -> level.random.nextFloat() < degradationChance(times), level::addFreshEntity);
    }

    /**
     * @param degrades whether the creature comes back as something else, by how often it came back before
     * @param spawn    puts it into the world, or returns false
     */
    public static void perform(Ceremony ceremony, IntPredicate degrades, Predicate<Entity> spawn) {
        ServerLevel level = ceremony.level();
        NecromancyData dead = NecromancyData.get(level);
        String name = ceremony.altar().getCenterItem().getHoverName().getString();
        NecromancyData.Entry entry = dead.find(name);
        if (entry == null || !(EntityDataCompat.create(entry.creature(), level) instanceof Mob mob)) {
            throw new IllegalStateException("Nobody remembers " + name);
        }
        Mob revived = revive(level, mob, entry.crystalSize(), degrades);
        ceremony.putOnAltar(revived, revived.getYRot());
        revived.setHealth(revived.getMaxHealth());
        if (!spawn.test(revived)) throw new IllegalStateException("Unable to spawn " + name);
        dead.clearEntry(name);
        ceremony.altar().setCenterItem(ItemStack.EMPTY);

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        ceremony.putOnAltar(lightning, 0.0F);
        lightning.setVisualOnly(true);
        level.addFreshEntity(lightning);
    }

    private static Mob revive(ServerLevel level, Mob original, int crystalSize, IntPredicate degrades) {
        CompoundTag data = original.getPersistentData();
        int times = data.getInt(TIMES);
        if (!degrades.test(times)) {
            data.putInt(TIMES, times + 1);
            return original;
        }
        EntityType<? extends Mob> type = switch (crystalSize) {
            case 1 -> CommonEntities.GREATER_DREAD_SPAWN.get();
            case 2 -> CommonEntities.LESSER_DREADBEAST.get();
            default -> CommonEntities.DREAD_SPAWN.get();
        };
        Mob replacement = type.create(level);
        replacement.setCustomName(original.getCustomName());
        MobSpawnCompat.finalizeSpawn(level, replacement, MobSpawnType.TRIGGERED);
        return replacement;
    }

    /** 0 for a shard, 1 for a crystal, 2 for a cluster, -1 for anything else. */
    public static int crystalSize(String item) {
        if (item.startsWith("crystal_shard_")) return 0;
        if (item.endsWith("_crystal_cluster")) return 2;
        return item.startsWith("crystal_") ? 1 : -1;
    }

    public static float degradationChance(int times) {
        return switch (times) {
            case 4 -> 0.90F;
            case 5 -> 0.75F;
            case 6 -> 0.60F;
            case 7 -> 0.45F;
            case 8 -> 0.30F;
            case 9 -> 0.15F;
            case 10 -> 1.0F;
            default -> 0.0F;
        };
    }
}
