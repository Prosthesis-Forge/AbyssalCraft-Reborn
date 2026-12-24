package com.shinoow.abyssalcraft.content.ritual;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.platform.data.SavedDataCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** The last twenty named creatures that died in a world, kept until a ritual brings one of them back. */
public final class NecromancyData extends SavedDataCompat {

    private static final String DATA_NAME = "abyssalcraft_necromancy";
    private static final int MAX_ENTRIES = 20;

    /** A dead creature: its name, the size of the crystals its ritual needs and all its data. */
    public record Entry(String name, int crystalSize, CompoundTag creature) {}

    private final List<Entry> entries = new ArrayList<>();

    public static NecromancyData get(ServerLevel level) {
        return SavedDataCompat.getOrCreate(level, DATA_NAME, NecromancyData::new);
    }

    /** Remembers {@code victim}, who has just died, if it had a name and was not a boss. */
    public static void remember(ServerLevel level, LivingEntity victim) {
        if (!(victim instanceof Mob) || !victim.hasCustomName() || CreatureKinds.isBoss(victim)) return;
        get(level).storeData(victim.getName().getString(), EntityDataCompat.save(victim), crystalSize(victim.getBbHeight()));
    }

    /** Remembers a creature, and forgets the oldest one when there are too many. */
    public void storeData(String name, CompoundTag creature, int crystalSize) {
        if (entries.size() >= MAX_ENTRIES) entries.remove(0);
        entries.add(new Entry(name, crystalSize, creature));
        setDirty();
    }

    /** The oldest creature of that name, or {@code null}. */
    public Entry find(String name) {
        for (Entry entry : entries) {
            if (entry.name().equals(name)) return entry;
        }
        return null;
    }

    public void clearEntry(String name) {
        Entry entry = find(name);
        if (entry != null && entries.remove(entry)) setDirty();
    }

    public List<Entry> getData() {
        return Collections.unmodifiableList(entries);
    }

    public static int crystalSize(float height) {
        if (height >= 1.5F) return 2;
        if (height >= 0.75F) return 1;
        return 0;
    }

    @Override
    public void saveData(DataWriter out) {
        DataWriter.ListWriter list = out.list("Entries");
        for (Entry entry : entries) {
            DataWriter saved = list.add();
            saved.putString("Name", entry.name());
            saved.putInt("CrystalSize", entry.crystalSize());
            saved.put("Creature", CompoundTag.CODEC, entry.creature());
        }
    }

    @Override
    public void loadData(DataReader in) {
        for (DataReader saved : in.list("Entries")) {
            saved.get("Creature", CompoundTag.CODEC).ifPresent(creature ->
                entries.add(new Entry(saved.getString("Name"), saved.getInt("CrystalSize"), creature)));
        }
    }
}
