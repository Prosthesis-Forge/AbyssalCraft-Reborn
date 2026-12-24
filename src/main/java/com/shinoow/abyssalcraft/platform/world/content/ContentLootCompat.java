package com.shinoow.abyssalcraft.platform.world.content;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
//? if >=1.21 {
/*import com.mojang.serialization.MapCodec;
*///?}
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

//? if forge {
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
//?} else {
/*import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
*///?}

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;

/** Adds materials of the mod to the chests of vanilla dungeons and mineshafts. */
public final class ContentLootCompat {

    //? if forge {
    public static final ModRegistrar<Codec<? extends IGlobalLootModifier>> MODIFIERS = registrar();
    public static final Supplier<Codec<VanillaChestLootModifier>> VANILLA_CHESTS =
        MODIFIERS.register("vanilla_chests", () -> VanillaChestLootModifier.CODEC);
    //?} else {
    /*public static final ModRegistrar<MapCodec<? extends IGlobalLootModifier>> MODIFIERS = registrar();
    public static final Supplier<MapCodec<VanillaChestLootModifier>> VANILLA_CHESTS =
        MODIFIERS.register("vanilla_chests", () -> VanillaChestLootModifier.CODEC);
    *///?}

    private ContentLootCompat() {}

    //? if forge {
    private static ModRegistrar<Codec<? extends IGlobalLootModifier>> registrar() {
        return ModRegistrar.of(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.MOD_ID);
    }
    //?} else {
    /*private static ModRegistrar<MapCodec<? extends IGlobalLootModifier>> registrar() {
        return ModRegistrar.of(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.MOD_ID);
    }
    *///?}

    public static final class VanillaChestLootModifier extends LootModifier {

        //? if forge {
        static final Codec<VanillaChestLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance).apply(instance, VanillaChestLootModifier::new));
        //?} else {
        /*static final MapCodec<VanillaChestLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, VanillaChestLootModifier::new));
        *///?}
        private static final ResourceLocation[] ITEMS = {
            ACRef.id("abyssalnite_ingot"), ACRef.id("coralium_gem"), ACRef.id("shadow_fragment")
        };

        private VanillaChestLootModifier(LootItemCondition[] conditions) {
            super(conditions);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot,
                                                      LootContext context) {
            if (!ACConfig.lootTableContent.get() || context.getRandom().nextInt(4) != 0) {
                return generatedLoot;
            }
            ResourceLocation id = ITEMS[context.getRandom().nextInt(ITEMS.length)];
            BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                generatedLoot.add(new ItemStack(item, 1 + context.getRandom().nextInt(3))));
            return generatedLoot;
        }

        @Override
        //? if forge {
        public Codec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
        //?} else {
        /*public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
        *///?}
    }
}