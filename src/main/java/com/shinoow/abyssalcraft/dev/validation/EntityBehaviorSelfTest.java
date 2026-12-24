package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.content.creature.base.Hardcore;
import com.shinoow.abyssalcraft.content.creature.boss.BossKind;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.creature.SpawnPlacementCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.Arrays;
import java.util.Set;

public final class EntityBehaviorSelfTest {

    private EntityBehaviorSelfTest() {}

    public static void run() {
        checkCreatures();

        require(Hardcore.piercingDamage(1.5F, 0.5D) == 1.5F
                && Hardcore.piercingDamage(3.0F, 2.0D) == 6.0F
                && Hardcore.piercingDamage(4.5F, 2.0D) == 9.0F,
            "hardcore melee ordinary/elite/boss damage tiers changed");
        System.out.println("RR_ENTITY_BEHAVIOR_SELF_TEST_OK");
    }

    /** Every creature has a spawn egg, and all but the bosses have a rule for where they appear. */
    private static void checkCreatures() {
        Set<String> placed = SpawnPlacementCompat.registeredIds();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = EntityType.getKey(type);
            if (!id.getNamespace().equals(ModInfo.MOD_ID) || type.getCategory() == MobCategory.MISC) continue;
            require(BuiltInRegistries.ITEM.containsKey(id.withSuffix("_spawn_egg")), id + " has no spawn egg");
            boolean boss = Arrays.stream(BossKind.values()).anyMatch(kind -> kind.id().equals(id.getPath()));
            require(boss || placed.contains(id.getPath()), id + " has no spawn rule");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
