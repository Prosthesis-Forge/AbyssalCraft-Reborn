package com.shinoow.abyssalcraft.platform.client.geo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import com.shinoow.abyssalcraft.platform.client.ArmorRenderCompat;
import com.shinoow.abyssalcraft.platform.client.DeathRayRenderCompat;
import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Draws a creature the way its {@link CreatureLook} says. */
public final class CreatureRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {

    /** From the middle of the palm to the point where vanilla hangs an item. */
    private static final float GRIP = 2.0F;
    private static final float ITEM_ON_HEAD = 0.625F;
    private static final float SKULL_ON_HEAD = 1.1875F;

    private final CreatureLook<T> look;

    private CreatureRenderer(EntityRendererProvider.Context context, CreatureLook<T> look) {
        super(context, new PosedGeoModel<>("entity/" + look.model, look.animations, look.skin) {
            @Override
            void pose(T creature, float partialTick) {
                look.pose.apply(this, creature, partialTick);
            }
        });
        this.look = look;
        this.shadowRadius = look.shadow;
        addRenderLayer(new WholeModel());
        addRenderLayer(new OnBones());
    }

    public static <T extends LivingEntity & GeoEntity> EntityRendererProvider<T> of(CreatureLook<T> look) {
        return context -> new CreatureRenderer<>(context, look);
    }

    @Override
    public RenderType getRenderType(T creature, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        RenderType usual = super.getRenderType(creature, texture, buffers, partialTick);
        if (creature.isInvisible()) return usual;
        if (dissolved(creature, partialTick) > 0.0F) return RenderType.dragonExplosionAlpha(look.dissolve.mask());
        return opacity(creature, partialTick) < 1.0F ? RenderType.entityTranslucent(texture) : usual;
    }

    @Override
    public Color getRenderColor(T creature, float partialTick, int packedLight) {
        Color usual = super.getRenderColor(creature, partialTick, packedLight);
        if (creature.isInvisible()) return usual;
        float dissolved = dissolved(creature, partialTick);
        if (dissolved > 0.0F) return Color.ofRGBA(1.0F, 1.0F, 1.0F, dissolved);
        return look.opacity == null ? usual : Color.ofRGBA(1.0F, 1.0F, 1.0F, opacity(creature, partialTick));
    }

    /** A creature with a death of its own does not turn red for all of it. */
    @Override
    public int getPackedOverlay(T creature, float whiteness, float partialTick) {
        return look.fallsOver ? super.getPackedOverlay(creature, whiteness, partialTick)
            : OverlayTexture.pack(OverlayTexture.u(whiteness), OverlayTexture.v(creature.hurtTime > 0));
    }

    @Override
    protected float getDeathMaxRotation(T creature) {
        return look.fallsOver ? super.getDeathMaxRotation(creature) : 0.0F;
    }

    @Override
    public void scaleModelForRender(float width, float height, PoseStack poseStack, T creature, BakedGeoModel model,
                                    boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        float scale = look.scale.of(creature, partialTick);
        super.scaleModelForRender(scale, scale, poseStack, creature, model, isReRender, partialTick, packedLight,
            packedOverlay);
    }

    //? if >=1.21 {
    /*@Override
    protected void applyRotations(T creature, PoseStack poseStack, float age, float yaw, float partialTick,
                                  float nativeScale) {
        if (look.placement == null) super.applyRotations(creature, poseStack, age, yaw, partialTick, nativeScale);
        else look.placement.place(creature, poseStack, partialTick);
    }
    *///?} else {
    @Override
    protected void applyRotations(T creature, PoseStack poseStack, float age, float yaw, float partialTick) {
        if (look.placement == null) super.applyRotations(creature, poseStack, age, yaw, partialTick);
        else look.placement.place(creature, poseStack, partialTick);
    }
    //?}

    private float opacity(T creature, float partialTick) {
        return look.opacity == null ? 1.0F : look.opacity.of(creature, partialTick);
    }

    private float dissolved(T creature, float partialTick) {
        return look.dissolve == null ? 0.0F : Math.min(look.dissolve.progress().of(creature, partialTick), 1.0F);
    }

    /** The passes that draw the whole model once more. */
    private final class WholeModel extends GeoRenderLayer<T> {

        WholeModel() {
            super(CreatureRenderer.this);
        }

