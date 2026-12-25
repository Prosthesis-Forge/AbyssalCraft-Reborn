package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

import javax.annotation.Nullable;
import java.util.function.Function;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.util.context.ContextKey;
*///?} else {
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.Mth;
//?}

/** Draws a creature that has the body of a vanilla animal. */
//? if >=26.1 {
/*public final class AnimalRenderer<T extends Mob>
    extends AgeableMobRenderer<T, ChickenRenderState, EntityModel<ChickenRenderState>> {
*///?} else {
public final class AnimalRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {
//?}

    /**
     * What an animal looks like.
     *
     * @param shape  the boxes of the body, laid out for the skin
     * @param wool   the texture of the wool, or null
     * @param worn   the player skin that an animal wears instead of its wool, or null for its wool
     * @param onBack something that grows on the animal, in the space of the vanilla model, or null
     */
    private record Look<T>(AnimalBody body, LayerDefinition shape, ResourceLocation skin,
                           @Nullable ResourceLocation wool, Function<? super T, ResourceLocation> worn,
                           @Nullable Picture<? super T> onBack) {}

    private final Look<T> look;

    private AnimalRenderer(EntityRendererProvider.Context context, Look<T> look) {
        //? if >=26.1 {
        /*super(context, model(look.body, look.shape.bakeRoot()),
            model(look.body, look.shape.apply(adult -> young(adult, look.body)).bakeRoot()), look.body.shadow);
        *///?} else {
        super(context, model(look.body, look.shape.bakeRoot()), look.body.shadow);
        //?}
        this.look = look;
        if (look.wool != null || look.onBack != null) addLayer(new Additions());
    }

    /** With a skin of this mod. */
    public static <T extends Mob> EntityRendererProvider<T> of(AnimalBody body, ResourceLocation skin,
                                                               @Nullable ResourceLocation wool,
                                                               @Nullable Picture<? super T> onBack) {
        return context -> new AnimalRenderer<>(context, new Look<T>(body, body.shape(), skin, wool, animal -> null, onBack));
    }

    /**
     * With the vanilla skin, so that it cannot be told from the real animal.
     *
     * @param worn gives the player skin that an animal wears instead of its wool, or null for its wool
     */
    public static <T extends Mob> EntityRendererProvider<T> disguised(AnimalBody body,
                                                                      Function<? super T, ResourceLocation> worn) {
        return context -> new AnimalRenderer<>(context, new Look<T>(body, body.vanillaShape(), body.vanillaSkin(),
            body == AnimalBody.SHEEP ? AnimalBody.vanillaWool() : null, worn, null));
    }

