package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

/** Item catalog for the Potential Energy subsystem. */
public final class EnergyItems {

    private EnergyItems() {}

    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    static {
        registerCharmFamily("charm", null);
        registerCharmFamily("cthulhucharm", DeityType.CTHULHU);
        registerCharmFamily("hasturcharm", DeityType.HASTUR);
        registerCharmFamily("jzaharcharm", DeityType.JZAHAR);
        registerCharmFamily("azathothcharm", DeityType.AZATHOTH);
        registerCharmFamily("nyarlathotepcharm", DeityType.NYARLATHOTEP);
        registerCharmFamily("yogsothothcharm", DeityType.YOGSOTHOTH);
        registerCharmFamily("shubniggurathcharm", DeityType.SHUBNIGGURATH);
    }

    private static void registerCharmFamily(String baseId, DeityType deity) {
        registerCharm(baseId, null, deity);
        registerCharm(baseId + "_range", AmplifierType.RANGE, deity);
        registerCharm(baseId + "_duration", AmplifierType.DURATION, deity);
        registerCharm(baseId + "_power", AmplifierType.POWER, deity);
    }

    private static void registerCharm(String id, AmplifierType amplifier, DeityType deity) {
        ITEMS.register(id, () -> new AmplifierCharmItem(amplifier, deity));
    }
}
