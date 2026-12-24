package com.shinoow.abyssalcraft.platform.equipment;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.equipment.client.ArmorClientCompat;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Supplier;

//? if >=1.21 {
/*import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
*///?}

//? if >=1.21 {
/*import software.bernie.geckolib.animatable.client.GeoRenderProvider;
*///?}

/** Armor materials and armor items. */
public final class ArmorCompat {

    public enum Visual {
        STANDARD,
        DEPTHS,
        DREADIUM_SAMURAI
    }

    private ArmorCompat() {}

    /** Neutral armor-material descriptor, built once per set and converted per piece by {@link #piece}. */
    public static final class Material {
        final String name;
        final int durabilityMultiplier;
        final int boots, legs, chest, helmet;
        final int enchantValue;
        final float toughness;
        final float knockbackResistance;
        final Supplier<Ingredient> repair;

        Material(String name, int durabilityMultiplier, int boots, int legs, int chest, int helmet,
                 int enchantValue, float toughness, float knockbackResistance, Supplier<Ingredient> repair) {
            this.name = name;
            this.durabilityMultiplier = durabilityMultiplier;
            this.boots = boots;
            this.legs = legs;
            this.chest = chest;
            this.helmet = helmet;
            this.enchantValue = enchantValue;
            this.toughness = toughness;
            this.knockbackResistance = knockbackResistance;
            this.repair = repair;
        }

        int defense(ArmorItem.Type type) {
            return switch (type) {
                case HELMET -> helmet;
                case CHESTPLATE -> chest;
                case LEGGINGS -> legs;
                case BOOTS -> boots;
                default -> 0;
            };
        }
    }

    /** Defense is given in {@code {boots, leggings, chestplate, helmet}} slot order. */
    public static Material material(String name, int durabilityMultiplier, int boots, int legs, int chest, int helmet,
                                    int enchantValue, float toughness, float knockbackResistance, Supplier<Ingredient> repair) {
        return new Material(name, durabilityMultiplier, boots, legs, chest, helmet, enchantValue, toughness, knockbackResistance, repair);
    }

    private static int baseDurability(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
            default -> 13;
        };
    }

    /** Build one armor piece ({@code type} = HELMET / CHESTPLATE / LEGGINGS / BOOTS) for a material. */
    public static Item piece(Material m, ArmorItem.Type type, Item.Properties props) {
        return piece(m, type, props, Visual.STANDARD);
    }

    public static Item piece(Material m, ArmorItem.Type type, Item.Properties props, Visual visual) {
        //? if >=1.21 {
        /*ArmorMaterial material = new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, m.helmet, ArmorItem.Type.CHESTPLATE, m.chest,
                   ArmorItem.Type.LEGGINGS, m.legs, ArmorItem.Type.BOOTS, m.boots),
            m.enchantValue, SoundEvents.ARMOR_EQUIP_IRON, m.repair,
            List.of(new ArmorMaterial.Layer(ACRef.id(m.name))), m.toughness, m.knockbackResistance);
        return visual == Visual.DREADIUM_SAMURAI
            ? new SamuraiArmorItem(Holder.direct(material), type,
                props.durability(type.getDurability(m.durabilityMultiplier)))
            : new VisualArmorItem(Holder.direct(material), type,
                props.durability(type.getDurability(m.durabilityMultiplier)), visual);
        *///?} else {
        ArmorMaterial material = new ArmorMaterial() {
            @Override public int getDurabilityForType(ArmorItem.Type t) { return baseDurability(t) * m.durabilityMultiplier; }
            @Override public int getDefenseForType(ArmorItem.Type t) { return m.defense(t); }
            @Override public int getEnchantmentValue() { return m.enchantValue; }
            @Override public net.minecraft.sounds.SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
            @Override public Ingredient getRepairIngredient() { return m.repair.get(); }
            @Override public String getName() { return ModInfo.MOD_ID + ":" + m.name; }
            @Override public float getToughness() { return m.toughness; }
            @Override public float getKnockbackResistance() { return m.knockbackResistance; }
        };
        return visual == Visual.DREADIUM_SAMURAI
            ? new SamuraiArmorItem(material, type, props)
            : new VisualArmorItem(material, type, props, visual);
        //?}
    }

    public static final class VisualArmorItem extends ArmorItem {
        private final Visual visual;

        //? if >=1.21 {
        /*VisualArmorItem(net.minecraft.core.Holder<ArmorMaterial> material, Type type,
                        Item.Properties properties, Visual visual) {
            super(material, type, properties);
            this.visual = visual;
        }
        *///?} else {
        VisualArmorItem(ArmorMaterial material, Type type, Item.Properties properties, Visual visual) {
            super(material, type, properties);
            this.visual = visual;
        }
        //?}

        public Visual visual() {
            return visual;
        }
    }

    public static final class SamuraiArmorItem extends ArmorItem implements GeoItem {

        private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

        //? if >=1.21 {
        /*SamuraiArmorItem(Holder<ArmorMaterial> material, Type type, Item.Properties properties) {
            super(material, type, properties);
        }
        *///?} else {
        SamuraiArmorItem(ArmorMaterial material, Type type, Item.Properties properties) {
            super(material, type, properties);
        }
        //?}

        //? if <1.21 {
        @Override
        public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
            if (Platform.isPhysicalClient()) {
                consumer.accept(ArmorClientCompat.samuraiExtension());
            }
        }
        //?} else {
        /*@Override
        public void createGeoRenderer(java.util.function.Consumer<GeoRenderProvider> consumer) {
            if (Platform.isPhysicalClient()) {
                consumer.accept(ArmorClientCompat.samuraiGeoProvider());
            }
        }
        *///?}

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return geoCache;
        }
    }
}
