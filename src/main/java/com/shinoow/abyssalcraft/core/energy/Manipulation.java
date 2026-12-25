package com.shinoow.abyssalcraft.core.energy;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.Lightning;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Set;

/** The work of statues and depositioners. */
public final class Manipulation {

    /** They look around once in so many ticks, and give so much more often then. */
    public static final int BEAT = 5;

    private static final int SCAN_INTERVAL = 200;
    private static final int GIVING_INTERVAL = 120;
    private static final int MAX_COLLECTORS = 20;
    private static final int ITEM_TOLERANCE = 2;
    private static final int COLLECTOR_TOLERANCE = 1;

    private Manipulation() {}

    public static boolean isBeat(Level level, BlockPos pos) {
        return isTurn(level, pos, BEAT);
    }

    /** Whether it is the turn of the block at this place, so that not all of them work in the same tick. */
    private static boolean isTurn(Level level, BlockPos pos, int interval) {
        return Math.floorMod(level.getGameTime() + pos.asLong(), interval) == 0;
    }

    /** Whether a chance that comes once in 120 ticks, or sooner with a charm, comes in this beat. */
    private static boolean isLucky(Level level, IEnergyManipulator statue) {
        int interval = GIVING_INTERVAL - (int) (20 * statue.getAmplifier(AmplifierType.DURATION));
        return level.getRandom().nextInt(interval) < BEAT;
    }

    /** Whether no other statue stands beside this one, or up to two blocks above or below. */
    public static boolean standsAlone(Level level, BlockPos pos) {
        return !touches(level, pos, IEnergyManipulator.class)
            && !(level.getBlockEntity(pos.above(2)) instanceof IEnergyManipulator)
            && !(level.getBlockEntity(pos.below(2)) instanceof IEnergyManipulator);
    }

    private static boolean touches(Level level, BlockPos pos, Class<?> kind) {
        for (Direction direction : Direction.values()) {
            if (kind.isInstance(level.getBlockEntity(pos.relative(direction)))) return true;
        }
        return false;
    }

    /** The pillars directly below that improve this about a statue, at most two. */
    static int pillars(Level level, BlockPos pos, AmplifierType type) {
        int pillars = 0;
        while (pillars < 2 && level.getBlockState(pos.below(pillars + 1)).getBlock() instanceof IEnergyAmplifier pillar
            && pillar.getAmplifierType() == type) pillars++;
        return pillars;
    }

    /** Looks for the collectors around, but not right beside the statue. */
    public static void locateCollectors(Level level, BlockPos pos, IEnergyManipulator statue) {
        Set<BlockPos> collectors = statue.manipulator().collectors();
        collectors.clear();
        int depth = (int) statue.getSupport(level, pos, AmplifierType.RANGE);
        int radius = 3 + depth + (int) (statue.getAmplifier(AmplifierType.RANGE) / 2.0F);
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-radius, -depth, -radius), pos.offset(radius, 0, radius))) {
            if (Math.abs(target.getX() - pos.getX()) <= 2 && Math.abs(target.getZ() - pos.getZ()) <= 2) continue;
            if (level.getBlockEntity(target) instanceof IEnergyCollector) collectors.add(target.immutable());
            if (collectors.size() == MAX_COLLECTORS) return;
        }
    }

    /** Feeds the collectors around, except those that touch another one, and looks for new ones now and then. */
    public static void feedCollectors(Level level, BlockPos pos, IEnergyManipulator statue) {
        if (isTurn(level, pos, SCAN_INTERVAL)) locateCollectors(level, pos, statue);
        for (BlockPos target : statue.manipulator().collectors()) {
            if (!isLucky(level, statue) || !(level.getBlockEntity(target) instanceof IEnergyCollector collector)
                || !collector.canAcceptPE() || touches(level, target, IEnergyCollector.class)) continue;
            float quanta = statue.getEnergyQuanta();
            if (gave(statue, quanta - collector.addEnergy(quanta), COLLECTOR_TOLERANCE)) {
                PEUtils.broadcastPEStream(level, pos, target);
            }
        }
    }

    /** Charges the items that lie around. */
    public static void feedDroppedItems(Level level, BlockPos pos, IEnergyManipulator statue, int range) {
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(range),
                item -> isChargeable(item.getItem()))) {
            if (isLucky(level, statue) && feed(statue, item.getItem())) {
                PEUtils.broadcastPEStream(level, pos, item.blockPosition());
            }
        }
    }

    public static boolean isChargeable(ItemStack stack) {
        return stack.getItem() instanceof IEnergyTransporterItem item && item.canAcceptPE(stack);
    }

    /** Charges an item once, if it can be charged. */
    public static boolean feed(IEnergyManipulator statue, ItemStack stack) {
        if (!isChargeable(stack)) return false;
        float quanta = statue.getEnergyQuanta();
        return gave(statue, quanta - ((IEnergyTransporterItem) stack.getItem()).addEnergy(stack, quanta), ITEM_TOLERANCE);
    }

    private static boolean gave(IEnergyManipulator statue, float energy, int tolerance) {
        if (energy <= 0) return false;
        statue.spend(energy);
        statue.addTolerance(tolerance);
        return true;
    }

    /** The place cannot bear any more: harmless lightning strikes, and something bad happens. Omothol bears it all. */
    public static void overload(ServerLevel level, BlockPos pos, DeityType deity) {
        if (ACConfig.no_disruptions.get() || level.dimension() == ACDimensions.OMOTHOL) return;
        Lightning.strike(level, pos.above(), true);
        DisruptionHandler.cause(level, pos, deity);
    }
}
