package com.shinoow.abyssalcraft.platform.equipment;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.equipment.client.ArmorClientCompat;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Locale;
import java.util.function.Consumer;

//? if forge {
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
//?} else {
/*import software.bernie.geckolib.animatable.client.GeoRenderProvider;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
*///?} else {
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
//?}

//? if >=1.21 {
/*import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import java.util.List;
import java.util.Map;
*///?}

/** Armor and what it is made of. */
public final class ArmorCompat {

    public enum Visual {
        STANDARD,
        DEPTHS,
        DREADIUM_SAMURAI
    }

    /** The pieces of a set in the order in which they are registered. */
    public enum Part {

        HELMET(11), CHESTPLATE(16), LEGGINGS(15), BOOTS(13);

        private final int durability;

        Part(int durability) {
            this.durability = durability;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        /*? if >=26.1 {*//*ArmorType*//*?} else {*/ArmorItem.Type/*?}*/ vanilla() {
            return /*? if >=26.1 {*//*ArmorType*//*?} else {*/ArmorItem.Type/*?}*/.valueOf(name());
        }
    }

    /**
     * What a set is made of. The durability is multiplied for each piece, and the items in the tag {@code repairs/<name>}
     * mend it.
     */
    public record Material(String name, int durability, int boots, int leggings, int chestplate, int helmet, int enchantValue,
                           float toughness, Visual visual) {

        private int defense(Part part) {
            return switch (part) {
                case HELMET -> helmet;
                case CHESTPLATE -> chestplate;
                case LEGGINGS -> leggings;
                case BOOTS -> boots;
            };
        }

        //? if >=26.1 {
        /*private ArmorMaterial vanilla() {
            return new ArmorMaterial(durability, Map.of(ArmorType.HELMET, helmet, ArmorType.CHESTPLATE, chestplate, ArmorType.LEGGINGS, leggings,
                ArmorType.BOOTS, boots), enchantValue, SoundEvents.ARMOR_EQUIP_IRON, toughness, 0.0F, ToolCompat.repairs(name),
                ResourceKey.create(EquipmentAssets.ROOT_ID, ACRef.id(name)));
        }
        *///?} else if >=1.21 {
        /*private ArmorMaterial vanilla() {
            return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, helmet, ArmorItem.Type.CHESTPLATE, chestplate,
                ArmorItem.Type.LEGGINGS, leggings, ArmorItem.Type.BOOTS, boots), enchantValue, SoundEvents.ARMOR_EQUIP_IRON,
                () -> Ingredient.of(ToolCompat.repairs(name)), List.of(new ArmorMaterial.Layer(ACRef.id(name))), toughness, 0.0F);
        }
        *///?} else {
        private ArmorMaterial vanilla() {
            return new ArmorMaterial() {
                @Override public int getDurabilityForType(ArmorItem.Type type) { return part(type).durability * durability; }
                @Override public int getDefenseForType(ArmorItem.Type type) { return defense(part(type)); }
                @Override public int getEnchantmentValue() { return enchantValue; }
                @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
                @Override public Ingredient getRepairIngredient() { return Ingredient.of(ToolCompat.repairs(name)); }
                @Override public String getName() { return ModInfo.MOD_ID + ":" + name; }
                @Override public float getToughness() { return toughness; }
                @Override public float getKnockbackResistance() { return 0.0F; }
            };
        }

        private static Part part(ArmorItem.Type type) {
            return Part.valueOf(type.name());
        }
        //?}
    }

    private ArmorCompat() {}

    public static Item piece(Material material, Part part, Item.Properties properties) {
        return material.visual() == Visual.DREADIUM_SAMURAI ? new SamuraiPiece(material, part, properties)
            : new Piece(material, part, properties);
    }

    /** One piece of armor of the mod. */
    public static class Piece extends /*? if >=26.1 {*//*Item*//*?} else {*/ArmorItem/*?}*/ {

        private final Material material;

        private Piece(Material material, Part part, Item.Properties properties) {
            //? if >=26.1 {
            /*super(properties.humanoidArmor(material.vanilla(), part.vanilla()));
            *///?} else if >=1.21 {
            /*super(Holder.direct(material.vanilla()), part.vanilla(),
                properties.durability(part.vanilla().getDurability(material.durability())));
            *///?} else {
            super(material.vanilla(), part.vanilla(), properties);
            //?}
            this.material = material;
        }

        public Visual visual() {
            return material.visual();
        }
    }

    /** A piece of the samurai armor, which has a model of its own. */
    public static final class SamuraiPiece extends Piece implements GeoItem {

        private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

        private SamuraiPiece(Material material, Part part, Item.Properties properties) {
            super(material, part, properties);
        }

        //? if forge {
        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            if (Platform.isPhysicalClient()) consumer.accept(ArmorClientCompat.samuraiExtension());
        }
        //?} else {
        /*@Override
        public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
            if (Platform.isPhysicalClient()) consumer.accept(ArmorClientCompat.samuraiGeoProvider());
        }
        *///?}

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return geoCache;
        }
    }
}
