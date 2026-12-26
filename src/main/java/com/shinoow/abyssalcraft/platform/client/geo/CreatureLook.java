package com.shinoow.abyssalcraft.platform.client.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoEntity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Predicate;

/**
 * Describes how a creature with a GeckoLib model looks: its skin, its motion and everything drawn on it.
 * {@link CreatureRenderer} draws it. Positions are in pixels, in the coordinates of the model file.
 */
public final class CreatureLook<T extends LivingEntity & GeoEntity> {

    /** An item in the hand of a creature. The position is the middle of the palm. */
    record Held<T>(String bone, float x, float y, float z, float scale, boolean leftHand, Function<T, ItemStack> item) {}

    /** An item worn on the head. The position is the middle of the head, the size is relative to a player's head. */
    record HeadItem(String bone, float x, float y, float z, float size) {}

    /** Worn armor: two models with the bones of the creature, and the bones that belong to each slot. */
    record Armor(ResourceLocation inner, ResourceLocation outer, Map<EquipmentSlot, Set<String>> bones,
                 BiFunction<ItemStack, EquipmentSlot, ArmorSkin> skins) {}

    /** The textures of one worn piece. Only the first one takes the colour, the overlay may be null. */
    public record ArmorSkin(ResourceLocation texture, ResourceLocation overlay, int color) {}

    /** Another model that grows out of a bone. */
    record Growth<T extends LivingEntity>(String bone, float x, float y, float z, PosedModel<? super T> model,
                                          Predicate<T> shown) {}

    /** Rays of light that break out of a dying boss, from the pivot of a bone. */
    record Rays<T>(String bone, float scale, int count, IntSupplier color, float lengthFade, float radiusFade,
                   boolean clampFade, Measure<T> progress) {}

    /** The skin vanishes along the opacity of a mask while the progress goes from 0 to 1. */
    record Dissolve<T>(ResourceLocation mask, Measure<T> progress) {}

    /** A shader program that draws the skin. The strength is handed to it, from 0 to 1. */
    record Shader<T>(String program, Measure<? super T> strength) {}

    /** Puts the whole model in its place, starting at the feet of the creature. */
    @FunctionalInterface
    public interface Placement<T> {
        void place(T creature, PoseStack poseStack, float partialTick);
    }

    final String model;
    final Function<T, ResourceLocation> skin;
    String animations = PosedGeoModel.NO_ANIMATIONS;
    Pose<? super T> pose = (bones, creature, partialTick) -> {};
    Measure<? super T> scale = (creature, partialTick) -> 1.0F;
    float shadow = 0.5F;
    Measure<? super T> opacity;
    Shader<T> shader;
    Shader<T> veil;
    Function<T, ResourceLocation> eyes = creature -> null;
    ResourceLocation overlay;
    Placement<? super T> placement;
    boolean fallsOver = true;
    HeadItem headItem;
    Armor armor;
    Dissolve<T> dissolve;
    final List<Held<T>> held = new ArrayList<>();
    final List<Growth<T>> growths = new ArrayList<>();
    final List<Rays<T>> rays = new ArrayList<>();

    private CreatureLook(String model, Function<T, ResourceLocation> skin) {
        this.model = model;
        this.skin = skin;
    }

    /** @param model the geometry file in {@code geo/entity}, without its ending */
    public static <T extends LivingEntity & GeoEntity> CreatureLook<T> of(String model,
                                                                          Function<T, ResourceLocation> skin) {
        return new CreatureLook<>(model, skin);
    }

    public static <T extends LivingEntity & GeoEntity> CreatureLook<T> of(String model, ResourceLocation skin) {
        return new CreatureLook<>(model, creature -> skin);
    }

    /** Plays the animations of a file in {@code animations/entity}. The creature chooses which one runs. */
    public CreatureLook<T> animated(String file) {
        this.animations = file;
        return this;
    }

    public CreatureLook<T> pose(Pose<? super T> pose) {
        this.pose = pose;
        return this;
    }

    public CreatureLook<T> scale(float scale) {
        return scale((creature, partialTick) -> scale);
    }

    public CreatureLook<T> scale(Measure<? super T> scale) {
        this.scale = scale;
        return this;
    }

    public CreatureLook<T> shadow(float radius) {
        this.shadow = radius;
        return this;
    }