    //? if >=26.1 {
    /*private static final ContextKey<WorldCanvas> ON_BACK = new ContextKey<>(ACRef.id("on_back"));
    private static final ContextKey<ResourceLocation> WORN = new ContextKey<>(ACRef.id("worn_skin"));

    private static EntityModel<ChickenRenderState> model(AnimalBody body, ModelPart root) {
        return body == AnimalBody.CHICKEN ? new AdultChickenModel(root) : new Quadruped(root);
    }

    /^* Vanilla gives young animals a body and a skin of their own. This one is a small adult with a large head. ^/
    private static MeshDefinition young(MeshDefinition adult, AnimalBody body) {
        MeshDefinition young = new MeshDefinition();
        adult.getRoot().getChildren().forEach(part -> young.getRoot().addOrReplaceChild(part.getKey(),
            part.getValue().transformed(pose -> part.getKey().equals("head")
                ? pose.translated(0.0F, body.youngHeadY, body.youngHeadZ)
                : pose.translated(0.0F, 24.0F, 0.0F).scaled(0.5F))));
        return young;
    }

    @Override
    public ChickenRenderState createRenderState() {
        return new ChickenRenderState();
    }

    @Override
    public void extractRenderState(T animal, ChickenRenderState state, float partialTick) {
        super.extractRenderState(animal, state, partialTick);
        state.setRenderData(WORN, look.worn.apply(animal));
        // Wings flap only in the air.
        state.flap = state.ageInTicks;
        state.flapSpeed = animal.onGround() ? 0.0F : 1.0F;
        if (look.onBack != null) {
            WorldCanvas canvas = new WorldCanvas(state.lightCoords);
            look.onBack.draw(animal, partialTick, canvas);
            state.setRenderData(ON_BACK, canvas);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ChickenRenderState animal) {
        return look.skin;
    }

    private static final class Quadruped extends QuadrupedModel<ChickenRenderState> {
        private Quadruped(ModelPart root) {
            super(root);
        }
    }

    private final class Additions extends RenderLayer<ChickenRenderState, EntityModel<ChickenRenderState>> {

        private final Quadruped wool = look.wool == null ? null : new Quadruped(SheepFurModel.createFurLayer().bakeRoot());
        private final Quadruped worn = look.wool == null ? null : new Quadruped(AnimalBody.playerSkinShape().bakeRoot());

        private Additions() {
            super(AnimalRenderer.this);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, ChickenRenderState animal,
                           float yaw, float pitch) {
            if (animal.isInvisible) return;
            if (wool != null) {
                ResourceLocation skin = animal.getRenderData(WORN);
                Quadruped shape = skin == null ? wool : worn;
                WorldCanvas canvas = new WorldCanvas(light);
                canvas.shape(RenderTypeCompat.cutout(skin == null ? look.wool : skin), (place, vertices) -> {
                    shape.setupAnim(animal);
                    shape.renderToBuffer(place, vertices, light, LivingEntityRenderer.getOverlayCoords(animal, 0.0F));
                });
                canvas.submit(pose, collector);
            }
            WorldCanvas onBack = animal.getRenderData(ON_BACK);
            if (onBack != null) onBack.submit(pose, collector);
        }
    }
    *///?} else {
    private static <T extends Mob> EntityModel<T> model(AnimalBody body, ModelPart root) {
        return body == AnimalBody.CHICKEN ? new ChickenModel<>(root) : new Quadruped<>(root, body);
    }

    @Override
    public ResourceLocation getTextureLocation(T animal) {
        return look.skin;
    }

    /** The model of a chicken takes this as the angle of its wings, which flap only in the air. */
    @Override
    protected float getBob(T animal, float partialTick) {
        float age = super.getBob(animal, partialTick);
        if (look.body != AnimalBody.CHICKEN) return age;
        return animal.onGround() ? 0.0F : Mth.sin(age) + 1.0F;
    }

    private static final class Quadruped<T extends Mob> extends QuadrupedModel<T> {
        private Quadruped(ModelPart root, AnimalBody body) {
            super(root, false, body.youngHeadY, body.youngHeadZ, 2.0F, 2.0F, 24);
        }
    }

    private final class Additions extends RenderLayer<T, EntityModel<T>> {

        private final Quadruped<T> wool =
            look.wool == null ? null : new Quadruped<>(SheepFurModel.createFurLayer().bakeRoot(), look.body);
        private final Quadruped<T> worn =
            look.wool == null ? null : new Quadruped<>(AnimalBody.playerSkinShape().bakeRoot(), look.body);

        private Additions() {
            super(AnimalRenderer.this);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T animal, float steps, float stride,
                           float partialTick, float age, float yaw, float pitch) {
            if (animal.isInvisible()) return;
            WorldCanvas canvas = new WorldCanvas(pose, buffers, light);
            if (wool != null) {
                ResourceLocation skin = look.worn.apply(animal);
                Quadruped<T> shape = skin == null ? wool : worn;
                int overlay = LivingEntityRenderer.getOverlayCoords(animal, 0.0F);
                getParentModel().copyPropertiesTo(shape);
                shape.setupAnim(animal, steps, stride, age, yaw, pitch);
                canvas.shape(RenderTypeCompat.cutout(skin == null ? look.wool : skin), (place, vertices) ->
                    shape.renderToBuffer(place, vertices, light, overlay/*? if <1.21 {*/, 1.0F, 1.0F, 1.0F, 1.0F/*?}*/));
            }
            if (look.onBack != null) {
                pose.pushPose();
                look.onBack.draw(animal, partialTick, canvas);
                pose.popPose();
            }
        }
    }
    //?}
}
