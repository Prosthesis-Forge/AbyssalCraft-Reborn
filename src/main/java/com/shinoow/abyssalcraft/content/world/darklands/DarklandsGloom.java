package com.shinoow.abyssalcraft.content.world.darklands;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;

/** The Darklands blind players now and then, unless they wear a helmet of the mod. */
public final class DarklandsGloom {

    private static final int CHANCE = 1000;

    private DarklandsGloom() {}

    public static void tick(ServerPlayer player) {
        if (player.getRandom().nextInt(CHANCE) != 0 || !ACConfig.darkness.get() || player.isSpectator() || hasHelmet(player)
            || !player.level().getBiome(player.blockPosition()).is(ACBiomes.IS_DARKLANDS)) return;
        player.addEffect(MobEffectCompat.vanillaEffect(MobEffects.BLINDNESS, 100, 0));
    }

    private static boolean hasHelmet(ServerPlayer player) {
        return BuiltInRegistries.ITEM.getKey(player.getItemBySlot(EquipmentSlot.HEAD).getItem()).getNamespace().equals(ModInfo.MOD_ID);
    }
}
