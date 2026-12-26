package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.BatRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

//? if >=26.1 {
/*import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.monster.zombie.BabyZombieModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.player.PlayerModelType;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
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

    /** The bat has a new model since 1.20.3, which needs a skin of its own. */
    public static EntityRendererProvider<Bat> bat(ResourceLocation skin, ResourceLocation newSkin) {
        return context -> new BatRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(/*? if >=26.1 {*//*BatRenderState*//*?} else {*/Bat/*?}*/ bat) {
                return /*? if >=1.21 {*//*newSkin*//*?} else {*/skin/*?}*/;
            }
        };
    }

    /**
     * The skin of a player.
     *
     * @param slim whether it is made for thin arms
     */
    public record PlayerSkin(ResourceLocation texture, boolean slim) {

        public static PlayerSkin of(AbstractClientPlayer player) {
            //? if >=26.1 {
            /*return new PlayerSkin(player.getSkin().body().texturePath(), player.getSkin().model() == PlayerModelType.SLIM);
            *///?} else if >=1.21 {
            /*return new PlayerSkin(player.getSkin().texture(), player.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM);
            *///?} else {
            return new PlayerSkin(player.getSkinTextureLocation(), player.getModelName().equals("slim"));
            //?}
        }
    }

    /** A creature that looks like a player and may change its skin at any time. */
    public static <T extends Mob> EntityRendererProvider<T> player(Function<T, PlayerSkin> skin) {
        return context -> new Copy<>(context, skin);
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

    /** Players are a little smaller than their models. */
    private static final float PLAYER_SIZE = 0.9375F;
    /** How far a player sinks when sneaking, in blocks. */
    private static final double SNEAKING = -0.125D;

    private static HumanoidModel.ArmPose armPose(Mob creature, HumanoidArm arm) {
        boolean empty = (creature.getMainArm() == arm ? creature.getMainHandItem() : creature.getOffhandItem()).isEmpty();
        return empty ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
    }

    //? if >=26.1 {
    /*private static final class CopyState extends HumanoidRenderState {

        private PlayerSkin skin;
    }

    private static final class Copy<T extends Mob> extends MobRenderer<T, CopyState, HumanoidModel<CopyState>> {

        private final Function<T, PlayerSkin> skin;
        private final HumanoidModel<CopyState> wide;
        private final HumanoidModel<CopyState> slim;

        private Copy(EntityRendererProvider.Context context, Function<T, PlayerSkin> skin) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
            this.skin = skin;
            this.wide = model;
            this.slim = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
            addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
            addLayer(new WingsLayer<>(this, context.getModelSet(), context.getEquipmentRenderer()));
            addLayer(new ItemInHandLayer<>(this));
            addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(),
                HumanoidModel<CopyState>::new), context.getEquipmentRenderer()));
        }

        @Override
        public CopyState createRenderState() {
            return new CopyState();
        }

        @Override
        public void extractRenderState(T creature, CopyState state, float partialTick) {
            super.extractRenderState(creature, state, partialTick);
            HumanoidMobRenderer.extractHumanoidRenderState(creature, state, partialTick, itemModelResolver);
            state.skin = skin.apply(creature);
            state.rightArmPose = armPose(creature, HumanoidArm.RIGHT);
            state.leftArmPose = armPose(creature, HumanoidArm.LEFT);
        }

        @Override
        public void submit(CopyState creature, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            model = creature.skin.slim() ? slim : wide;
            super.submit(creature, pose, collector, camera);
        }

        @Override
        public Vec3 getRenderOffset(CopyState creature) {
            Vec3 offset = super.getRenderOffset(creature);
            return creature.isCrouching ? offset.add(0.0D, SNEAKING, 0.0D) : offset;
        }

        @Override
        protected void scale(CopyState creature, PoseStack pose) {
            pose.scale(PLAYER_SIZE, PLAYER_SIZE, PLAYER_SIZE);
        }

        @Override
        public ResourceLocation getTextureLocation(CopyState creature) {
            return creature.skin.texture();
        }
    }
    *///?} else {
    private static final class Copy<T extends Mob> extends HumanoidMobRenderer<T, PlayerModel<T>> {

        private final Function<T, PlayerSkin> skin;
        private final PlayerModel<T> wide;
        private final PlayerModel<T> slim;

        private Copy(EntityRendererProvider.Context context, Function<T, PlayerSkin> skin) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
            this.skin = skin;
            this.wide = model;
            this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
            addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        }

        @Override
        public void render(T creature, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            model = skin.apply(creature).slim() ? slim : wide;
            model.crouching = creature.isCrouching();
            model.rightArmPose = armPose(creature, HumanoidArm.RIGHT);
            model.leftArmPose = armPose(creature, HumanoidArm.LEFT);
            super.render(creature, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public Vec3 getRenderOffset(T creature, float partialTick) {
            return creature.isCrouching() ? new Vec3(0.0D, SNEAKING, 0.0D) : super.getRenderOffset(creature, partialTick);
        }

        @Override
        protected void scale(T creature, PoseStack pose, float partialTick) {
            pose.scale(PLAYER_SIZE, PLAYER_SIZE, PLAYER_SIZE);
        }

        @Override
        public ResourceLocation getTextureLocation(T creature) {
            return skin.apply(creature).texture();
        }
    }
    //?}

    private static LayerDefinition body(int skinHeight) {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, skinHeight);
    }
}
