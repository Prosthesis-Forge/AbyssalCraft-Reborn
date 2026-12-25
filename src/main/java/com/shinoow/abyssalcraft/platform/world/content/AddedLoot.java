package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

//? if >=1.21 {
/*import com.mojang.serialization.MapCodec;
*///?}

//? if >=26.4 {
/*import net.minecraft.core.Holder;
import java.util.Optional;
*///?}

//? if forge {
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
//?} else {
/*import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
*///?}

/** Adds what a loot table of the mod gives to the loot of other tables, unless the option for it is off. */
public final class AddedLoot extends LootModifier {

    public static final String TYPE = "added_loot";

    //? if forge {
    public static final Codec<AddedLoot> CODEC = RecordCodecBuilder.create(instance -> codecStart(instance)
        .and(ResourceLocation.CODEC.fieldOf("table").forGetter(loot -> loot.table)).apply(instance, AddedLoot::new));
    public static final ModRegistrar<Codec<? extends IGlobalLootModifier>> MODIFIERS =
        ModRegistrar.of(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.MOD_ID);
    //?} else {
    /*public static final MapCodec<AddedLoot> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
        .and(ResourceLocation.CODEC.fieldOf("table").forGetter(loot -> loot.table)).apply(instance, AddedLoot::new));
    public static final ModRegistrar<MapCodec<? extends IGlobalLootModifier>> MODIFIERS =
        ModRegistrar.of(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ModInfo.MOD_ID);
    *///?}

    static {
        MODIFIERS.register(TYPE, () -> CODEC);
    }

    private final ResourceLocation table;

    private AddedLoot(/*? if >=26.4 {*//*Optional<Holder<LootItemCondition>>*//*?} else {*/LootItemCondition[]/*?}*/ conditions,
                      /*? if >=26.1 {*//*int priority, *//*?}*/ResourceLocation table) {
        super(conditions/*? if >=26.1 {*//*, priority*//*?}*/);
        this.table = table;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!ACConfig.lootTableContent.get()) return loot;
        //? if forge {
        LootTable added = context.getResolver().getLootTable(table);
        //?} else {
        /*ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, table);
        LootTable added = context.getResolver().get(/^? if <26.1 {^/Registries.LOOT_TABLE, /^?}^/key)
            .map(holder -> holder.value()).orElse(LootTable.EMPTY);
        *///?}
        added.getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), loot::add));
        return loot;
    }

    @Override
    //? if forge {
    public Codec<? extends IGlobalLootModifier> codec() {
    //?} else {
    /*public MapCodec<? extends IGlobalLootModifier> codec() {
    *///?}
        return CODEC;
    }
}
