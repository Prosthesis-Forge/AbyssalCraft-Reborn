package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.ritual.AltarStone;
import com.shinoow.abyssalcraft.content.ritual.Ritual;
import com.shinoow.abyssalcraft.content.ritual.Ritual.Kind;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarFormation;
import com.shinoow.abyssalcraft.content.ritual.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.ritual.Rituals;
import com.shinoow.abyssalcraft.content.ritual.behavior.BiomeRitualTasks;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlockEntity;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.dev.LevelDevCompat;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.world.BiomeMutationCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Map;

/** Holds rituals like a player: with the offerings of the book on a real altar and a Necronomicon in the hand. */
public final class RitualFixture {

    private static final float ENERGY = 100000.0F;
    private static final int LONGEST = 200;

    private final ServerLevel level;
    private final BlockPos pos;
    private final ServerPlayer player;
    private final ItemStack book = new ItemStack(BookItems.ABYSSALNOMICON.get());
    private int held;

    private RitualFixture(ServerLevel level) {
        this.level = level;
        pos = LevelCompat.spawnPoint(level).offset(48, 0, 48).atY(180);
        player = PlayerDevCompat.player(level);
        player.absMoveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 1.5D);
        LevelCompat.requestChunks(level, pos);
        LevelCompat.loadChunks(level, pos, 5);
    }

    public static void run(MinecraftServer server) {
        for (Ritual ritual : Rituals.ALL) {
            Ritual found = Rituals.find(ritual.layout().stream().map(Requirement::example).toList(), middle(ritual),
                ritual.book(), ritual.dimension() == null ? Level.OVERWORLD : ritual.dimension());
            require(found == ritual, "the offerings of " + ritual.id() + " begin " + (found == null ? "nothing" : found.id()));
        }
        int held = 0;
        try (ConfigSwitch quiet = new ConfigSwitch(ACConfig.no_disruptions, value -> ACConfig.no_disruptions = value)) {
            quiet.set(true);
            for (ServerLevel level : server.getAllLevels()) {
                RitualFixture fixture = new RitualFixture(level);
                fixture.makeItems();
                if (level == server.overworld()) {
                    fixture.failures();
                    fixture.enchant();
                    fixture.creatures();
                    fixture.biomes();
                    fixture.places();
                }
                fixture.player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                fixture.player.getInventory().clearContent();
                held += fixture.held;
            }
        }
        System.out.println("RR_RITUALS_OK rituals=" + Rituals.ALL.size() + " held=" + held);
    }

    private void makeItems() {
        for (Ritual ritual : Rituals.ALL) {
            if (ritual.result() == null || (ritual.dimension() == null ? Level.OVERWORLD : ritual.dimension()) != level.dimension()) continue;
            RitualAltarBlockEntity altar = hold(ritual, middle(ritual), offerings(ritual));
            if (ritual.kind() == Kind.TRANSFORMATION) {
                RitualAltarFormation.PEDESTAL_OFFSETS.forEach(offset -> require(ritual.result().equals(id(pedestal(offset).getOffering())),
                    ritual.id() + " left " + pedestal(offset).getOffering()));
            } else {
                require(ritual.result().equals(id(altar.getCenterItem())), ritual.id() + " made " + altar.getCenterItem());
            }
        }
    }

    private void failures() {
        Ritual ritual = Rituals.get("oblivion_catalyst");
        RitualAltarBlockEntity altar = prepare(middle(ritual), offerings(ritual));
        altar.tryRitual(player, InteractionHand.MAIN_HAND);
        require(!altar.isPerformingRitual(), "a ritual began without its sacrifice");
        Mob cow = creature(EntityType.COW);
        energy().setEnergy(book, ritual.energy() - 1.0F);
        altar.tryRitual(player, InteractionHand.MAIN_HAND);
        require(!altar.isPerformingRitual() && !pedestal(RitualAltarFormation.PEDESTAL_OFFSETS.get(0)).getOffering().isEmpty(),
            "a ritual began without enough energy");
        energy().setEnergy(book, ENERGY);
        altar.tryRitual(player, InteractionHand.MAIN_HAND);
        require(altar.isPerformingRitual() && altar.takeCenterItem().isEmpty(), "the item can be taken out of a ritual");
        for (int tick = 0; tick < LONGEST; tick++) tick(altar);
        require(!altar.isPerformingRitual() && altar.getCenterItem().is(Items.ENDER_EYE), "a ritual worked although its sacrifice lives");
        cow.discard();

        Ritual weather = Rituals.get("weather");
        altar = prepare(ItemStack.EMPTY, offerings(weather));
        altar.tryRitual(player, InteractionHand.MAIN_HAND);
        level.removeBlock(pos.offset(RitualAltarFormation.PEDESTAL_OFFSETS.get(0)), false);
        tick(altar);
        require(!altar.isPerformingRitual(), "a ritual went on without a pedestal");
    }

    private void enchant() {
        ResourceLocation sharpness = ACRef.vanilla("sharpness");
        ItemStack page = EnchantmentDataCompat.apply(new ItemStack(Items.ENCHANTED_BOOK), Map.of(sharpness, 1), level.registryAccess());
        RitualAltarBlockEntity altar = hold(Rituals.get("mass_enchanting"), new ItemStack(Items.DIAMOND_SWORD),
            RitualAltarFormation.PEDESTAL_OFFSETS.stream().map(offset -> page.copy()).toList());
        int expected = Math.min(Ritual.PEDESTALS, ACConfig.enchantmentMaxLevel.get());
        require(Integer.valueOf(expected).equals(EnchantmentDataCompat.read(altar.getCenterItem()).get(sharpness)),
            "eight books of sharpness gave " + EnchantmentDataCompat.read(altar.getCenterItem()));
    }

    private void creatures() {
        hold("summon_sacthoth");
        require(count(BossEntities.SACTHOTH.get()) == 1, "Sacthoth did not come");
        clear();

        creature(EntityType.COW);
        creature(EntityType.COW);
        hold("breeding");
        require(count(EntityType.COW) == 3, "two cows became " + count(EntityType.COW));
        clear();

        creature(CommonEntities.DREAD_SPAWN.get());
        hold("dread_spawn");
        require(count(CommonEntities.DREAD_SPAWN.get()) == 2, "the dread spawn is not doubled");
        clear();

        Mob pig = creature(EntityType.PIG);
        hold("coralium_plague_aoe");
        hold("dread_plague_aoe");
        hold("antimatter_aoe");
        require(MobEffectCompat.hasEffect(pig, ACEffects.CORALIUM_PLAGUE) && MobEffectCompat.hasEffect(pig, ACEffects.DREAD_PLAGUE)
            && MobEffectCompat.hasEffect(pig, ACEffects.ANTIMATTER), "the pig stayed healthy");
        require(!MobEffectCompat.hasEffect(player, ACEffects.CORALIUM_PLAGUE), "the leader of the ritual got the plague");
        clear();
    }

    private void biomes() {
        cover(Biomes.PLAINS);
        LevelCompat.setWeather(level, 6000, false, false);
        hold("weather");
        require(LevelDevCompat.isRaining(level), "it does not rain");
        LevelCompat.setWeather(level, 6000, false, false);

        change(Kind.CORRUPTION, Biomes.PLAINS, Blocks.STONE, BaseBlocks.DARKSTONE.get());
        require(ACRef.of(biome()).getNamespace().equals(ACRef.id("").getNamespace()), "corruption left " + ACRef.of(biome()));
        change(Kind.CLEANSING, null, BaseBlocks.DARKSTONE.get(), Blocks.STONE);
        require(biome() == Biomes.PLAINS, "cleansing left " + ACRef.of(biome()));
        change(Kind.PURGING, ACBiomes.DREADLANDS, Blocks.STONE, DecoBlocks.CALCIFIED_STONE.get());
        require(biome() == ACBiomes.PURGED, "purging left " + ACRef.of(biome()));
        change(Kind.INFESTING, Biomes.SWAMP, Blocks.STONE, Blocks.STONE);
        require(biome() == ACBiomes.CORALIUM_INFESTED_SWAMP, "infesting left " + ACRef.of(biome()));
        cover(Biomes.PLAINS);
        BiomeMutationCompat.rewriteChunk(level, level.getChunkAt(pos), key -> ACBiomes.DREADLANDS);
        change(Kind.CURING, null, Blocks.STONE, Blocks.STONE);
        require(biome() == Biomes.PLAINS, "curing left " + ACRef.of(biome()));

        BlockPos far = pos.offset(100000, 0, 0);
        BiomeRitualTasks tasks = BiomeRitualTasks.get(level);
        int left = tasks.size();
        tasks.add(Kind.PURGING, level, far, 3);
        int waiting = tasks.size();
        for (int tick = 0; tick < waiting; tick++) BiomeRitualTasks.tick(level.getServer());
        require(waiting > left && tasks.size() == waiting && !level.getChunkSource().hasChunk(far.getX() >> 4, far.getZ() >> 4),
            "a ritual loads land that nobody sees");
    }

    /** Lets a ritual change the land around, which has the given biome, and looks at one block of it. */
    private void change(Kind kind, ResourceKey<Biome> land, Block before, Block after) {
        if (land != null) cover(land);
        level.setBlockAndUpdate(pos, before.defaultBlockState());
        require(BiomeRitualTasks.canStart(kind, level, pos), "no land for " + kind);
        BiomeRitualTasks tasks = BiomeRitualTasks.get(level);
        // The restarted world still remembers the land that the first run left waiting.
        int left = tasks.size();
        tasks.add(kind, level, pos, 3);
        for (int tick = 0; tick < LONGEST && tasks.size() > left; tick++) BiomeRitualTasks.tick(level.getServer());
        require(tasks.size() == left, kind + " did not finish");
        require(level.getBlockState(pos).is(after), kind + " made " + level.getBlockState(pos));
        level.removeBlock(pos, false);
    }

    private void cover(ResourceKey<Biome> land) {
        LevelCompat.loadChunks(level, pos, 3).forEach(chunk ->
            BiomeMutationCompat.rewriteChunk(level, chunk, key -> land));
    }

    private ResourceKey<Biome> biome() {
        return level.getBiome(pos).unwrapKey().orElseThrow();
    }

    private void places() {
        hold("house");
        require(level.getBlockState(pos).is(BlockTags.STAIRS) && !level.isEmptyBlock(pos.north()), "no house stands behind the altar");
        hold("portal");
        require(level.getBlockEntity(pos) instanceof PortalAnchorBlockEntity, "no portal opened");
        require(level.getBlockState(pos.offset(RitualAltarFormation.PEDESTAL_OFFSETS.get(0))).is(EnergyBlocks.MONOLITH_PILLAR.get()),
            "the pedestals are no pillars");
        require(player.getInventory().contains(middle(Rituals.get("portal"))), "the key is gone");
        level.removeBlock(pos, false);
    }

    private void hold(String id) {
        Ritual ritual = Rituals.get(id);
        hold(ritual, middle(ritual), offerings(ritual));
    }

    /** Holds a ritual to its end and checks what it cost. */
    private RitualAltarBlockEntity hold(Ritual ritual, ItemStack middle, List<ItemStack> offerings) {
        RitualAltarBlockEntity altar = prepare(middle, offerings);
        Mob victim = ritual.sacrifice() ? creature(EntityType.CHICKEN) : null;
        altar.tryRitual(player, InteractionHand.MAIN_HAND);
        require(altar.isPerformingRitual(), ritual.id() + " did not begin in " + ACRef.of(level.dimension()));
        for (int tick = 0; tick < LONGEST && altar.isPerformingRitual(); tick++) {
            tick(altar);
            if (victim != null && tick == 2) DamageCompat.kill(victim);
        }
        float used = ENERGY - energy().getContainedEnergy(book);
        require(!altar.isPerformingRitual() && Math.abs(used - ritual.energy()) < 0.1F, ritual.id() + " used " + used);
        if (victim != null) victim.discard();
        held++;
        return altar;
    }

    private RitualAltarBlockEntity prepare(ItemStack middle, List<ItemStack> offerings) {
        RitualAltarFormation.place(level, pos, AltarStone.COBBLESTONE);
        for (int index = 0; index < offerings.size(); index++) {
            pedestal(RitualAltarFormation.PEDESTAL_OFFSETS.get(index)).setOffering(offerings.get(index).copy());
        }
        RitualAltarBlockEntity altar = (RitualAltarBlockEntity) level.getBlockEntity(pos);
        altar.setCenterItem(middle);
        energy().setEnergy(book, ENERGY);
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        return altar;
    }

    private void tick(RitualAltarBlockEntity altar) {
        altar.serverTick();
    }

    private IEnergyContainerItem energy() {
        return (IEnergyContainerItem) book.getItem();
    }

    private RitualPedestalBlockEntity pedestal(BlockPos offset) {
        return (RitualPedestalBlockEntity) level.getBlockEntity(pos.offset(offset));
    }

    private static List<ItemStack> offerings(Ritual ritual) {
        return ritual.layout().stream().map(Requirement::example).toList();
    }

    private static ItemStack middle(Ritual ritual) {
        return ritual.middle() == Requirement.ANYTHING ? new ItemStack(Items.DIAMOND) : ritual.middle().example();
    }

    private static ResourceLocation id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    private Mob creature(EntityType<? extends Mob> type) {
        Mob mob = MobSpawnCompat.create(type, level);
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.absMoveTo(pos.getX() + 1.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
        require(level.addFreshEntity(mob), "no place for " + type);
        return mob;
    }

    private int count(EntityType<?> type) {
        return level.getEntities(type, area(), Entity::isAlive).size();
    }

    private void clear() {
        level.getEntitiesOfClass(Mob.class, area()).forEach(Entity::discard);
    }

    private AABB area() {
        return new AABB(pos).inflate(20.0D);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_RITUALS_FAIL " + message);
    }
}