        @Override
        public void render(PoseStack poseStack, T creature, BakedGeoModel model, RenderType renderType,
                           MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight,
                           int packedOverlay) {
            if (creature.isInvisible()) return;
            if (dissolved(creature, partialTick) > 0.0F) {
                ModelRenderCompat.renderAgain(renderer, model, creature, poseStack, buffers,
                    RenderType.entityDecal(getTextureLocation(creature)), partialTick, packedLight,
                    ModelRenderCompat.WHITE);
            }
            if (look.overlay != null) {
                ModelRenderCompat.renderAgain(renderer, model, creature, poseStack, buffers,
                    RenderType.armorCutoutNoCull(look.overlay), partialTick, packedLight, ModelRenderCompat.WHITE);
            }
            ResourceLocation eyes = look.eyes.apply(creature);
            if (eyes != null) {
                ModelRenderCompat.renderAgain(renderer, model, creature, poseStack, buffers,
                    RenderType.eyes(eyes), partialTick, LightTexture.FULL_BRIGHT,
                    ModelRenderCompat.eyesColor(opacity(creature, partialTick)));
            }
        }
    }

    /** Everything that hangs on a single bone and moves with it. */
    private final class OnBones extends GeoRenderLayer<T> {

        private final Map<String, List<Part<T>>> parts = new HashMap<>();

        OnBones() {
            super(CreatureRenderer.this);
            if (look.armor != null) {
                look.armor.bones().forEach((slot, bones) -> {
                    for (String bone : bones) add(bone, new ArmorPart<>(look.armor, slot, bone));
                });
            }
            if (look.headItem != null) add(look.headItem.bone(), new HeadItemPart<>(look.headItem));
            look.held.forEach(held -> add(held.bone(), new HeldPart<>(held)));
            look.growths.forEach(growth -> add(growth.bone(), new GrowthPart<>(growth)));
            look.rays.forEach(rays -> add(rays.bone(), new RaysPart<>(rays)));
        }

        private void add(String bone, Part<T> part) {
            parts.computeIfAbsent(bone, name -> new ArrayList<>()).add(part);
        }

        @Override
        public void renderForBone(PoseStack poseStack, T creature, GeoBone bone, RenderType renderType,
                                  MultiBufferSource buffers, VertexConsumer buffer, float partialTick,
                                  int packedLight, int packedOverlay) {
            List<Part<T>> onBone = parts.get(bone.getName());
            if (onBone == null || creature.isInvisible()) return;
            for (Part<T> part : onBone) {
                poseStack.pushPose();
                part.draw(renderer, poseStack, creature, bone, buffers, partialTick, packedLight);
                poseStack.popPose();
            }
            // The rest of the model goes on in the buffer that the parts have switched away from.
            buffers.getBuffer(renderType);
        }
    }

    /** Something at a bone. The current place is the origin of the model, turned with the bone. */
    private interface Part<T extends LivingEntity & GeoEntity> {
        void draw(GeoRenderer<T> renderer, PoseStack poseStack, T creature, GeoBone bone, MultiBufferSource buffers,
                  float partialTick, int packedLight);
    }

    private record ArmorPart<T extends LivingEntity & GeoEntity>(CreatureLook.Armor armor, EquipmentSlot slot,
                                                                String boneName) implements Part<T> {
        @Override
        public void draw(GeoRenderer<T> renderer, PoseStack poseStack, T creature, GeoBone bone,
                         MultiBufferSource buffers, float partialTick, int packedLight) {
            ItemStack stack = creature.getItemBySlot(slot);
            if (stack.isEmpty()) return;
            CreatureLook.ArmorSkin skin = armor.skins().apply(stack, slot);
            if (skin == null) return;
            BakedGeoModel model = GeckoLibCache.getBakedModels()
                .get(slot == EquipmentSlot.LEGS ? armor.inner() : armor.outer());
            Optional<GeoBone> shell = model == null ? Optional.empty() : model.getBone(boneName);
            if (shell.isEmpty()) return;

            VertexConsumer base = ArmorRenderCompat.armorBuffer(buffers, RenderType.armorCutoutNoCull(skin.texture()),
                stack.hasFoil());
            ModelRenderCompat.render(renderer, shell.get(), poseStack, base, packedLight, OverlayTexture.NO_OVERLAY,
                ModelRenderCompat.opaque(skin.color()));
            if (skin.overlay() == null) return;
            ModelRenderCompat.render(renderer, shell.get(), poseStack,
                buffers.getBuffer(RenderType.armorCutoutNoCull(skin.overlay())), packedLight,
                OverlayTexture.NO_OVERLAY, ModelRenderCompat.WHITE);
        }
    }

