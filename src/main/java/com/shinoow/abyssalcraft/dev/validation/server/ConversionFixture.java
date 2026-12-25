package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.plague.DreadPlagueSpread;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.ItemNameCompat;
import com.shinoow.abyssalcraft.platform.world.BiomeMutationCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/** Checks what rises where creatures die, and that they still leave their loot. */
public final class ConversionFixture {

    /** Many of the changes are a matter of luck. */
    private static final int ATTEMPTS = 200;

    private ConversionFixture() {}

    public static void run(ServerLevel level) {
        BlockPos pos = LevelCompat.spawnPoint(level).atY(LevelCompat.top(level) - 12);
        DamageSource shadow = ACDamageTypes.source(level, ACDamageTypes.SHADOW);
        expect(level, pos, GhoulEntities.GHOUL.get(), shadow, null, GhoulEntities.SHADOW_GHOUL.get());
        expect(level, pos, EntityType.PIG, shadow, null, CommonEntities.SHADOW_CREATURE.get());
        expect(level, pos, EntityType.COW, shadow, null, CommonEntities.SHADOW_MONSTER.get());
        expect(level, pos, EntityType.ENDERMAN, shadow, null, CommonEntities.SHADOW_BEAST.get());
        DamageSource blow = level.damageSources().generic();
        expect(level, pos, EntityType.SKELETON, blow, ACEffects.ANTIMATTER, AntiEntities.ANTI_SKELETON.get());
        expect(level, pos, EntityType.SKELETON, blow, ACEffects.DREAD_PLAGUE, CommonEntities.DREADLING.get());
        expect(level, pos, EntityType.SQUID, blow, ACEffects.CORALIUM_PLAGUE, CommonEntities.CORALIUM_SQUID.get());
        expect(level, pos, DemonEntities.EVIL_COW.get(), blow, null, DemonEntities.DEMON_COW.get());
        expect(level, pos, AntiEntities.ANTI_GHOUL.get(), ACDamageTypes.source(level, ACDamageTypes.DREAD), null,
            GhoulEntities.OMOTHOL_GHOUL.get());
        expect(level, pos, EntityType.PIG, blow, null, null);
        loot(level, pos, shadow);
        nameTag(level, pos);
        armor(level, pos, shadow);
        land(level, pos);
        System.out.println("RR_CONVERSION_OK");
    }

    private static void expect(ServerLevel level, BlockPos pos, EntityType<? extends Mob> victim, DamageSource source,
                               @Nullable Supplier<MobEffect> effect, @Nullable EntityType<? extends Mob> risen) {
        String change = EntityType.getKey(victim) + " by " + source.getMsgId();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Mob creature = add(level, pos, victim);
            creature.setCustomName(Component.literal("Abc"));
            if (effect != null) creature.addEffect(MobEffectCompat.effectInstance(effect, 600, 0));
            creature.hurt(source, Float.MAX_VALUE);
            // The world only remembers a few named creatures, and another check needs its own.
            NecromancyData.get(level).clearEntry("Abc");
            List<Mob> others = level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(3.0D), mob -> mob != creature);
            creature.discard();
            others.forEach(Entity::discard);
            if (others.isEmpty()) continue;
            require(others.size() == 1 && others.get(0).getType() == risen, change + " became " + others);
            String name = others.get(0) instanceof AntiEntity ? "Cba" : "Abc";
            require(others.get(0).getCustomName().getString().equals(name), change + " is called " + others.get(0).getCustomName());
            return;
        }
        require(risen == null, change + " never changed");
    }

    /** The dread plague changes the land under an infected creature, and none farther away. */
    private static void land(ServerLevel level, BlockPos pos) {
        BlockPos far = pos.offset(0, 0, 12);
        List<LevelChunk> around = LevelCompat.loadChunks(level, pos, 2);
        around.forEach(chunk -> BiomeMutationCompat.rewriteChunk(level, chunk, biome -> Biomes.PLAINS));
        DreadPlagueSpread.tick(level, pos, 1, 99);
        require(level.getBiome(pos).is(Biomes.PLAINS), "the dread plague spreads at the wrong time");
        DreadPlagueSpread.tick(level, pos, 1, 100);
        require(level.getBiome(pos).is(ACBiomes.DREADLANDS) && level.getBiome(far).is(Biomes.PLAINS),
            "the dread plague left " + level.getBiome(pos) + " and " + level.getBiome(far));
        around.forEach(chunk -> BiomeMutationCompat.rewriteChunk(level, chunk, biome -> Biomes.PLAINS));
    }

    private static void loot(ServerLevel level, BlockPos pos, DamageSource source) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Mob cow = add(level, pos, EntityType.COW);
            cow.hurt(source, Float.MAX_VALUE);
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0D));
            require(drops.stream().anyMatch(drop -> drop.getItem().is(Items.BEEF)), "a cow that becomes a shadow drops no beef");
            level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(3.0D)).forEach(Entity::discard);
        }
    }

    private static void nameTag(ServerLevel level, BlockPos pos) {
        ServerPlayer player = PlayerDevCompat.player(level);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        ItemNameCompat.setCustomName(tag, Component.literal("Dinnerbone"));
        player.setItemInHand(InteractionHand.MAIN_HAND, tag);
        Mob cow = add(level, pos, AntiEntities.ANTI_COW.get());
        player.interactOn(cow, InteractionHand.MAIN_HAND);
        cow.discard();
        require("Enobrennid".equals(cow.getName().getString()), "an anti cow is called " + cow.getName().getString());
    }

    /** Full armor, and even resistance, does not help against the damage of the mod. */
    private static void armor(ServerLevel level, BlockPos pos, DamageSource source) {
        Mob zombie = add(level, pos, EntityType.ZOMBIE);
        zombie.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        zombie.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 3));
        zombie.hurt(source, 5.0F);
        zombie.discard();
        require(zombie.getHealth() == zombie.getMaxHealth() - 5.0F, "a shadow took " + (zombie.getMaxHealth() - zombie.getHealth()));
    }

    private static Mob add(ServerLevel level, BlockPos pos, EntityType<? extends Mob> type) {
        Mob creature = MobSpawnCompat.create(type, level);
        creature.setPos(Vec3.atBottomCenterOf(pos));
        creature.setNoGravity(true);
        level.addFreshEntity(creature);
        return creature;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_CONVERSION_FAIL " + message);
    }
}
