package com.shinoow.abyssalcraft.dev.validation.server;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.projectile.AcidProjectile;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothKind;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Checks what shoggoths do besides fighting: eating, dissolving with acid and building. */
public final class ShoggothFixture {

    private static final int FLOOR = 14;

    private final ServerLevel level;
    /** The middle of a stone floor high above the ground. */
    private final BlockPos pos;
    private final List<Entity> guests = new ArrayList<>();

    private ShoggothFixture(ServerLevel level) {
        this.level = level;
        pos = new BlockPos(360, LevelCompat.top(level) - 40, 328);
    }

    public static void run(ServerLevel level) {
        ShoggothFixture fixture = new ShoggothFixture(level);
        fixture.clean(fixture::food);
        fixture.clean(fixture::spray);
        fixture.clean(fixture::spit);
        fixture.clean(fixture::monolith);
        System.out.println("RR_SHOGGOTH_OK");
    }

    private void clean(Runnable check) {
        fill(-1, -1, Blocks.STONE);
        try {
            check.run();
        } finally {
            guests.forEach(Entity::discard);
            shoggoths().forEach(Entity::discard);
            guests.clear();
            fill(-1, 16, Blocks.AIR);
        }
    }

    private void fill(int from, int to, Block block) {
        BlockPos.betweenClosed(pos.offset(-FLOOR, from, -FLOOR), pos.offset(FLOOR, to, FLOOR))
            .forEach(place -> level.setBlock(place, block.defaultBlockState(), Block.UPDATE_CLIENTS));
    }

