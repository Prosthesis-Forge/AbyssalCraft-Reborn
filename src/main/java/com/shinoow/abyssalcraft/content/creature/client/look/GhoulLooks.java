package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.ghoul.AbstractGhoul;
import com.shinoow.abyssalcraft.content.creature.ghoul.DepthsGhoul;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.ShadowGhoul;
import com.shinoow.abyssalcraft.content.equipment.client.MonsterArmorVisuals;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** The ghouls. The dreaded one and the one of Omothol have models of their own, the others differ in their skin. */
final class GhoulLooks {

    private static final float SIZE = 0.9F;
    private static final float OMOTHOL_SIZE = 1.4F;
    /** What one sees of a shadow ghoul that hides in complete darkness. */
    private static final float HIDDEN = 0.06F;
    /** What one sees at least where no shader can draw it. Its eyes fade with it there. */
    private static final float HIDDEN_WITHOUT_SHADER = 0.45F;

    private GhoulLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(GhoulEntities.GHOUL, plain("ghoul", "ghoul"));
        looks.add(GhoulEntities.DEPTHS_GHOUL, depths());
        looks.add(GhoulEntities.DREADED_GHOUL, plain("dreaded_ghoul", "dreaded_ghoul"));
        looks.add(GhoulEntities.OMOTHOL_GHOUL, omothol());
        looks.add(GhoulEntities.SHADOW_GHOUL, shadow());
        looks.add(AntiEntities.ANTI_GHOUL, anti());
    }

    private static <T extends AbstractGhoul> CreatureLook<T> plain(String model, String skin) {
        ResourceLocation texture = skin(skin);
        return GhoulLooks.<T>ghoul(model, ghoul -> texture).eyes(skin(skin + "_eyes"));
    }

    /** Some depths ghouls are people with a face of their own. */
    private static CreatureLook<DepthsGhoul> depths() {
        Map<DepthsGhoul.Face, ResourceLocation> skins = new EnumMap<>(DepthsGhoul.Face.class);
        for (DepthsGhoul.Face face : DepthsGhoul.Face.values()) skins.put(face, skin(face.id));
        return GhoulLooks.<DepthsGhoul>ghoul("ghoul", ghoul -> skins.get(ghoul.face()))
            .eyes(skin("depths_ghoul_eyes"))
            .scale((ghoul, partialTick) -> ghoul.isBaby() ? SIZE * 0.5F : SIZE);
    }

    /** Its ornaments make room for a helmet and a chestplate. */
    private static <T extends AbstractGhoul> CreatureLook<T> omothol() {
        ResourceLocation texture = skin("omothol_ghoul");
        return GhoulLooks.<T>ghoul("omothol_ghoul", ghoul -> texture)
            .pose((bones, ghoul, partialTick) -> {
                look(bones, ghoul, partialTick);
                bones.hide("crown", !ghoul.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
                boolean armored = !ghoul.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
                bones.hide("rguard", armored);
                bones.hide("lguard", armored);
            })
            .scale(OMOTHOL_SIZE)
            .shadow(0.8F);
    }

    private static CreatureLook<ShadowGhoul> shadow() {
        ResourceLocation skin = skin("shadow_ghoul");
        return GhoulLooks.<ShadowGhoul>plain("ghoul", "shadow_ghoul")
            .opacity((ghoul, partialTick) -> ShaderCompat.skin(ShaderCompat.SHADOW, skin) != null ? 1.0F
                : Math.max(seen(ghoul, partialTick), HIDDEN_WITHOUT_SHADER))
            .shader(ShaderCompat.SHADOW, GhoulLooks::seen);
    }

    /** The dark hides all of a shadow ghoul but its eyes, and the sun burns it thin. It is solid while it does something. */
    private static float seen(ShadowGhoul ghoul, float partialTick) {
        float light = ghoul.getLightLevelDependentMagicValue();
        float body = light < 0.5F ? Mth.lerp(light * 2.0F, HIDDEN, 0.75F) : Mth.lerp(light * 2.0F - 1.0F, 0.75F, 0.4F);
        return Mth.lerp(ghoul.shown(partialTick), body, 1.0F);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> anti() {
        ResourceLocation texture = ACRef.id("textures/model/anti/depths_ghoul.png");
        return GhoulLooks.<T>base("ghoul", ghoul -> texture)
            .pose((bones, ghoul, partialTick) -> Motion.of(ghoul, partialTick).look(bones, "head"))
            .veil(ShaderCompat.ANTIMATTER, (ghoul, partialTick) -> ((AntiEntity) ghoul).annihilation().glow(partialTick))
            .diesUpright();
    }

    private static <T extends AbstractGhoul> CreatureLook<T> ghoul(String model, Function<T, ResourceLocation> skin) {
        return GhoulLooks.<T>base(model, skin).pose(GhoulLooks::look).diesUpright();
    }

    private static void look(Bones bones, AbstractGhoul ghoul, float partialTick) {
        Gaze.follow(bones, "head", ghoul, partialTick);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> base(String model, Function<T, ResourceLocation> skin) {
        return CreatureLook.of(model, skin)
            .animated(model)
            .scale(SIZE)
            .shadow(0.6F)
            .hands("rightItem", "leftItem", -6.5F, 5.0F, 0.0F, 1.0F)
            .headItem("head", 0.0F, 23.5F, -7.5F, 0.95F)
            .armor("ghoul", Set.of("head"), Set.of("shoulders", "rarm1", "rarm2", "larm1", "larm2"),
                Set.of("pelvis", "rleg", "rleg2", "lleg", "lleg2"), Set.of("rleg2", "rleg3", "lleg2", "lleg3"),
                MonsterArmorVisuals.of("ghoul"));
    }

    private static ResourceLocation skin(String name) {
        return ACRef.id("textures/model/ghoul/" + name + ".png");
    }
}
