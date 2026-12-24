package com.shinoow.abyssalcraft.content.world;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.world.portal.GatewayKeyItem;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlockEntity;
import com.shinoow.abyssalcraft.content.world.portal.PortalBlocks;
import com.shinoow.abyssalcraft.content.world.structure.LegacyStructureLayout;
import com.shinoow.abyssalcraft.content.world.structure.StructureKind;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

/** The rituals that open a portal or raise a structure. */
public final class WorldRituals {

    private WorldRituals() {}

    public static void bootstrap() {
        RitualBehaviorRegistry registry = RitualBehaviorRegistry.instance();
        registry.register("portal", new PortalBehavior());
        registry.register("respawn_jzahar", new JzaharRespawnBehavior());
        registry.register("house", new HouseBehavior());
    }

    /** Builds a whole structure at once and returns how many pieces it has. */
    private static int place(ServerLevel level, StructureKind kind, BlockPos origin) {
        List<StructurePiece> pieces = new ArrayList<>();
        LegacyStructureLayout.addPieces(kind, level.getStructureManager(), level.random, origin, pieces::add);
        for (StructurePiece piece : pieces) {
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(),
                level.random, piece.getBoundingBox(), new ChunkPos(origin), origin);
        }
        return pieces.size();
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
            return level instanceof ServerLevel && altar.equals(new BlockPos(4, 54, 85));
        }

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            if (!(level instanceof ServerLevel server)) return;
            int pieces = place(server, StructureKind.JZAHAR_TEMPLE,
                new BlockPos(4, 53, 7));
            if (pieces != 7) throw new IllegalStateException("Jzahar temple layout must contain seven pieces");
        }
    }

    private static final class HouseBehavior implements RitualBehavior {

        @Override
        public void complete(ManifestRitual ritual, Level level, BlockPos altar,
                             Player player, RitualHost host) {
            if (!(level instanceof ServerLevel server)) return;
            int pieces = place(server, StructureKind.ETHAXIUM_HOUSE, altar);
            if (pieces != 1) throw new IllegalStateException("House ritual layout must contain one piece");
            host.setRitualCenter(ItemStack.EMPTY);
        }
    }
}