    private record HeadItemPart<T extends LivingEntity & GeoEntity>(CreatureLook.HeadItem head) implements Part<T> {
        @Override
        public void draw(GeoRenderer<T> renderer, PoseStack poseStack, T creature, GeoBone bone,
                         MultiBufferSource buffers, float partialTick, int packedLight) {
            ItemStack stack = creature.getItemBySlot(EquipmentSlot.HEAD);
            if (stack.isEmpty() || ArmorRenderCompat.isArmor(stack, EquipmentSlot.HEAD)) return;
            move(poseStack, head.x(), head.y(), head.z());
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof AbstractSkullBlock) {
                float scale = SKULL_ON_HEAD * head.size();
                poseStack.scale(scale, scale, scale);
                poseStack.translate(0.0F, 0.25F, 0.0F);
            } else {
                float scale = ITEM_ON_HEAD * head.size();
                poseStack.scale(scale, scale, scale);
            }
            drawItem(poseStack, creature, stack, ItemDisplayContext.HEAD, false, buffers, packedLight);
        }
    }

    private record HeldPart<T extends LivingEntity & GeoEntity>(CreatureLook.Held<T> held) implements Part<T> {
        @Override
        public void draw(GeoRenderer<T> renderer, PoseStack poseStack, T creature, GeoBone bone,
                         MultiBufferSource buffers, float partialTick, int packedLight) {
            ItemStack stack = held.item().apply(creature);
            if (stack.isEmpty()) return;
            move(poseStack, held.x(), held.y(), held.z() - GRIP);
            poseStack.scale(held.scale(), held.scale(), held.scale());
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            drawItem(poseStack, creature, stack, held.leftHand() ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, held.leftHand(), buffers, packedLight);
        }
    }

    private record GrowthPart<T extends LivingEntity & GeoEntity>(CreatureLook.Growth<T> growth) implements Part<T> {
        @Override
        public void draw(GeoRenderer<T> renderer, PoseStack poseStack, T creature, GeoBone bone,
                         MultiBufferSource buffers, float partialTick, int packedLight) {
            if (!growth.shown().test(creature)) return;
            move(poseStack, growth.x(), growth.y(), growth.z());
            growth.model().draw(poseStack, buffers, packedLight, creature, partialTick);
        }
    }

    private record RaysPart<T extends LivingEntity & GeoEntity>(CreatureLook.Rays<T> rays) implements Part<T> {
        @Override
        public void draw(GeoRenderer<T> renderer, PoseStack poseStack, T creature, GeoBone bone,
                         MultiBufferSource buffers, float partialTick, int packedLight) {
            float progress = rays.progress().of(creature, partialTick);
            if (progress <= 0.0F) return;
            poseStack.translate(bone.getPivotX() / 16.0F, bone.getPivotY() / 16.0F, bone.getPivotZ() / 16.0F);
            poseStack.scale(rays.scale(), rays.scale(), rays.scale());
            int color = rays.color().getAsInt();
            DeathRayRenderCompat.render(poseStack, buffers, progress, rays.count(), color >> 16 & 255,
                color >> 8 & 255, color & 255, rays.lengthFade(), rays.radiusFade(), rays.clampFade());
        }
    }

    /** Moves to a point of the model file, whose x axis runs the other way than that of the drawn model. */
    private static void move(PoseStack poseStack, float x, float y, float z) {
        poseStack.translate(-x / 16.0F, y / 16.0F, z / 16.0F);
    }

    private static void drawItem(PoseStack poseStack, LivingEntity creature, ItemStack stack, ItemDisplayContext context,
                                 boolean leftHand, MultiBufferSource buffers, int packedLight) {
        Minecraft.getInstance().getItemRenderer().renderStatic(creature, stack, context, leftHand, poseStack, buffers,
            creature.level(), packedLight, OverlayTexture.NO_OVERLAY, creature.getId());
    }
}
