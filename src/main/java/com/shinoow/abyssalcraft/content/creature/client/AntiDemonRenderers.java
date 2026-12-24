package com.shinoow.abyssalcraft.content.creature.client;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.client.layers.DreadCarrierTentacleLayer;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.VanillaSkins;

import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Renderers of the antimatter, demon and evil creatures, which have the bodies of vanilla creatures. */
public final class AntiDemonRenderers {

    private final EntityRendererCompat.Renderers renderers;

    private AntiDemonRenderers(EntityRendererCompat.Renderers renderers) {
        this.renderers = renderers;
    }

    public static void register(EntityRendererCompat.Renderers renderers) {
        new AntiDemonRenderers(renderers).registerAll();
    }

    private void registerAll() {
        renderers.register(AntiEntities.ANTI_ZOMBIE.get(), VanillaSkins.zombie(skin("anti/zombie")));
        renderers.register(AntiEntities.ANTI_ABYSSAL_ZOMBIE.get(), VanillaSkins.zombie(skin("anti/abyssal_zombie")));
        renderers.register(AntiEntities.ANTI_SKELETON.get(), VanillaSkins.skeleton(skin("anti/skeleton")));
        renderers.register(AntiEntities.ANTI_PLAYER.get(), VanillaSkins.player(skin("anti/steve")));
        renderers.register(AntiEntities.ANTI_CREEPER.get(), VanillaSkins.creeper(skin("anti/creeper")));
        renderers.register(AntiEntities.ANTI_SPIDER.get(), VanillaSkins.spider(skin("anti/spider")));
        renderers.register(AntiEntities.ANTI_COW.get(), VanillaSkins.cow(skin("anti/cow")));
        renderers.register(AntiEntities.ANTI_PIG.get(), VanillaSkins.pig(skin("anti/pig")));
        renderers.register(AntiEntities.ANTI_CHICKEN.get(), VanillaSkins.chicken(skin("anti/chicken")));
        renderers.register(AntiEntities.ANTI_BAT.get(), VanillaSkins.bat(skin("anti/bat"), skin("anti/bat_1_21")));

        carrier(DemonEntities.DEMON_CHICKEN, 0.3F, "demon_chicken", 13.5F, 2.0F,
            context -> new ChickenModel<>(context.bakeLayer(ModelLayers.CHICKEN)));
        carrier(DemonEntities.DEMON_COW, 0.7F, "demon_cow", 2.5F, 5.0F,
            context -> new CowModel<>(context.bakeLayer(ModelLayers.COW)));
        carrier(DemonEntities.DEMON_PIG, 0.7F, "demon_pig", 10.5F, 4.0F,
            context -> new PigModel<>(context.bakeLayer(ModelLayers.PIG)));
        renderers.register(DemonEntities.DEMON_SHEEP.get(),
            context -> new DemonSheepRenderer(context, skin("demon_sheep"), skin("demon_sheep_fur")));

        // Evil animals cannot be told from real ones, so they take the vanilla textures.
        evil(DemonEntities.EVIL_CHICKEN, 0.3F, "chicken",
            context -> new ChickenModel<>(context.bakeLayer(ModelLayers.CHICKEN)));
        evil(DemonEntities.EVIL_COW, 0.7F, "cow/cow", context -> new CowModel<>(context.bakeLayer(ModelLayers.COW)));
        evil(DemonEntities.EVIL_PIG, 0.7F, "pig/pig", context -> new PigModel<>(context.bakeLayer(ModelLayers.PIG)));
        renderers.register(DemonEntities.EVIL_SHEEP.get(), EvilSheepRenderer::new);
    }

    /** The tentacle grows out of the back, whose place is given in pixels of the vanilla model. */
    private <T extends Mob> void carrier(Supplier<EntityType<T>> type, float shadow, String skin, float backY,
                                         float backZ,
                                         Function<EntityRendererProvider.Context, EntityModel<T>> model) {
        renderers.register(type.get(), context -> {
            AnimalRenderer<T> renderer = new AnimalRenderer<>(context, model.apply(context), shadow, skin(skin));
            renderer.addLayer(new DreadCarrierTentacleLayer<>(renderer, backY, backZ));
            return renderer;
        });
    }

    private <T extends Mob> void evil(Supplier<EntityType<T>> type, float shadow, String skin,
                                      Function<EntityRendererProvider.Context, EntityModel<T>> model) {
        ResourceLocation texture = ACRef.vanilla("textures/entity/" + skin + ".png");
        renderers.register(type.get(), context -> new AnimalRenderer<>(context, model.apply(context), shadow, texture));
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
