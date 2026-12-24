package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;

import com.shinoow.abyssalcraft.content.ritual.behavior.Resurrection;
import net.minecraft.nbt.CompoundTag;

public final class ResurrectionMatrixSelfTest {

    private ResurrectionMatrixSelfTest() {}

    public static void run() {
        NecromancyData snapshots = new NecromancyData();
        CompoundTag entity = new CompoundTag();
        entity.putString("id", "minecraft:zombie");
        entity.putInt("HealthFixture", 17);
        snapshots.storeData("Fixture", entity, 2);
        NecromancyData.Entry read = snapshots.find("Fixture");
        require(read != null && read.creature() == entity && read.crystalSize() == 2, "snapshot read or crystal size changed");

        NecromancyData reloaded = reload(snapshots);
        require(read.equals(reloaded.find("Fixture")), "snapshot NBT reload changed");

        require(Resurrection.crystalSize("crystal_shard_carbon") == 0
            && Resurrection.crystalSize("crystal_carbon") == 1
            && Resurrection.crystalSize("carbon_crystal_cluster") == 2
            && Resurrection.crystalSize("diamond") == -1,
            "crystal offering size matrix changed");

        float[] chances = {0.90F, 0.75F, 0.60F, 0.45F, 0.30F, 0.15F, 1.0F};
        for (int reanimations = 4; reanimations <= 10; reanimations++) {
            require(Resurrection.degradationChance(reanimations) == chances[reanimations - 4],
                "degradation chance changed at reanimation " + reanimations);
        }
        require(Resurrection.degradationChance(3) == 0.0F
            && Resurrection.degradationChance(11) == 0.0F,
            "degradation must only apply to reanimations 4-10");

        reloaded.clearEntry("Fixture");
        require(reload(reloaded).find("Fixture") == null,
            "cleared snapshot must stay cleared after NBT reload");

        System.out.println("RR_RESURRECTION_MATRIX_OK snapshots=1 crystalSizes=3 degradation=4-10 reload=ok");
    }

    private static NecromancyData reload(NecromancyData data) {
        NecromancyData result = new NecromancyData();
        result.loadData(DataCompat.written(null, data::saveData));
        return result;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR resurrection matrix failed: " + message);
    }
}
