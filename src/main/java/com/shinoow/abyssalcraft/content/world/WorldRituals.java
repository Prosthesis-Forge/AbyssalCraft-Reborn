package com.shinoow.abyssalcraft.content.world;


import com.shinoow.abyssalcraft.content.world.structure.StructureLayout;
import com.shinoow.abyssalcraft.content.world.structure.OmotholBuildings;
import com.shinoow.abyssalcraft.content.world.structure.JzaharTemple;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.world.portal.GatewayKeyItem;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlockEntity;
import com.shinoow.abyssalcraft.content.world.portal.PortalBlocks;
import com.shinoow.abyssalcraft.core.ritual.ManifestRitual;
import com.shinoow.abyssalcraft.core.ritual.RitualBehavior;
import com.shinoow.abyssalcraft.core.ritual.RitualBehaviorRegistry;
import com.shinoow.abyssalcraft.core.ritual.RitualHost;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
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
            if (!(level instanceof ServerLevel server)
                || !(host.ritualCenter().getItem() instanceof GatewayKeyItem key)) return false;
            ResourceKey<Level> destination = key.selectedDestination(host.ritualCenter());
            return !destination.equals(server.dimension())
                && DimensionDataRegistry.instance().areDimensionsConnected(
                    server.dimension(), destination, key.gatewayTier());
        }

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            if (!(level instanceof ServerLevel server)
                || !(host.ritualCenter().getItem() instanceof GatewayKeyItem key)) {
                throw new IllegalStateException("Portal ritual lost its Gateway Key");
            }
            ItemStack returnedKey = host.ritualCenter().copy();
            ResourceKey<Level> destination = key.selectedDestination(returnedKey);
            int tier = key.gatewayTier();
            for (BlockPos pedestal : host.ritualPedestalPositions()) {
                server.setBlock(pedestal, EnergyBlocks.MONOLITH_PILLAR.get().defaultBlockState(), 3);
            }
            server.setBlock(altar, PortalBlocks.PORTAL_ANCHOR.get().defaultBlockState(), 3);
            if (!(server.getBlockEntity(altar) instanceof PortalAnchorBlockEntity anchor)
                || anchor.toggle(player, destination, tier) != PortalAnchorBlockEntity.ActivationResult.ACTIVATED) {
                throw new IllegalStateException("Portal Anchor failed to activate");
            }
            if (!player.addItem(returnedKey)) player.drop(returnedKey, false);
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
            if (level instanceof ServerLevel server) StructureLayout.build(server, JzaharTemple.ORIGIN, JzaharTemple::layout);
        }
    }

    private static final class HouseBehavior implements RitualBehavior {

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            if (!(level instanceof ServerLevel server)) return;
            StructureLayout.build(server, altar, OmotholBuildings::house);
            host.setRitualCenter(ItemStack.EMPTY);
        }
    }
}
