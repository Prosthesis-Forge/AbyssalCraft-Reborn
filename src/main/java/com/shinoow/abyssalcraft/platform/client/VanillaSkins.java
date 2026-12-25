package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.SquidModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.BatRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;

//? if >=26.1 {
/*import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.monster.zombie.BabyZombieModel;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
*///?} else {
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.world.entity.Entity;
//?}

/** The renderers of vanilla creatures with a skin of this mod. */
public final class VanillaSkins {

    private VanillaSkins() {}

    /** The skin is a square one, like that of a player. */
    public static EntityRendererProvider<Zombie> zombie(ResourceLocation skin) {
        return context -> new Undead(context, skin, 64);
    }

    /** The skins have half the height of a player's. */
    public static EntityRendererProvider<Zombie> zombie(ResourceLocation skin, ResourceLocation eyes) {
        return context -> {
            Undead renderer = new Undead(context, skin, 32);
            renderer.addLayer(new Eyes<>(renderer, eyes));
            return renderer;
        };
    }

    public static EntityRendererProvider<AbstractSkeleton> skeleton(ResourceLocation skin) {
        //? if >=26.1 {
        /*return context -> new AbstractSkeletonRenderer<AbstractSkeleton, SkeletonRenderState>(context,
                ModelLayers.SKELETON, ModelLayers.SKELETON_ARMOR) {
            @Override
            public SkeletonRenderState createRenderState() {
                return new SkeletonRenderState();
            }

            @Override
            public ResourceLocation getTextureLocation(SkeletonRenderState skeleton) {
                return skin;
            }
        };
        *///?} else {
        return context -> new SkeletonRenderer/*? if >=1.21 {*//*<AbstractSkeleton>*//*?}*/(context) {
            @Override
            public ResourceLocation getTextureLocation(AbstractSkeleton skeleton) {
                return skin;
            }
        };
        //?}
    }

