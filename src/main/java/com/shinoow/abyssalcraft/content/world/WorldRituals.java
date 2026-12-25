package com.shinoow.abyssalcraft.content.world;

import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.ritual.AltarStone;
import com.shinoow.abyssalcraft.content.ritual.Ceremony;
import com.shinoow.abyssalcraft.content.ritual.Ritual;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarFormation;
import com.shinoow.abyssalcraft.content.ritual.Rituals;
import com.shinoow.abyssalcraft.content.world.portal.GatewayKeyItem;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlock;
import com.shinoow.abyssalcraft.content.world.structure.JzaharTemple;
import com.shinoow.abyssalcraft.content.world.structure.OmotholBuildings;
import com.shinoow.abyssalcraft.content.world.structure.StructureLayout;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/** The rituals that open a portal or raise a structure. */
public final class WorldRituals {

    private WorldRituals() {}

    public static void bootstrap() {
        Rituals.register(Ritual.Kind.PORTAL, ceremony -> destination(ceremony) != null, WorldRituals::openPortal);
        Rituals.register(Ritual.Kind.RESPAWN_JZAHAR, ceremony -> ceremony.pos().equals(JzaharTemple.ALTAR), WorldRituals::rebuildTemple);
        Rituals.register(Ritual.Kind.HOUSE, ceremony -> true, WorldRituals::buildHouse);
    }

    private static DimensionData destination(Ceremony ceremony) {
        ItemStack key = ceremony.altar().getCenterItem();
        return key.getItem() instanceof GatewayKeyItem gatewayKey ? gatewayKey.destination(key, ceremony.level()) : null;
    }

    /** The altar becomes a portal and its pedestals pillars. The key goes back to the player. */
    private static void openPortal(Ceremony ceremony) {
        ServerLevel level = ceremony.level();
        DimensionData destination = destination(ceremony);
        ItemStack key = ceremony.altar().takeCenterItem();
        for (BlockPos offset : RitualAltarFormation.PEDESTAL_OFFSETS) {
            level.setBlockAndUpdate(ceremony.pos().offset(offset), EnergyBlocks.MONOLITH_PILLAR.get().defaultBlockState());
        }
        PortalAnchorBlock.build(level, ceremony.pos(), destination.dimension(), false);
        InventoryCompat.give(ceremony.player(), key);
    }

    /** J'zahar comes back with the temple, which is built anew around the altar. */
    private static void rebuildTemple(Ceremony ceremony) {
        AltarStone stone = AltarStone.of(ceremony.level().getBlockState(ceremony.pos()));
        StructureLayout.build(ceremony.level(), JzaharTemple.ORIGIN, JzaharTemple::layout);
        RitualAltarFormation.place(ceremony.level(), ceremony.pos(), stone);
    }

    private static void buildHouse(Ceremony ceremony) {
        ceremony.altar().takeCenterItem();
        StructureLayout.build(ceremony.level(), ceremony.pos(), OmotholBuildings::house);
    }
}