    /** Makes the creature translucent where the opacity is below 1. Its eyes fade with it. */
    public CreatureLook<T> opacity(Measure<? super T> opacity) {
        this.opacity = opacity;
        return this;
    }

    /**
     * Draws the skin with one of the programs for skins of {@code ShaderCompat}. Where shaders do not work, the look is
     * that without them, so it needs an opacity besides if one should see through the creature.
     */
    public CreatureLook<T> shader(String program, Measure<? super T> strength) {
        this.shader = new Shader<>(program, strength);
        return this;
    }

    /** Draws the skin a second time with such a program, which covers the first one where it wants to. */
    public CreatureLook<T> veil(String program, Measure<? super T> strength) {
        this.veil = new Shader<>(program, strength);
        return this;
    }

    /** Draws a texture over the creature that glows in the dark. */
    public CreatureLook<T> eyes(ResourceLocation texture) {
        return eyes(creature -> texture);
    }

    /** @param texture the glowing texture of a creature, or null for one without */
    public CreatureLook<T> eyes(Function<T, ResourceLocation> texture) {
        this.eyes = texture;
        return this;
    }

    /** Draws a second skin over the first one. */
    public CreatureLook<T> overlay(ResourceLocation texture) {
        this.overlay = texture;
        return this;
    }

    public CreatureLook<T> place(Placement<? super T> placement) {
        this.placement = placement;
        return this;
    }

    /** The creature neither falls over nor turns red when it dies. */
    public CreatureLook<T> diesUpright() {
        this.fallsOver = false;
        return this;
    }

    /** Shows the items in both hands. The position is that of the right palm, the left one is its mirror image. */
    public CreatureLook<T> hands(String rightBone, String leftBone, float x, float y, float z, float scale) {
        held.add(new Held<>(rightBone, x, y, z, scale, false, LivingEntity::getMainHandItem));
        held.add(new Held<>(leftBone, -x, y, z, scale, true, LivingEntity::getOffhandItem));
        return this;
    }

    public CreatureLook<T> leftHand(String bone, float x, float y, float z, float scale, Function<T, ItemStack> item) {
        held.add(new Held<>(bone, x, y, z, scale, true, item));
        return this;
    }

    public CreatureLook<T> headItem(String bone, float x, float y, float z, float size) {
        this.headItem = new HeadItem(bone, x, y, z, size);
        return this;
    }

    /**
     * Shows worn armor.
     *
     * @param model the start of two geometry files in {@code geo/armor}, ending in {@code _inner} and {@code _outer}
     * @param skins the textures of a piece, or null when the item is no armor for that slot
     */
    public CreatureLook<T> armor(String model, Set<String> head, Set<String> chest, Set<String> legs, Set<String> feet,
                                 BiFunction<ItemStack, EquipmentSlot, ArmorSkin> skins) {
        Map<EquipmentSlot, Set<String>> bones = new EnumMap<>(EquipmentSlot.class);
        bones.put(EquipmentSlot.LEGS, legs);
        bones.put(EquipmentSlot.FEET, feet);
        bones.put(EquipmentSlot.CHEST, chest);
        bones.put(EquipmentSlot.HEAD, head);
        this.armor = new Armor(PosedGeoModel.geometry("armor/" + model + "_inner"),
            PosedGeoModel.geometry("armor/" + model + "_outer"), bones, skins);
        return this;
    }

    /** Lets another model grow out of a bone, with its origin at the position. */
    public CreatureLook<T> growth(String bone, float x, float y, float z, PosedModel<? super T> model,
                                  Predicate<T> shown) {
        growths.add(new Growth<>(bone, x, y, z, model, shown));
        return this;
    }

    /** @param progress from 0 to 1, no rays are drawn at 0 */
    public CreatureLook<T> deathRays(String bone, float scale, int count, IntSupplier color, float lengthFade,
                                     float radiusFade, boolean clampFade, Measure<T> progress) {
        rays.add(new Rays<>(bone, scale, count, color, lengthFade, radiusFade, clampFade, progress));
        return this;
    }

    public CreatureLook<T> dissolve(ResourceLocation mask, Measure<T> progress) {
        this.dissolve = new Dissolve<>(mask, progress);
        return this;
    }
}
