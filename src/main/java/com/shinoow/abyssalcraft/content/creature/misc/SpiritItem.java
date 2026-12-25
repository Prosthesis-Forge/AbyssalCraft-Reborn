package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.CapabilityAccess;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.ItemEntityCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** An item that flies along a route of the spirit altar and through everything on its way, into the last inventory. */
public final class SpiritItem extends ItemEntityCompat {

    private static final double SPEED = 0.1D;
    private static final double RISE = 0.05D;

    private final List<BlockPos> route = new ArrayList<>();
    private Direction side = Direction.DOWN;
    private int next;

    public SpiritItem(EntityType<? extends ItemEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setNeverPickUp();
        setUnlimitedLifetime();
        EntityCompat.protect(this);
    }

    /** Sends an item from the first point of a route to the last one, where it enters through {@code side}. */
    public static void send(Level level, ItemStack stack, List<BlockPos> route, Direction side) {
        SpiritItem spirit = new SpiritItem(MiscEntities.SPIRIT_ITEM.get(), level);
        spirit.setItem(stack);
        spirit.route.addAll(route);
        spirit.side = side;
        spirit.setPos(place(route.get(0)));
        level.addFreshEntity(spirit);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isRemoved()) return;
        if (route.isEmpty() || !ACConfig.spirit_items.get()) {
            drop(getItem());
            return;
        }
        Vec3 way = place(route.get(next)).subtract(position());
        if (way.lengthSqr() > 1.0D) {
            setDeltaMovement(Mth.clamp(way.x, -SPEED, SPEED), Mth.clamp(way.y, -RISE, RISE), Mth.clamp(way.z, -SPEED, SPEED));
        } else if (++next == route.size()) {
            CapabilityAccess.ItemView inventory = CapabilityAccess.itemView(level(), route.get(next - 1), side);
            drop(inventory == null ? getItem() : inventory.insert(getItem().copy(), false));
        }
    }

    private void drop(ItemStack rest) {
        if (!rest.isEmpty()) EntityCompat.drop(this, rest.copy());
        discard();
    }

    private static Vec3 place(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D);
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        setPos(position().add(movement));
    }

    @Override
    protected void moveTowardsClosestSpace(double x, double y, double z) {}

    @Override
    protected void saveData(DataWriter out) {
        out.putLongs("Route", route.stream().mapToLong(BlockPos::asLong).toArray());
        out.putInt("Next", next);
        out.putEnum("Side", side);
    }

    @Override
    protected void loadData(DataReader in) {
        route.clear();
        for (long position : in.getLongs("Route")) route.add(BlockPos.of(position));
        next = Mth.clamp(in.getInt("Next"), 0, Math.max(0, route.size() - 1));
        side = in.getEnum("Side", Direction.class, Direction.DOWN);
        setNeverPickUp();
        setUnlimitedLifetime();
    }
}
