package com.shinoow.abyssalcraft.content.transfer;

import com.shinoow.abyssalcraft.content.creature.misc.SpiritItem;
import com.shinoow.abyssalcraft.content.transfer.network.DisplayRouteMessage;
import com.shinoow.abyssalcraft.core.block.BlockParticles;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.core.item.PortableContainerItem;
import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.CapabilityAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** Sends items along the routes that start at the inventories around it. */
public final class SpiritAltarBlockEntity extends ACBlockEntity implements TickingBlockEntity {

    private static final int RANGE = 16;
    private static final int SCAN_INTERVAL = 400;
    private static final int SEND_INTERVAL = 20;

    private record Source(BlockEntity inventory, List<TransferRoute> routes) {}

    /** Null as long as nobody has looked for them. */
    private List<Source> sources;
    private boolean enabled;
    private int age;

    public SpiritAltarBlockEntity(BlockPos pos, BlockState state) {
        super(TransferContent.SPIRIT_ALTAR_BE.get(), pos, state);
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void serverTick() {
        if (!enabled || !ACConfig.spirit_items.get()) return;
        age++;
        if (sources == null || age % SCAN_INTERVAL == 0) scan();
        if (age % SEND_INTERVAL != 0) return;
        for (Source source : sources) {
            if (!source.inventory().isRemoved()) source.routes().forEach(this::send);
        }
    }

    /** Sends off the first item that may take the route and fits into the inventory at its end. */
    private void send(TransferRoute route) {
        if (!level.isLoaded(route.end())) return;
        CapabilityAccess.ItemView from = CapabilityAccess.itemView(level, route.start(), route.exit());
        CapabilityAccess.ItemView to = CapabilityAccess.itemView(level, route.end(), route.entry());
        if (from == null || to == null) return;
        for (int slot = 0; slot < from.size(); slot++) {
            ItemStack stack = from.extract(slot, 1, true);
            if (stack.isEmpty() || !mayFly(stack) || !route.filter().lets(stack) || !to.insert(stack, true).isEmpty()) continue;
            SpiritItem.send(level, from.extract(slot, 1, false), route.points(), route.entry());
            return;
        }
    }

    private static boolean mayFly(ItemStack stack) {
        return !PortableContainerItem.isContainer(stack)
            && !ComplexConfig.itemTransportBlacklist().contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private void scan() {
        sources = around(level, worldPosition).map(inventory -> new Source(inventory, TransferRoute.of(inventory)))
            .filter(source -> !source.routes().isEmpty()).toList();
    }

    /** Makes the altars around an inventory look for routes again. */
    static void routesChanged(Level level, BlockPos pos) {
        around(level, pos).forEach(blockEntity -> {
            if (blockEntity instanceof SpiritAltarBlockEntity altar) altar.sources = null;
        });
    }

    /** The block entities in reach, without loading a chunk. */
    private static Stream<BlockEntity> around(Level level, BlockPos pos) {
        BoundingBox reach = new BoundingBox(pos).inflatedBy(RANGE);
        return ChunkPos.rangeClosed(new ChunkPos(pos), 1).map(chunk -> level.getChunkSource().getChunkNow(chunk.x, chunk.z))
            .filter(Objects::nonNull).flatMap(chunk -> List.copyOf(chunk.getBlockEntities().values()).stream())
            .filter(blockEntity -> reach.isInside(blockEntity.getBlockPos()));
    }

    /** Depending on its mode, a Spirit Tablet shows the routes in reach, starts or stops the altar, or clears the routes. */
    void useTablet(ServerPlayer player, SpiritTabletStorage.Mode mode) {
        scan();
        int found = sources.size();
        String done = switch (mode) {
            case RECORD -> {
                sources.forEach(source -> source.routes().forEach(route ->
                    ACNetwork.sendToPlayer(player, new DisplayRouteMessage(route.points()))));
                yield "scanned";
            }
            case APPLY -> {
                enabled = !enabled;
                markUpdated();
                BlockParticles.show(player.serverLevel(), worldPosition, 1.0D,
                    enabled ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ANGRY_VILLAGER);
                yield enabled ? "enabled" : "disabled";
            }
            case CLEAR -> {
                sources.forEach(source -> TransferRoute.clear(source.inventory()));
                sources = null;
                yield "cleared";
            }
        };
        player.displayClientMessage(Component.translatable("message.abyssalcraft.spirit_altar." + done, found), true);
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putBoolean("Enabled", enabled);
    }

    @Override
    protected void loadData(DataReader in) {
        enabled = in.getBoolean("Enabled");
    }
}
