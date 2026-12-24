package com.shinoow.abyssalcraft.content.world;


import com.shinoow.abyssalcraft.content.world.structure.StructureLayout;
import com.shinoow.abyssalcraft.content.world.structure.OmotholBuildings;
import com.shinoow.abyssalcraft.content.world.structure.JzaharTemple;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.ritual.AltarStone;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarFormation;
import com.shinoow.abyssalcraft.content.world.portal.GatewayKeyItem;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlock;
import com.shinoow.abyssalcraft.core.ritual.ManifestRitual;
import com.shinoow.abyssalcraft.core.ritual.RitualBehavior;
import com.shinoow.abyssalcraft.core.ritual.RitualBehaviorRegistry;
import com.shinoow.abyssalcraft.core.ritual.RitualHost;
import com.shinoow.abyssalcraft.core.world.DimensionData;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The rituals that open a portal or raise a structure. */
public final class WorldRituals {

    private WorldRituals() {}

    public static void bootstrap() {
        RitualBehaviorRegistry registry = RitualBehaviorRegistry.instance();
        registry.register("portal", new PortalBehavior());
        registry.register("respawn_jzahar", new JzaharRespawnBehavior());
        registry.register("house", new HouseBehavior());
    }

    private static final class PortalBehavior implements RitualBehavior {

        @Override
        public boolean canStart(ManifestRitual ritual, Level level, BlockPos altar,
                                Player player, RitualHost host) {
            ItemStack stack = host.ritualCenter();
            return stack.getItem() instanceof GatewayKeyItem key && key.destination(stack, level) != null;
        }

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            ItemStack stack = host.ritualCenter().copy();
            if (!(level instanceof ServerLevel server) || !(stack.getItem() instanceof GatewayKeyItem key)) return;
            DimensionData destination = key.destination(stack, level);
            if (destination == null) return;
            host.setRitualCenter(ItemStack.EMPTY);
            for (BlockPos pedestal : host.ritualPedestalPositions()) {
                server.setBlockAndUpdate(pedestal, EnergyBlocks.MONOLITH_PILLAR.get().defaultBlockState());
            }
            PortalAnchorBlock.build(server, altar, destination.dimension(), false);
            if (!player.addItem(stack)) player.drop(stack, false);
        }
    }

    private static final class JzaharRespawnBehavior implements RitualBehavior {

        @Override
        public boolean canStart(ManifestRitual ritual, Level level, BlockPos altar,
                                Player player, RitualHost host) {
            return level instanceof ServerLevel && altar.equals(JzaharTemple.ALTAR);
        }

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            if (!(level instanceof ServerLevel server)) return;
            AltarStone stone = AltarStone.of(server.getBlockState(altar));
            StructureLayout.build(server, JzaharTemple.ORIGIN, JzaharTemple::layout);
            RitualAltarFormation.place(server, altar, stone);
        }
    }

    private static final class HouseBehavior implements RitualBehavior {

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            if (!(level instanceof ServerLevel server)) return;
            host.setRitualCenter(ItemStack.EMPTY);
            StructureLayout.build(server, altar, OmotholBuildings::house);
        }
    }
}
