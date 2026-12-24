package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.energy.DeityStatueBlockEntity;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyContainerMenu;
import com.shinoow.abyssalcraft.content.energy.EnergyDepositionerBlockEntity;
import com.shinoow.abyssalcraft.content.energy.IdolOfFadingBlockEntity;
import com.shinoow.abyssalcraft.content.energy.disruption.Disruptions;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.tablet.StoneTabletStorage;
import com.shinoow.abyssalcraft.content.tablet.TabletItems;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.EnergyTier;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.energy.Manipulation;
import com.shinoow.abyssalcraft.core.energy.ManipulatorState;
import com.shinoow.abyssalcraft.core.energy.disruption.Disruption;
import com.shinoow.abyssalcraft.core.machine.InventoryEnergyBlockEntity;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.FireballCompat;
import com.shinoow.abyssalcraft.platform.world.BiomeMutationCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Lets statues, relays and depositioners work under the open sky, and everything go wrong that can. */
public final class EnergyFixture {

    /** Long enough that something has surely happened that comes once in 120 ticks. */
    private static final int LONG = 4000;

    private final ServerLevel level;
    private final ServerLevelData time;
    private final BlockPos pos;
    private final ServerPlayer player;

    private EnergyFixture(ServerLevel level) {
        this.level = level;
        time = (ServerLevelData) level.getLevelData();
        pos = level.getSharedSpawnPos().offset(-40, 0, 40).atY(200);
        player = PlayerDevCompat.player(level);
        player.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 4.5D);
        LevelCompat.requestChunks(level, pos);
        ChunkPos.rangeClosed(new ChunkPos(pos), 5).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
    }

    public static void run(ServerLevel level) {
        EnergyFixture fixture = new EnergyFixture(level);
        long start = level.getGameTime();
        try (ConfigSwitch quiet = new ConfigSwitch(ACConfig.no_disruptions, value -> ACConfig.no_disruptions = value)) {
            quiet.set(true);
            fixture.statues();
            fixture.charms();
            fixture.relays();
            fixture.containers();
            fixture.depositioner();
            fixture.sacrifice();
            fixture.idol();
            fixture.overload(true);
            quiet.set(false);
            fixture.overload(false);
            fixture.disruptions();
        } finally {
            fixture.clear();
            fixture.time.setGameTime(start);
        }
        System.out.println("RR_ENERGY_OK disruptions=" + Disruptions.ALL.size());
    }

    private <T> T place(BlockPos at, BlockState state, Class<T> kind) {
        level.setBlockAndUpdate(at, state);
        require(kind.isInstance(level.getBlockEntity(at)), state + " has " + level.getBlockEntity(at));
        return kind.cast(level.getBlockEntity(at));
    }

    private DeityStatueBlockEntity statue(BlockPos at, DeityType deity) {
        return place(at, EnergyBlocks.DEITY_STATUES.get(deity.ordinal()).get().defaultBlockState(), DeityStatueBlockEntity.class);
    }

    private IEnergyContainer collector(BlockPos at) {
        return place(at, EnergyBlocks.ENERGY_COLLECTORS.get(0).get().defaultBlockState(), IEnergyContainer.class);
    }

    private InventoryEnergyBlockEntity container(BlockPos at, EnergyTier tier) {
        return place(at, EnergyBlocks.ENERGY_CONTAINERS.get(tier.ordinal()).get().defaultBlockState(), InventoryEnergyBlockEntity.class);
    }

    private void tick(TickingBlockEntity block, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            time.setGameTime(time.getGameTime() + 1);
            block.serverTick();
        }
    }

    private void statues() {
        for (DeityType deity : DeityType.values()) {
            DeityStatueBlockEntity statue = statue(pos, deity);
            IEnergyContainer collector = collector(pos.offset(3, 0, 0));
            ItemEntity book = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 2.5D, book(0.0F));
            level.addFreshEntity(book);
            tick(statue, LONG);
            require(statue.getDeity() == deity && collector.getContainedEnergy() > 0 && energy(book.getItem()) > 0,
                "the statue of " + deity + " gave the collector " + collector.getContainedEnergy() + " and the book " + energy(book.getItem()));
            clear();
        }
        require(statue(pos, DeityType.CTHULHU).canWork(), "a statue alone does not work");
        clear();
        BlockPos deep = pos.atY(LevelCompat.bottom(level) + 8);
        BlockState ground = level.getBlockState(deep);
        require(!statue(deep, DeityType.CTHULHU).canWork(), "a statue works without the sky");
        level.setBlockAndUpdate(deep, ground);
    }

    private void charms() {
        DeityStatueBlockEntity statue = statue(pos, DeityType.CTHULHU);
        float plain = statue.getEnergyQuanta();
        require(use("cthulhucharm_power") == 0 && statue.getEnergyQuanta() > plain, "its own charm gives " + statue.getEnergyQuanta());
        float own = statue.getEnergyQuanta();
        require(use("hasturcharm_power") == 1 && statue.manipulator().deity() == DeityType.CTHULHU, "a second charm took over");
        require(use("charm") == 1 && !statue.manipulator().isActive(), "a plain charm did not stop the other one");
        require(use("hasturcharm_power") == 0 && statue.getEnergyQuanta() > plain && statue.getEnergyQuanta() < own,
            "a foreign charm gives " + statue.getEnergyQuanta());
        statue.addTolerance(1);
        require(statue.manipulator().tolerance() == 2, "a charm does not double the tolerance");

        statue.manipulator().collectors().add(pos.offset(3, 0, 0));
        ManipulatorState restored = new ManipulatorState(() -> {});
        restored.load(DataCompat.written(level.registryAccess(), statue.manipulator()::save));
        require(restored.tolerance() == 2 && restored.deity() == DeityType.HASTUR && restored.amplifier() == AmplifierType.POWER
            && restored.collectors().equals(statue.manipulator().collectors()), "a statue forgets its state");
        clear();
    }

    /** Uses an item on the block at the place, and tells how many are left. */
    private int use(String item) {
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id(item)));
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        return stack.getCount();
    }

    private void relays() {
        IEnergyContainer source = collector(pos);
        source.setEnergy(1000.0F);
        BlockState state = EnergyBlocks.ENERGY_RELAYS.get(0).get().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST);
        TickingBlockEntity relay = place(pos.east(), state, TickingBlockEntity.class);
        IEnergyContainer target = container(pos.east(4), EnergyTier.values()[0]);
        tick(relay, 400);
        float received = target.getContainedEnergy();
        float total = source.getContainedEnergy() + ((IEnergyContainer) relay).getContainedEnergy() + received;
        require(received > 0 && Math.abs(total - 1000.0F) < 0.01F, "a relay passed on " + received + " of " + total);
        level.setBlockAndUpdate(pos.east(3), Blocks.STONE.defaultBlockState());
        tick(relay, 400);
        require(target.getContainedEnergy() == received, "a relay sends energy through stone");
        clear();
    }

    private void containers() {
        InventoryEnergyBlockEntity container = container(pos, EnergyTier.values()[EnergyTier.values().length - 1]);
        container.setItem(0, book(60.0F));
        container.setItem(1, book(0.0F));
        tick((TickingBlockEntity) container, 1);
        require(energy(container.getItem(0)) == 40.0F && energy(container.getItem(1)) == 20.0F && container.getContainedEnergy() == 0.0F,
            "a container moved " + energy(container.getItem(1)) + " between its items");

        container.setEnergy(container.getMaxEnergy());
        EnergyContainerMenu shown = new EnergyContainerMenu(1, player.getInventory(), null);
        ((MenuProvider) container).createMenu(1, player.getInventory(), player).setSynchronizer(new Wire(shown));
        require(container.getMaxEnergy() > Short.MAX_VALUE && shown.potentialEnergy() == container.getMaxEnergy()
            && shown.maxPotentialEnergy() == container.getMaxEnergy(),
            "a full container shows " + shown.potentialEnergy() + " of " + shown.maxPotentialEnergy());
        clear();
    }

    /** Carries the numbers of a menu the way the game does, with 16 bits each. */
    private record Wire(AbstractContainerMenu receiver) implements ContainerSynchronizer {
        @Override
        public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> items, ItemStack carried, int[] data) {
            for (int index = 0; index < data.length; index++) receiver.setData(index, (short) data[index]);
        }

        @Override
        public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {}

        @Override
        public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {}

        @Override
        public void sendDataChange(AbstractContainerMenu menu, int index, int value) {
            receiver.setData(index, (short) value);
        }
    }

    /** The biome of the 4 x 4 x 4 blocks around a place. {@code getBiome} blurs the borders between them. */
    private Holder<Biome> cellBiome(BlockPos at) {
        return level.getNoiseBiome(QuartPos.fromBlock(at.getX()), QuartPos.fromBlock(at.getY()), QuartPos.fromBlock(at.getZ()));
    }

    private void depositioner() {
        ChunkPos.rangeClosed(new ChunkPos(pos), 1).forEach(chunk ->
            BiomeMutationCompat.rewriteChunk(level, level.getChunk(chunk.x, chunk.z), biome -> Biomes.PLAINS));
        List<BlockPos> ground = BlockPos.betweenClosedStream(pos.offset(-9, -1, -9), pos.offset(9, -1, 9)).map(BlockPos::immutable).toList();
        ground.forEach(at -> level.setBlock(at, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        EnergyDepositionerBlockEntity depositioner =
            place(pos, EnergyBlocks.ENERGY_DEPOSITIONER.get().defaultBlockState(), EnergyDepositionerBlockEntity.class);
        IEnergyContainer collector = collector(pos.offset(3, 0, 0));

        depositioner.setItem(EnergyDepositionerBlockEntity.SLOT_TABLET, tablet());
        tick(depositioner, EnergyDepositionerBlockEntity.PROCESS_DURATION / 2);
        require(depositioner.getItem(EnergyDepositionerBlockEntity.SLOT_EMPTIED).isEmpty(), "a tablet is empty after half the time");
        tick(depositioner, EnergyDepositionerBlockEntity.PROCESS_DURATION);
        ItemStack emptied = depositioner.removeItemNoUpdate(EnergyDepositionerBlockEntity.SLOT_EMPTIED);
        float released = depositioner.getContainedEnergy() + collector.getContainedEnergy();
        require(!emptied.isEmpty() && !StoneTabletStorage.hasInventory(emptied) && released > 0,
            "a tablet released " + released + " and became " + emptied);

        for (int tablets = 0; tablets < 300; tablets++) {
            depositioner.setItem(EnergyDepositionerBlockEntity.SLOT_TABLET, tablet());
            for (int tick = 0; tick <= EnergyDepositionerBlockEntity.PROCESS_DURATION; tick++) depositioner.processTablet();
            depositioner.removeItemNoUpdate(EnergyDepositionerBlockEntity.SLOT_EMPTIED);
        }
        List<BlockPos> dark = ground.stream().filter(at -> level.getBlockState(at).is(BaseBlocks.DARKSTONE.get())).toList();
        require(!dark.isEmpty() && dark.stream().allMatch(at -> cellBiome(at).is(ACBiomes.IS_DARKLANDS)),
            "300 tablets corrupted " + dark.size() + " columns");

        depositioner.setItem(EnergyDepositionerBlockEntity.SLOT_TABLET, tablet());
        depositioner.processTablet();
        level.removeBlock(pos, false);
        require(level.getEntitiesOfClass(ItemEntity.class, area()).stream().anyMatch(drop -> StoneTabletStorage.hasInventory(drop.getItem())),
            "the tablet at work is gone with its depositioner");
        ground.forEach(at -> level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        clear();
    }

    private ItemStack tablet() {
        NonNullList<ItemStack> contents = NonNullList.withSize(StoneTabletStorage.INVENTORY_SIZE, ItemStack.EMPTY);
        contents.set(0, new ItemStack(Items.COBBLESTONE, 64));
        ItemStack tablet = new ItemStack(TabletItems.STONE_TABLET.get());
        StoneTabletStorage.store(tablet, contents, 1000.0F, level.registryAccess());
        return tablet;
    }

    private void sacrifice() {
        InventoryEnergyBlockEntity altar =
            place(pos, EnergyBlocks.SACRIFICIAL_ALTARS.get(0).get().defaultBlockState(), InventoryEnergyBlockEntity.class);
        Mob pig = creature(EntityType.PIG);
        float worth = pig.getMaxHealth();
        tick((TickingBlockEntity) altar, 2);
        require(pig.hasEffect(MobEffects.GLOWING), "a sacrificial altar marks no pig");
        pig.hurt(level.damageSources().magic(), Float.MAX_VALUE);
        tick((TickingBlockEntity) altar, 1);
        require(altar.getContainedEnergy() == worth, "a dead pig is worth " + altar.getContainedEnergy());
        clear();
    }

    private void idol() {
        IdolOfFadingBlockEntity idol =
            place(pos, EnergyBlocks.IDOL_OF_FADING.get().defaultBlockState(), IdolOfFadingBlockEntity.class);
        idol.setEnergy(IdolOfFadingBlockEntity.MAX_ENERGY);
        idol.summon(level);
        float cost = IdolOfFadingBlockEntity.MAX_ENERGY - idol.getContainedEnergy();
        List<Mob> shadows = level.getEntitiesOfClass(Mob.class, area());
        require(shadows.size() == 1 && (cost == 25.0F || cost == 50.0F || cost == 100.0F), "the idol called " + shadows + " for " + cost);
        clear();
    }

    private void overload(boolean switchedOff) {
        DeityStatueBlockEntity statue = statue(pos, DeityType.AZATHOTH);
        statue.addTolerance(100);
        tick(statue, Manipulation.BEAT);
        boolean struck = !level.getEntitiesOfClass(LightningBolt.class, area()).isEmpty();
        require(struck != switchedOff,
            switchedOff ? "disruptions happen although they are switched off" : "nothing happens when a statue is overloaded");
        clear();
    }

    private void disruptions() {
        require(Disruptions.ALL.stream().map(Disruption::name).collect(Collectors.toSet()).size() == Disruptions.ALL.size(),
            "two disruptions have the same name");
        for (Disruption disruption : Disruptions.ALL) {
            require(Language.getInstance().has("ac.disruption." + disruption.name()), disruption.name() + " has no name");
            happen(disruption.name());
            clear();
        }

        creature(EntityType.PIG).setCustomName(Component.literal("Napoleon"));
        creature(EntityType.HORSE);
        happen("animalCorruption");
        List<Mob> corrupted = level.getEntitiesOfClass(Mob.class, area());
        require(corrupted.size() == 2 && corrupted.stream().anyMatch(mob -> mob.getType() == DemonEntities.EVIL_PIG.get()
                && mob.hasCustomName() && mob.isPersistenceRequired())
            && corrupted.stream().anyMatch(mob -> mob instanceof AbstractHorse && mob.getType() != EntityType.HORSE),
            "a pig and a horse became " + corrupted);
        clear();

        creature(EntityType.CHICKEN);
        happen("sacrificeCorruptionJzahar");
        List<Mob> sacrificed = level.getEntitiesOfClass(Mob.class, area());
        require(sacrificed.size() == 1 && sacrificed.get(0).getType() == GhoulEntities.DEPTHS_GHOUL.get(), "a chicken became " + sacrificed);
        clear();

        happen("spawnShoggoth");
        require(!level.getEntitiesOfClass(LivingEntity.class, surroundings(),
            entity -> entity.getType() == ShoggothEntities.LESSER_SHOGGOTH.get()).isEmpty(), "no shoggoth came");
        clear();

        IEnergyContainer collector = collector(pos.offset(3, 0, 0));
        collector.setEnergy(1000.0F);
        happen("potentialEnergyDrain");
        require(collector.getContainedEnergy() == 750.0F || collector.getContainedEnergy() == 0.0F,
            "the collector kept " + collector.getContainedEnergy());
        clear();
        ItemStack book = book(100.0F);
        player.getInventory().setItem(20, book);
        happen("potentialEnergy");
        require(energy(book) == 90.0F, "the book kept " + energy(book));
        player.getInventory().clearContent();

        LargeFireball fireball = FireballCompat.drop(level, Vec3.atCenterOf(pos.above(40)));
        for (int tick = 0; tick < 30; tick++) fireball.tick();
        require(fireball.getY() < pos.getY() + 30, "a fireball hangs at " + (fireball.getY() - pos.getY()));
        fireball.discard();
        clear();
    }

    private void happen(String name) {
        Disruptions.ALL.stream().filter(disruption -> disruption.name().equals(name)).findFirst().orElseThrow()
            .deed().happen(level, pos, List.of(player));
        player.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 4.5D);
    }

    private Mob creature(EntityType<? extends Mob> type) {
        Mob mob = type.create(level);
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.moveTo(pos.getX() + 2.5D, pos.getY() + 1.0D, pos.getZ() + 2.5D, 0.0F, 0.0F);
        require(level.addFreshEntity(mob), "no place for " + type);
        return mob;
    }

    private static ItemStack book(float energy) {
        ItemStack book = new ItemStack(BookItems.NECRONOMICON.get());
        ((IEnergyContainerItem) book.getItem()).setEnergy(book, energy);
        return book;
    }

    private static float energy(ItemStack stack) {
        return ((IEnergyContainerItem) stack.getItem()).getContainedEnergy(stack);
    }

    private AABB area() {
        return new AABB(pos).inflate(12.0D);
    }

    /** Creatures that a disruption calls may land on the ground far below. */
    private AABB surroundings() {
        return new AABB(pos).inflate(40.0D, 200.0D, 40.0D);
    }

    private void clear() {
        BlockPos.betweenClosed(pos.offset(-6, -6, -6), pos.offset(6, 6, 6)).forEach(at -> {
            if (!level.isEmptyBlock(at)) level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        });
        level.getEntitiesOfClass(Entity.class, surroundings(), entity -> !(entity instanceof Player)).forEach(Entity::discard);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_ENERGY_FAIL " + message);
    }
}
