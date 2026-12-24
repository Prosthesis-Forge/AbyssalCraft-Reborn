package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BatRenderer;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;

/** The renderers of vanilla creatures with a skin of this mod. */
public final class VanillaSkins {

    private VanillaSkins() {}

    public static EntityRendererProvider<Zombie> zombie(ResourceLocation skin) {
        return context -> new ZombieRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Zombie zombie) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<AbstractSkeleton> skeleton(ResourceLocation skin) {
        return context -> new SkeletonRenderer/*? if >=1.21 {*//*<AbstractSkeleton>*//*?}*/(context) {
            @Override
            public ResourceLocation getTextureLocation(AbstractSkeleton skeleton) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<Creeper> creeper(ResourceLocation skin) {
        return context -> new CreeperRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Creeper creeper) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<Spider> spider(ResourceLocation skin) {
        return context -> new SpiderRenderer<>(context) {
            @Override
            public ResourceLocation getTextureLocation(Spider spider) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<Cow> cow(ResourceLocation skin) {
        return context -> new CowRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Cow cow) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<Pig> pig(ResourceLocation skin) {
        return context -> new PigRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Pig pig) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<Chicken> chicken(ResourceLocation skin) {
        return context -> new ChickenRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Chicken chicken) {
                return skin;
            }
        };
    }

    /** The bat has a new model since 1.20.3, which needs a skin of its own. */
    public static EntityRendererProvider<Bat> bat(ResourceLocation skin, ResourceLocation newSkin) {
        return context -> new BatRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Bat bat) {
                //? if >=1.21 {
                /*return newSkin;
                *///?} else {
                return skin;
                //?}
            }
        };
    }

    /** A creature that looks like a player. */
    public static <T extends Mob> EntityRendererProvider<T> player(ResourceLocation skin) {
        return context -> {
            HumanoidMobRenderer<T, PlayerModel<T>> renderer = new HumanoidMobRenderer<>(context,
                    new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F) {
                @Override
                public ResourceLocation getTextureLocation(T creature) {
                    return skin;
                }
            };
            renderer.addLayer(new HumanoidArmorLayer<>(renderer,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
            return renderer;
        };
    }
}
