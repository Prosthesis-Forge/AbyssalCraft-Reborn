package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.DepthsGhoul;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.equipment.client.MonsterArmorVisuals;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** The ghouls. They share one animated model, and only their skin and size differ. */
final class GhoulLooks {

    private static final float SIZE = 0.9F;
    private static final float OMOTHOL_SIZE = 1.4F;

    private GhoulLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(GhoulEntities.GHOUL, plain("ghoul"));
        looks.add(GhoulEntities.DEPTHS_GHOUL, depths());
        looks.add(GhoulEntities.DREADED_GHOUL, dreaded());
        looks.add(GhoulEntities.OMOTHOL_GHOUL, omothol());
        looks.add(GhoulEntities.SHADOW_GHOUL, shadow());
        looks.add(AntiEntities.ANTI_GHOUL, anti());
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> plain(String skin) {
        ResourceLocation texture = skin(skin);
        return GhoulLooks.<T>look(ghoul -> texture).eyes(skin(skin + "_eyes"));
    }

    /** Some depths ghouls are people with a face of their own. */
    private static CreatureLook<DepthsGhoul> depths() {
        Map<DepthsGhoul.Face, ResourceLocation> skins = new EnumMap<>(DepthsGhoul.Face.class);
        for (DepthsGhoul.Face face : DepthsGhoul.Face.values()) skins.put(face, skin(face.id));
        return GhoulLooks.<DepthsGhoul>look(ghoul -> skins.get(ghoul.face()))
            .eyes(skin("depths_ghoul_eyes"))
            .scale((ghoul, partialTick) -> ghoul.isBaby() ? SIZE * 0.5F : SIZE);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> dreaded() {
        return GhoulLooks.<T>plain("dreaded_ghoul")
            .growth("shoulders", 2.0F, 24.0F, 3.5F, DreadTentacle.CARRIED, ghoul -> true);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> omothol() {
        ResourceLocation texture = skin("omothol_ghoul");
        return GhoulLooks.<T>look(ghoul -> texture).scale(OMOTHOL_SIZE).shadow(0.8F);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> shadow() {
        return GhoulLooks.<T>plain("shadow_ghoul").opacity(Shade::opacity).shader(ShaderCompat.SHADOW, Shade::opacity);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> anti() {
        ResourceLocation texture = ACRef.id("textures/model/anti/depths_ghoul.png");
        return GhoulLooks.<T>look(ghoul -> texture).veil(ShaderCompat.ANTIMATTER, (ghoul, partialTick) -> 0.0F);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> look(Function<T, ResourceLocation> skin) {
        return CreatureLook.of("ghoul", skin)
            .animated("ghoul")
            .pose((bones, ghoul, partialTick) -> Motion.of(ghoul, partialTick).look(bones, "head"))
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