    private void food() {
        Shoggoth lesser = add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos);
        require(lesser.kind() == ShoggothKind.OVERWORLD, "a shoggoth of the overworld is " + lesser.kind());
        load(lesser, tag -> tag.putInt("ShoggothType", ShoggothKind.SHADOW.ordinal()));
        lesser.killedEntity(level, add(EntityType.ZOMBIE, pos.east(6)));
        eat(lesser, 1);
        require(!lesser.isRemoved(), "a lesser shoggoth grew after one cow");
        eat(lesser, 1);
        List<Shoggoth> grown = shoggoths();
        require(lesser.isRemoved() && grown.size() == 1 && grown.get(0).getType() == ShoggothEntities.SHOGGOTH.get()
            && grown.get(0).kind() == ShoggothKind.SHADOW, "two cows turned a lesser shoggoth into " + grown);
        eat(grown.get(0), 2);
        require(count(ShoggothEntities.LESSER_SHOGGOTH.get()) == 1 && shoggoths().size() == 2
            && shoggoths().stream().allMatch(shoggoth -> shoggoth.kind() == ShoggothKind.SHADOW),
            "a shoggoth gave birth to " + shoggoths());
    }

    private void eat(Shoggoth shoggoth, int cows) {
        for (int cow = 0; cow < cows; cow++) shoggoth.killedEntity(level, add(EntityType.COW, pos.east(6)));
        tick(shoggoth, 20);
    }

    private void spray() {
        Shoggoth shoggoth = add(ShoggothEntities.SHOGGOTH.get(), pos);
        LivingEntity victim = add(EntityType.HUSK, pos.east());
        ItemStack boots = new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id("ethaxium_boots")));
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        victim.setItemSlot(EquipmentSlot.FEET, boots);
        victim.setItemSlot(EquipmentSlot.HEAD, helmet);
        BlockPos top = pos.above();
        level.setBlockAndUpdate(top.west(), Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(top.north(), Blocks.OBSIDIAN.defaultBlockState());
        level.setBlockAndUpdate(top.south(), Blocks.CHEST.defaultBlockState());
        level.setBlockAndUpdate(top.south().west(), BaseBlocks.MONOLITH_STONE.get().defaultBlockState());
        level.setBlockAndUpdate(pos.west(), Blocks.DIRT.defaultBlockState());
        require(shoggoth.hurt(level.damageSources().inWall(), 1.0F), "a shoggoth in a wall takes no damage");
        require(level.isEmptyBlock(top.west()) && !level.isEmptyBlock(pos.west()), "acid dissolved the wrong layer");
        require(!level.isEmptyBlock(top.north()) && !level.isEmptyBlock(top.south()) && !level.isEmptyBlock(top.south().west()),
            "acid dissolved obsidian, a chest or a monolith");
        require(victim.getHealth() < victim.getMaxHealth(), "acid did not burn a creature next to the shoggoth");
        require(helmet.getDamageValue() >= 8 && boots.getDamageValue() == 0,
            "acid wore off " + helmet.getDamageValue() + " of iron and " + boots.getDamageValue() + " of ethaxium");
        level.setBlockAndUpdate(pos, BaseBlocks.MONOLITH_STONE.get().defaultBlockState());
        shoggoth.invulnerableTime = 0;
        require(!shoggoth.hurt(level.damageSources().inWall(), 1.0F), "a monolith hurts the shoggoth inside");
        require(!shoggoth.hurt(level.damageSources().cactus(), 1.0F), "a cactus hurts a shoggoth");
    }

    /** One drop of acid melts one block and is gone. */
    private void spit() {
        for (int distance = 4; distance < 8; distance++) level.setBlockAndUpdate(pos.above().east(distance), Blocks.DIRT.defaultBlockState());
        Shoggoth between = add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos.east(2));
        AcidProjectile acid = ProjectileEntities.ACID_PROJECTILE.get().create(level);
        acid.moveTo(pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D);
        acid.shoot(1.0D, 0.05D, 0.0D, 1.0F, 0.0F);
        level.addFreshEntity(acid);
        guests.add(acid);
        tick(acid, 20);
        long left = IntStream.range(4, 8).filter(distance -> !level.isEmptyBlock(pos.above().east(distance))).count();
        require(acid.isRemoved() && left == 3, "a drop of acid left " + left + " of four blocks, gone: " + acid.isRemoved());
        require(between.getHealth() == between.getMaxHealth(), "acid burnt a shoggoth");
    }

    private void monolith() {
        List<Shoggoth> builders = List.of(add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos),
            add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos.east(3)), add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos.west(3)),
            add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos.south(3)));
        load(builders.get(0), tag -> tag.putInt("MonolithTimer", 1_000_000));
        for (int tick = 0; tick < 1200 && !hasMonolith(); tick++) for (Shoggoth builder : builders) tick(builder, 1);
        require(hasMonolith(), "four shoggoths built no monolith");
        require(BlockPos.betweenClosedStream(pos.offset(-FLOOR, 0, -FLOOR), pos.offset(FLOOR, 0, FLOOR))
            .anyMatch(place -> level.getBlockState(place).is(ShoggothBlocks.SHOGGOTH_OOZE.get())), "four shoggoths left no ooze");
    }

    private boolean hasMonolith() {
        return BlockPos.betweenClosedStream(pos.offset(-FLOOR, 3, -FLOOR), pos.offset(FLOOR, 3, FLOOR))
            .anyMatch(place -> level.getBlockState(place).is(BaseBlocks.MONOLITH_STONE.get()));
    }

    private static void tick(Entity entity, int ticks) {
        for (int tick = 0; tick < ticks && !entity.isRemoved(); tick++) {
            entity.tickCount++;
            entity.tick();
        }
    }

    private static void load(Entity entity, Consumer<CompoundTag> change) {
        CompoundTag tag = new CompoundTag();
        entity.saveWithoutId(tag);
        change.accept(tag);
        entity.load(tag);
    }

    private List<Shoggoth> shoggoths() {
        return level.getEntitiesOfClass(Shoggoth.class, new AABB(pos).inflate(24.0D), Entity::isAlive);
    }

    private long count(EntityType<Shoggoth> type) {
        return shoggoths().stream().filter(shoggoth -> shoggoth.getType() == type).count();
    }

    private <T extends Mob> T add(EntityType<T> type, BlockPos place) {
        T creature = type.create(level);
        creature.setPos(place.getX() + 0.5D, place.getY(), place.getZ() + 0.5D);
        level.addFreshEntity(creature);
        guests.add(creature);
        return creature;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_SHOGGOTH_FAIL " + message);
    }
}
