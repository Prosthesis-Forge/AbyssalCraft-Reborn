package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.IEnergyManipulator;
import com.shinoow.abyssalcraft.core.energy.Manipulation;
import com.shinoow.abyssalcraft.core.energy.ManipulatorState;
import com.shinoow.abyssalcraft.core.energy.PEUtils;
import com.shinoow.abyssalcraft.core.energy.place.IStructureBase;
import com.shinoow.abyssalcraft.core.energy.place.IStructureComponent;
import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

/** Draws the energy of its deity and charges players, items and collectors around. */
public class DeityStatueBlockEntity extends ACBlockEntity
    implements IEnergyManipulator, IStructureComponent, TickingBlockEntity {

    private static final int PLAYER_INTERVAL = 120;
    private static final int TOLERANCE_LIMIT = 100;

    private final ManipulatorState manipulator = new ManipulatorState(this::setChanged);
    private int timer;
    /** The core of its Place of Power, or null. */
    @Nullable
    private BlockPos basePosition;

    public DeityStatueBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.DEITY_STATUE_BE.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (!(level instanceof ServerLevel server) || !Manipulation.isBeat(server, worldPosition)) return;
        if (canWork()) {
            int range = (int) (7 + 4 * getSupport(server, worldPosition, AmplifierType.RANGE) + getAmplifier(AmplifierType.RANGE));
            feedPlayers(server, range);
            Manipulation.feedDroppedItems(server, worldPosition, this, range);
            Manipulation.feedCollectors(server, worldPosition, this);
        }
        if (basePosition == null && manipulator.overflows(TOLERANCE_LIMIT)) {
            Manipulation.overload(server, worldPosition, getDeity());
        }
    }

    /** A statue alone needs the sky above it and no other one near it. */
    public boolean canWork() {
        return basePosition != null
            || level.canSeeSky(worldPosition.above()) && Manipulation.standsAlone(level, worldPosition);
    }

    /** Charges what the players around hold in their hands. */
    private void feedPlayers(ServerLevel level, int range) {
        AABB area = new AABB(worldPosition).inflate(range);
        List<ServerPlayer> players = level.getPlayers(player -> !player.isSpectator()
            && player.getBoundingBox().intersects(area)
            && (Manipulation.isChargeable(player.getMainHandItem()) || Manipulation.isChargeable(player.getOffhandItem())));
        if (players.isEmpty()) return;
        float speed = Math.max(getAmplifier(AmplifierType.DURATION), 1.0F) + getSupport(level, worldPosition, AmplifierType.DURATION);
        timer += Manipulation.BEAT;
        if (timer < PLAYER_INTERVAL / speed) return;
        timer = level.getRandom().nextInt(10);
        for (ServerPlayer player : players) {
            boolean main = Manipulation.feed(this, player.getMainHandItem());
            if (Manipulation.feed(this, player.getOffhandItem()) || main) {
                PEUtils.broadcastPEStream(level, worldPosition, player.blockPosition());
            }
        }
    }

    @Override
    public ManipulatorState manipulator() {
        return manipulator;
    }

    @Override
    public float getEnergyQuanta() {
        if (!manipulator.isActive()) return 5.0F;
        return 10.0F * (Math.max(getAmplifier(AmplifierType.POWER), 1.0F) + getSupport(level, worldPosition, AmplifierType.POWER));
    }

    @Override
    public DeityType getDeity() {
        return ((DeityStatueBlock) getBlockState().getBlock()).deity();
    }

    @Override
    public float getSupport(Level level, BlockPos pos, AmplifierType type) {
        float pillars = IEnergyManipulator.super.getSupport(level, pos, type);
        if (basePosition == null) return pillars;
        if (level.getBlockEntity(basePosition) instanceof IStructureBase base) return pillars + base.getAmplifier(type);
        // The core is gone, so the statue stands alone from now on.
        setBasePosition(null);
        return pillars;
    }

    /** A Place of Power bears any amount of energy. */
    @Override
    public void addTolerance(int amount) {
        if (basePosition == null) manipulator.addTolerance(amount);
    }

    @Override
    public BlockPos getBasePosition() {
        return basePosition;
    }

    @Override
    public void setBasePosition(BlockPos basePosition) {
        if (Objects.equals(this.basePosition, basePosition)) return;
        this.basePosition = basePosition;
        setChanged();
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putInt("Timer", timer);
        manipulator.save(out);
        out.putPos("BasePosition", basePosition);
    }

    @Override
    protected void loadData(DataReader in) {
        timer = in.getInt("Timer");
        manipulator.load(in);
        basePosition = in.getPos("BasePosition");
    }
}
