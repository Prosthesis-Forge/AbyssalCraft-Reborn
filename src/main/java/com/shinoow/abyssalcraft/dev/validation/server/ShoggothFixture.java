package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.projectile.AcidProjectile;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothKind;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.stream.IntStream;

/** Checks what shoggoths do besides fighting: eating, dissolving with acid and building. */
public final class ShoggothFixture extends StageFixture {

    private ShoggothFixture(ServerLevel level) {
        super(level);
    }

    public static void run(ServerLevel level) {
        ShoggothFixture fixture = new ShoggothFixture(level);
        fixture.clean(fixture::food);
        fixture.clean(fixture::spray);
        fixture.clean(fixture::spit);
        fixture.clean(fixture::monolith);
        fixture.clean(fixture::gap);
        System.out.println("RR_SHOGGOTH_OK");
    }

    private void food() {
        Shoggoth lesser = add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos);
        require(lesser.kind() == ShoggothKind.OVERWORLD, "a shoggoth of the overworld is " + lesser.kind());
        load(lesser, tag -> tag.putInt("ShoggothType", ShoggothKind.SHADOW.ordinal()));
        lesser.onKill(add(EntityType.ZOMBIE, pos.east(6)));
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

    /** A small one makes itself flat to pass a hole one block high, and gets up behind it. */
    private void gap() {
        for (int side = -FLOOR; side <= FLOOR; side++) {
            for (int up = side == 0 ? 1 : 0; up < 5; up++) {
                change(pos.offset(4, up, side), Blocks.OBSIDIAN);
            }
        }
        Shoggoth lesser = add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos);
        Mob cow = add(EntityType.COW, pos.east(9));
        cow.setNoAi(true);
        lesser.setTarget(cow);
        boolean flat = false;
        for (int tick = 0; tick < 600 && (lesser.getX() < pos.getX() + 5.5D || lesser.isFlat()); tick++) {
            tick(lesser, 1);
            flat |= lesser.isFlat();
        }
        require(flat && !lesser.isFlat() && lesser.getX() >= pos.getX() + 5.5D, "a lesser shoggoth does not pass a low gap: it is at "
            + lesser.position() + ", was flat: " + flat + ", is flat: " + lesser.isFlat());
    }

    private void eat(Shoggoth shoggoth, int cows) {
        for (int cow = 0; cow < cows; cow++) shoggoth.onKill(add(EntityType.COW, pos.east(6)));
        tick(shoggoth, 70);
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
        require(DamageCompat.hurt(shoggoth, level.damageSources().inWall(), 1.0F), "a shoggoth in a wall takes no damage");
        require(level.isEmptyBlock(top.west()) && !level.isEmptyBlock(pos.west()), "acid dissolved the wrong layer");
        require(!level.isEmptyBlock(top.north()) && !level.isEmptyBlock(top.south()) && !level.isEmptyBlock(top.south().west()),
            "acid dissolved obsidian, a chest or a monolith");
        require(victim.getHealth() < victim.getMaxHealth(), "acid did not burn a creature next to the shoggoth");
        require(helmet.getDamageValue() >= 8 && boots.getDamageValue() == 0,
            "acid wore off " + helmet.getDamageValue() + " of iron and " + boots.getDamageValue() + " of ethaxium");
        level.setBlockAndUpdate(pos, BaseBlocks.MONOLITH_STONE.get().defaultBlockState());
        DamageCompat.endCooldown(shoggoth);
        require(!DamageCompat.hurt(shoggoth, level.damageSources().inWall(), 1.0F), "a monolith hurts the shoggoth inside");
        require(!DamageCompat.hurt(shoggoth, level.damageSources().cactus(), 1.0F), "a cactus hurts a shoggoth");
    }

    /** One drop of acid melts one block and is gone. */
    private void spit() {
        for (int distance = 4; distance < 8; distance++) level.setBlockAndUpdate(pos.above().east(distance), Blocks.DIRT.defaultBlockState());
        Shoggoth between = add(ShoggothEntities.LESSER_SHOGGOTH.get(), pos.east(2));
        AcidProjectile acid = MobSpawnCompat.create(ProjectileEntities.ACID_PROJECTILE.get(), level);
        acid.absMoveTo(pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D);
        acid.shoot(1.0D, 0.05D, 0.0D, 1.0F, 0.0F);
        level.addFreshEntity(acid);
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
        require(hasMonolith(), "four shoggoths built no monolith: " + builders.stream()
            .map(builder -> builder.position() + " after " + builder.getTarget()).toList());
        require(BlockPos.betweenClosedStream(pos.offset(-FLOOR, 0, -FLOOR), pos.offset(FLOOR, 0, FLOOR))
            .anyMatch(place -> level.getBlockState(place).is(ShoggothBlocks.SHOGGOTH_OOZE.get())), "four shoggoths left no ooze");
    }

    private boolean hasMonolith() {
        return BlockPos.betweenClosedStream(pos.offset(-FLOOR, 3, -FLOOR), pos.offset(FLOOR, 3, FLOOR))
            .anyMatch(place -> level.getBlockState(place).is(BaseBlocks.MONOLITH_STONE.get()));
    }

    private List<Shoggoth> shoggoths() {
        return level.getEntitiesOfClass(Shoggoth.class, new AABB(pos).inflate(24.0D), Entity::isAlive);
    }

    private long count(EntityType<Shoggoth> type) {
        return shoggoths().stream().filter(shoggoth -> shoggoth.getType() == type).count();
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_SHOGGOTH_FAIL " + message);
    }
}