    public static EntityRendererProvider<Creeper> creeper(ResourceLocation skin) {
        return context -> new CreeperRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(/*? if >=26.1 {*//*CreeperRenderState*//*?} else {*/Creeper/*?}*/ creeper) {
                return skin;
            }
        };
    }

    public static EntityRendererProvider<Spider> spider(ResourceLocation skin, ResourceLocation eyes) {
        return context -> new SpiderRenderer<Spider>(context) {
            {
                // The eyes of the vanilla spider.
                layers.clear();
                addLayer(new Eyes<>(this, eyes));
            }

            @Override
            public ResourceLocation getTextureLocation(/*? if >=26.1 {*//*LivingEntityRenderState*//*?} else {*/Spider/*?}*/ spider) {
                return skin;
            }
        };
    }

    public static <T extends Squid> EntityRendererProvider<T> squid(ResourceLocation skin, ResourceLocation eyes) {
        //? if >=26.1 {
        /*return context -> new SquidRenderer<T>(context, new SquidModel(context.bakeLayer(ModelLayers.SQUID)),
                new SquidModel(SquidModel.createBodyLayer().apply(MeshTransformer.scaling(0.5F)).bakeRoot())) {
        *///?} else {
        return context -> new SquidRenderer<T>(context, new SquidModel<>(context.bakeLayer(ModelLayers.SQUID))) {
        //?}
            {
                addLayer(new Eyes<>(this, eyes));
            }

            @Override
            public ResourceLocation getTextureLocation(/*? if >=26.1 {*//*SquidRenderState*//*?} else {*/T/*?}*/ squid) {
                return skin;
            }
        };
    }

    /** The bat has a new model since 1.20.3, which needs a skin of its own. */
    public static EntityRendererProvider<Bat> bat(ResourceLocation skin, ResourceLocation newSkin) {
        return context -> new BatRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(/*? if >=26.1 {*//*BatRenderState*//*?} else {*/Bat/*?}*/ bat) {
                return /*? if >=1.21 {*//*newSkin*//*?} else {*/skin/*?}*/;
            }
        };
    }

    /** A creature that looks like a player. */
    public static <T extends Mob> EntityRendererProvider<T> player(ResourceLocation skin) {
        //? if >=26.1 {
        /*return context -> new HumanoidMobRenderer<T, HumanoidRenderState, HumanoidModel<HumanoidRenderState>>(context,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F) {
            {
                addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR,
                    context.getModelSet(), HumanoidModel<HumanoidRenderState>::new), context.getEquipmentRenderer()));
            }

            @Override
            public HumanoidRenderState createRenderState() {
                return new HumanoidRenderState();
            }

            @Override
            public ResourceLocation getTextureLocation(HumanoidRenderState creature) {
                return skin;
            }
        };
        *///?} else {
        return context -> new HumanoidMobRenderer<T, PlayerModel<T>>(context,
                new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F) {
            {
                addLayer(new HumanoidArmorLayer<>(this,
                    new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
            }

            @Override
            public ResourceLocation getTextureLocation(T creature) {
                return skin;
            }
        };
        //?}
    }

    public static <T extends AbstractArrow> EntityRendererProvider<T> arrow(ResourceLocation skin) {
        //? if >=26.1 {
        /*return context -> new ArrowRenderer<T, ArrowRenderState>(context) {
            @Override
            public ArrowRenderState createRenderState() {
                return new ArrowRenderState();
            }

            @Override
            protected ResourceLocation getTextureLocation(ArrowRenderState arrow) {
                return skin;
            }
        };
        *///?} else {
        return context -> new ArrowRenderer<T>(context) {
            @Override
            public ResourceLocation getTextureLocation(T arrow) {
                return skin;
            }
        };
        //?}
    }

    /** Glowing eyes from a texture of their own. */
    private static final class Eyes<S extends /*? if >=26.1 {*//*EntityRenderState*//*?} else {*/Entity/*?}*/, M extends EntityModel<S>>
        extends EyesLayer<S, M> {

        private final RenderType renderType;

        private Eyes(RenderLayerParent<S, M> parent, ResourceLocation texture) {
            super(parent);
            this.renderType = RenderTypeCompat.glowingEyes(texture);
        }

        @Override
        public RenderType renderType() {
            return renderType;
        }
    }

    //? if >=26.1 {
    /*private static final class Undead extends AbstractZombieRenderer<Zombie, ZombieRenderState, ZombieModel<ZombieRenderState>> {

        private final ResourceLocation skin;

        private Undead(EntityRendererProvider.Context context, ResourceLocation skin, int skinHeight) {
            super(context, new ZombieModel<>(body(skinHeight).bakeRoot()),
                new BabyZombieModel<>(body(skinHeight).apply(VanillaSkins::young).bakeRoot()),
                ArmorModelSet.bake(ModelLayers.ZOMBIE_ARMOR, context.getModelSet(), ZombieModel::new),
                ArmorModelSet.bake(ModelLayers.ZOMBIE_BABY_ARMOR, context.getModelSet(), BabyZombieModel::new));
            this.skin = skin;
        }

        @Override
        public ZombieRenderState createRenderState() {
            return new ZombieRenderState();
        }

        @Override
        public ResourceLocation getTextureLocation(ZombieRenderState zombie) {
            return skin;
        }
    }

    /^*
     * Vanilla gives young zombies a body and a skin of their own. This body has the same shape, so that vanilla armor
     * fits, but it takes the skin of an adult.
     ^/
    private static MeshDefinition young(MeshDefinition adult) {
        MeshDefinition young = new MeshDefinition();
        adult.getRoot().getChildren().forEach(part -> young.getRoot().addOrReplaceChild(part.getKey(),
            part.getValue().transformed(pose -> switch (part.getKey()) {
                case "head" -> new PartPose(0.0F, 15.25F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 0.75F, 0.75F);
                case "body" -> limb(0.0F, 15.0F, 5.0F);
                case "right_arm" -> limb(-2.5F, 15.8F, 5.0F);
                case "left_arm" -> limb(2.5F, 15.8F, 5.0F);
                case "right_leg" -> limb(-1.0F, 20.0F, 4.0F);
                case "left_leg" -> limb(1.0F, 20.0F, 4.0F);
                default -> pose;
            })));
        return young;
    }

    /^* The body and the limbs of an adult are twelve pixels long. ^/
    private static PartPose limb(float x, float y, float length) {
        return new PartPose(x, y, 0.0F, 0.0F, 0.0F, 0.0F, 0.5F, length / 12.0F, 0.5F);
    }
    *///?} else {
    private static final class Undead extends AbstractZombieRenderer<Zombie, ZombieModel<Zombie>> {

        private final ResourceLocation skin;

        private Undead(EntityRendererProvider.Context context, ResourceLocation skin, int skinHeight) {
            super(context, new ZombieModel<>(body(skinHeight).bakeRoot()),
                new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)));
            this.skin = skin;
        }

        @Override
        public ResourceLocation getTextureLocation(Zombie zombie) {
            return skin;
        }
    }
    //?}

    private static LayerDefinition body(int skinHeight) {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, skinHeight);
    }
}
