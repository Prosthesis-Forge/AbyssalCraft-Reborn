package com.shinoow.abyssalcraft.content.energy.disruption;

import com.shinoow.abyssalcraft.core.energy.IEnergyCollector;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.energy.IEnergyManipulator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Energy that is gone. */
final class EnergyLoss {

    private static final float PAIN = 2.0F;

    private EnergyLoss() {}

    private static Stream<ItemStack> chargedItems(Player player) {
        return IntStream.range(0, Inventory.INVENTORY_SIZE).mapToObj(player.getInventory()::getItem)
            .filter(stack -> stack.getItem() instanceof IEnergyContainerItem item && item.getContainedEnergy(stack) > 0);
    }

    private static void lose(ItemStack stack, float share) {
        IEnergyContainerItem item = (IEnergyContainerItem) stack.getItem();
        item.consumeEnergy(stack, item.getContainedEnergy(stack) * share);
    }

    /** The first charged item of a player loses a tenth, which hurts. */
    static void first(Player player) {
        chargedItems(player).findFirst().ifPresent(stack -> {
            lose(stack, 0.1F);
            player.hurt(player.damageSources().magic(), PAIN);
        });
    }

    /** The collectors nearby lose a quarter or, one time in four, everything. Without any, the players lose energy. */
    static void around(ServerLevel level, BlockPos pos, List<? extends Player> players) {
        Stream<BlockPos> places = level.getBlockEntity(pos) instanceof IEnergyManipulator statue
            ? statue.manipulator().collectors().stream()
            : BlockPos.betweenClosedStream(pos.offset(-7, -2, -7), pos.offset(7, 0, 7)).map(BlockPos::immutable);
        List<IEnergyCollector> collectors = places.map(level::getBlockEntity)
            .filter(IEnergyCollector.class::isInstance).map(IEnergyCollector.class::cast).toList();
        for (IEnergyCollector collector : collectors) {
            collector.consumeEnergy(collector.getContainedEnergy() * (level.getRandom().nextInt(4) == 0 ? 1.0F : 0.25F));
        }
        if (collectors.isEmpty()) {
            players.forEach(player -> chargedItems(player).toList()
                .forEach(stack -> lose(stack, level.getRandom().nextInt(4) == 0 ? 0.5F : 0.1F)));
        }
    }
}
