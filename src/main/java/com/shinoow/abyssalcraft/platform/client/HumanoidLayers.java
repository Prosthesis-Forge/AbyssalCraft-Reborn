package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
//?}

/** What this mod draws on vanilla players and creatures with the shape of a human. */
final class HumanoidLayers {

    private HumanoidLayers() {}

    /**
     * A second, thicker layer over a suit of armor.
     *
     * @param worn whether an item of armor has it
     * @param legs the texture of the leggings
     * @param rest the texture of the other pieces
     */
    record ArmorShell(Predicate<ItemStack> worn, ResourceLocation legs, ResourceLocation rest) {

        private ResourceLocation texture(EquipmentSlot slot) {
            return slot == EquipmentSlot.LEGS ? legs : rest;
        }
    }

    /** The parts of the body that a piece of armor covers. */
    private static final Map<EquipmentSlot, List<String>> COVERED = Map.of(
        EquipmentSlot.CHEST, List.of("body", "right_arm", "left_arm"),
        EquipmentSlot.LEGS, List.of("body", "right_leg", "left_leg"),
        EquipmentSlot.FEET, List.of("right_leg", "left_leg"),
        EquipmentSlot.HEAD, List.of("head"/*? if <26.1 {*/, "hat"/*?}*/));

    /** @param distance from the body, in pixels */
    private static ModelPart boxes(float distance) {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(distance), 0.0F), 64, 32).bakeRoot();
    }

    //? if >=26.1 {
    /*static final class Shell<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

        private final ArmorShell shell;
        private final ModelPart inner = boxes(0.75F);
        private final ModelPart outer = boxes(1.25F);

        Shell(RenderLayerParent<S, M> parent, ArmorShell shell) {
            super(parent);
            this.shell = shell;
        }

        /^* Young creatures have a shape that the shell does not fit. ^/
        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S wearer, float yaw, float pitch) {
            if (wearer.isBaby) return;
            WorldCanvas canvas = new WorldCanvas(light);
            piece(canvas, wearer, EquipmentSlot.CHEST, wearer.chestEquipment);
            piece(canvas, wearer, EquipmentSlot.LEGS, wearer.legsEquipment);
            piece(canvas, wearer, EquipmentSlot.FEET, wearer.feetEquipment);
            piece(canvas, wearer, EquipmentSlot.HEAD, wearer.headEquipment);
            canvas.submit(pose, collector);
        }

        private void piece(WorldCanvas canvas, S wearer, EquipmentSlot slot, ItemStack stack) {
            if (!shell.worn.test(stack)) return;
            M body = getParentModel();
            ModelPart boxes = slot == EquipmentSlot.LEGS ? inner : outer;
            canvas.armor(shell.texture(slot), stack.hasFoil(), (place, vertices) -> {
                body.setupAnim(wearer);
                body.root().translateAndRotate(place);
                for (String name : COVERED.get(slot)) {
                    ModelPart part = boxes.getChild(name);
                    part.loadPose(body.root().getChild(name).storePose());
                    part.render(place, vertices, canvas.light(), OverlayTexture.NO_OVERLAY);
                }
            });
        }
    }

    private static final ContextKey<WorldCanvas> ON_HEAD = new ContextKey<>(ACRef.id("on_head"));

    /^* Draws the picture while the game takes down what a player looks like. ^/
    static AvatarRenderStateModifier drawOnHead(Picture<AbstractClientPlayer> picture) {
        return new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                if (!(avatar instanceof AbstractClientPlayer player)) return;
                WorldCanvas canvas = new WorldCanvas(state.lightCoords);
                picture.draw(player, state.partialTick, canvas);
                state.setRenderData(ON_HEAD, canvas);
            }
        };
    }

    /^* Something on the head of a player. ^/
    static final class OnHead extends RenderLayer<AvatarRenderState, PlayerModel> {

        OnHead(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState player,
                           float yaw, float pitch) {
            WorldCanvas canvas = player.getRenderData(ON_HEAD);
            if (canvas == null || player.isInvisible) return;
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            canvas.submit(pose, collector);
            pose.popPose();
        }
    }
    *///?} else {
    static final class Shell<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

        private final ArmorShell shell;
        private final ModelPart innerBoxes = boxes(0.75F);
        private final ModelPart outerBoxes = boxes(1.25F);
        private final HumanoidModel<T> inner = new HumanoidModel<>(innerBoxes);
        private final HumanoidModel<T> outer = new HumanoidModel<>(outerBoxes);

        Shell(RenderLayerParent<T, M> parent, ArmorShell shell) {
            super(parent);
            this.shell = shell;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T wearer, float steps, float stride,
                           float partialTick, float age, float yaw, float pitch) {
            WorldCanvas canvas = new WorldCanvas(pose, buffers, light);
            COVERED.forEach((slot, parts) -> {
                ItemStack stack = wearer.getItemBySlot(slot);
                if (!shell.worn.test(stack)) return;
                HumanoidModel<T> model = slot == EquipmentSlot.LEGS ? inner : outer;
                ModelPart boxes = slot == EquipmentSlot.LEGS ? innerBoxes : outerBoxes;
                getParentModel().copyPropertiesTo(model);
                model.setAllVisible(false);
                for (String part : parts) boxes.getChild(part).visible = true;
                canvas.armor(shell.texture(slot), stack.hasFoil(), (place, vertices) -> model.renderToBuffer(place,
                    vertices, light, OverlayTexture.NO_OVERLAY/*? if <1.21 {*/, 1.0F, 1.0F, 1.0F, 1.0F/*?}*/));
            });
        }
    }

    /** Something on the head of a player. */
    static final class OnHead extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

        private final Picture<AbstractClientPlayer> picture;

        OnHead(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
               Picture<AbstractClientPlayer> picture) {
            super(parent);
            this.picture = picture;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                           float steps, float stride, float partialTick, float age, float yaw, float pitch) {
            if (player.isInvisible()) return;
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            picture.draw(player, partialTick, new WorldCanvas(pose, buffers, light));
            pose.popPose();
        }
    }
    //?}
}
