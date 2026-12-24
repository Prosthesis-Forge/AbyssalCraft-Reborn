package com.shinoow.abyssalcraft.content.ritual;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.logging.LogUtils;
import com.shinoow.abyssalcraft.content.creature.CorruptionRegistry;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconItem;
import com.shinoow.abyssalcraft.content.ritual.network.RitualMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualStartMessage;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureTraits;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

/** Holds the item in the middle of a ritual and carries the ritual out. */
public class RitualAltarBlockEntity extends ACBlockEntity {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] CHANTS = {"chant.cthulhu", "chant.yog_sothoth_1", "chant.yog_sothoth_2",
        "chant.hastur_1", "chant.hastur_2", "chant.sleeping", "chant.cthugha"};
    private static final int SECOND = 20;
    private static final int LONGEST_CHANT = 10;
    /** How long a ritual waits for the death of its sacrifice. */
    private static final int PATIENCE = LONGEST_CHANT * SECOND;
    /** Forgives what gets lost when a second's share of the energy is rounded. */
    private static final float ROUNDING = 0.01F;

    private final NonNullList<ItemStack> middle = NonNullList.withSize(1, ItemStack.EMPTY);

    /** The ritual that goes on, or an empty text. The fields below belong to it. */
    private String ritualId = "";
    private final NonNullList<ItemStack> takenOfferings = NonNullList.withSize(Ritual.PEDESTALS, ItemStack.EMPTY);
    private final NonNullList<ItemStack> startingMiddle = NonNullList.withSize(1, ItemStack.EMPTY);
    private UUID leaderId;
    private ServerPlayer leader;
    private UUID sacrificeId;
    private boolean sacrificeSeen;
    private boolean sacrificeDead;
    private int ticks;
    private int duration;
    private float consumedEnergy;

    public RitualAltarBlockEntity(BlockPos pos, BlockState state) {
        super(RitualBlocks.RITUAL_ALTAR_BE.get(), pos, state);
    }

    /** Begins the ritual that fits what lies here, or tells the player what is missing. */
    public void tryRitual(Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer user)) return;
        ItemStack bookStack = player.getItemInHand(hand);
        if (bookStack.getItem() instanceof NecronomiconItem book) tell(player, begin(server, user, bookStack, book));
    }

    /** Returns the last part of the text that says what came of it. */
    private String begin(ServerLevel level, ServerPlayer user, ItemStack bookStack, NecronomiconItem book) {
        if (isPerformingRitual()) return "busy";
        List<RitualPedestalBlockEntity> pedestals = pedestals();
        if (pedestals.size() < Ritual.PEDESTALS) return "no_structure";
        List<ItemStack> offerings = pedestals.stream().map(pedestal -> pedestal.getOffering().copy()).toList();
        Ritual ritual = Rituals.find(offerings, getCenterItem(), book.bookType(), level.dimension());
        if (ritual == null) return "no_ritual";
        if (!Rituals.isPossible(new Ceremony(ritual, level, this, user, offerings))) return "invalid";
        Mob sacrifice = ritual.sacrifice() ? findSacrifice(level) : null;
        if (ritual.sacrifice() && sacrifice == null) return "no_sacrifice";
        if (heldEnergy(user) < ritual.energy()) return "no_energy";

        ritualId = ritual.id();
        for (int index = 0; index < offerings.size(); index++) takenOfferings.set(index, offerings.get(index));
        for (int index : Requirement.assign(ritual.offerings(), offerings)) pedestals.get(index).consumeOffering();
        startingMiddle.set(0, getCenterItem().copy());
        leader = user;
        leaderId = user.getUUID();
        if (sacrifice != null) {
            sacrificeId = sacrifice.getUUID();
            sacrifice.addEffect(new MobEffectInstance(MobEffects.GLOWING, PATIENCE));
        }
        duration = duration(book.getMaxEnergy(bookStack), ritual.energy());
        setChanged();

        level.playSound(null, worldPosition, ModSounds.event(CHANTS[level.random.nextInt(CHANTS.length)]), SoundSource.PLAYERS, 1.0F, 1.0F);
        sendToLevel(level, new RitualStartMessage(worldPosition, ritualId, sacrifice == null ? 0 : sacrifice.getId(), duration));
        return "started";
    }

    /** How many ticks a ritual takes: a second for each tenth of the book that it needs. */
    public static int duration(int bookCapacity, int energy) {
        return SECOND * Math.max(1, Math.min(LONGEST_CHANT, (int) Math.ceil(energy * 10.0 / Math.max(1, bookCapacity))));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RitualAltarBlockEntity altar) {
        if (altar.isPerformingRitual() && level instanceof ServerLevel server && !altar.goOn(server)) altar.fail(server, altar.ritualId, altar.leader);
    }

    /** Returns false if the ritual fails. */
    private boolean goOn(ServerLevel level) {
        Ritual ritual = Rituals.get(ritualId);
        if (leader == null || leader.isRemoved()) leader = level.getServer().getPlayerList().getPlayer(leaderId);
        if (ritual == null || leader == null || leader.level() != level || pedestals().size() < Ritual.PEDESTALS
            || !ItemDataCompat.isSame(getCenterItem(), startingMiddle.get(0))) return false;
        ticks++;
        level.sendParticles(ParticleTypes.LAVA, worldPosition.getX() + 0.5D, worldPosition.getY() + 1.0D,
            worldPosition.getZ() + 0.5D, 1, 0.1D, 0.1D, 0.1D, 0.0D);
        if (ticks % SECOND == 0 && ticks <= duration) {
            float due = ritual.energy() * (ticks / (float) duration) - consumedEnergy;
            float drained = drain(leader, due);
            if (drained + ROUNDING < due) return false;
            consumedEnergy += drained;
            setChanged();
        }
        if (sacrificeId != null && !sacrificeDead) watchSacrifice(level);
        if (ticks < duration) return true;
        if (ritual.sacrifice() && !sacrificeDead) return ticks < PATIENCE;
        complete(level, ritual);
        return true;
    }

    private void watchSacrifice(ServerLevel level) {
        Entity sacrifice = level.getEntity(sacrificeId);
        if (sacrifice == null) {
            sacrificeDead = sacrificeSeen;
        } else {
            sacrificeSeen = true;
            sacrificeDead = !sacrifice.isAlive();
        }
    }

    private void complete(ServerLevel level, Ritual ritual) {
        Ceremony ceremony = new Ceremony(ritual, level, this, leader, List.copyOf(takenOfferings));
        // Some rituals replace the altar, which is no failure.
        forgetRitual();
        try {
            Rituals.complete(ceremony);
        } catch (RuntimeException exception) {
            LOGGER.error("The ritual {} at {} went wrong", ritual.id(), worldPosition, exception);
            fail(level, ritual.id(), ceremony.player());
            return;
        }
        tell(ceremony.player(), "success");
        sendToLevel(level, new RitualMessage(ritual.id(), "", worldPosition, false));
    }

    private void fail(ServerLevel level, String ritual, Player user) {
        if (!ACConfig.no_disruptions.get()) {
            List<Player> players = level.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(16.0D));
            DeityType deity = DeityType.values()[level.random.nextInt(DeityType.values().length)];
            DisruptionHandler.instance().generate(deity, level, worldPosition, players);
        }
        if (user != null) tell(user, "failed");
        sendToLevel(level, new RitualMessage(ritual, "", worldPosition, true));
        forgetRitual();
    }

    private void forgetRitual() {
        ritualId = "";
        takenOfferings.clear();
        startingMiddle.clear();
        leaderId = null;
        leader = null;
        sacrificeId = null;
        sacrificeSeen = false;
        sacrificeDead = false;
        ticks = 0;
        duration = 0;
        consumedEnergy = 0.0F;
        setChanged();
    }

    /** The altar is gone: its ritual fails, and what lies on it falls down. */
    void onBroken(ServerLevel level) {
        if (isPerformingRitual()) fail(level, ritualId, leader);
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), takeCenterItem());
    }

    private static void sendToLevel(ServerLevel level, NetworkChannel.ACPacket message) {
        for (ServerPlayer player : level.players()) ACNetwork.sendToPlayer(player, message);
    }

    private static void tell(Player player, String outcome) {
        player.displayClientMessage(Component.translatable("message.abyssalcraft.ritual." + outcome), true);
    }

    private Mob findSacrifice(ServerLevel level) {
        return level.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(4.0D), mob -> mob.isAlive() && !mob.isBaby()
            && CorruptionRegistry.isSacrifice(mob) && !CreatureTraits.isUndead(mob)).stream().findFirst().orElse(null);
    }

    private static float heldEnergy(Player player) {
        float energy = 0.0F;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (held.getItem() instanceof IEnergyContainerItem container) energy += container.getContainedEnergy(held);
        }
        return energy;
    }

    private static float drain(Player player, float wanted) {
        float drained = 0.0F;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (drained < wanted && held.getItem() instanceof IEnergyContainerItem container) {
                drained += container.consumeEnergy(held, wanted - drained);
            }
        }
        return drained;
    }

    public boolean isPerformingRitual() {
        return !ritualId.isEmpty();
    }

    public ItemStack getCenterItem() {
        return middle.get(0);
    }

    public void setCenterItem(ItemStack stack) {
        if (isPerformingRitual()) return;
        middle.set(0, stack.copyWithCount(1));
        markUpdated();
    }

    public ItemStack takeCenterItem() {
        if (isPerformingRitual()) return ItemStack.EMPTY;
        ItemStack stack = middle.get(0);
        middle.set(0, ItemStack.EMPTY);
        markUpdated();
        return stack;
    }

    public void fillPedestals(ItemStack stack) {
        for (RitualPedestalBlockEntity pedestal : pedestals()) pedestal.setOffering(stack.copy());
    }

    private List<RitualPedestalBlockEntity> pedestals() {
        List<RitualPedestalBlockEntity> pedestals = new ArrayList<>(Ritual.PEDESTALS);
        for (BlockPos offset : RitualAltarFormation.PEDESTAL_OFFSETS) {
            if (level.getBlockEntity(worldPosition.offset(offset)) instanceof RitualPedestalBlockEntity pedestal) pedestals.add(pedestal);
        }
        return pedestals;
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putItems(middle);
        if (!isPerformingRitual()) return;
        out.putString("Ritual", ritualId);
        out.child("Offerings").putItems(takenOfferings);
        out.child("StartingMiddle").putItems(startingMiddle);
        out.putUuid("Leader", leaderId);
        out.putUuid("Sacrifice", sacrificeId);
        out.putBoolean("SacrificeDead", sacrificeDead);
        out.putInt("Ticks", ticks);
        out.putInt("Duration", duration);
        out.putFloat("ConsumedEnergy", consumedEnergy);
    }

    @Override
    protected void loadData(DataReader in) {
        in.getItems(middle);
        ritualId = in.getString("Ritual");
        in.child("Offerings").getItems(takenOfferings);
        in.child("StartingMiddle").getItems(startingMiddle);
        leaderId = in.getUuid("Leader");
        sacrificeId = in.getUuid("Sacrifice");
        sacrificeDead = in.getBoolean("SacrificeDead");
        ticks = in.getInt("Ticks");
        duration = in.getInt("Duration");
        consumedEnergy = in.getFloat("ConsumedEnergy");
    }
}
