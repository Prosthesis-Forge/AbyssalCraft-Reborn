package com.shinoow.abyssalcraft.content.creature.client.look;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.SacthothBoss;
import com.shinoow.abyssalcraft.content.creature.boss.SacthothImage;
import com.shinoow.abyssalcraft.content.creature.misc.DarknessWave;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.ShadowClaws;
import com.shinoow.abyssalcraft.content.equipment.SoulReaperItems;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.Picture;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import com.shinoow.abyssalcraft.platform.client.geo.PosedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Sacthoth with his blade, his false images, and what he does with the shadow. */
final class SacthothLook {

    private static final String MODEL = "shadowboss";
    private static final ResourceLocation SKIN = skin("sacthoth");
    private static final ResourceLocation EYES = skin("sacthoth_glowmask");
    private static final ResourceLocation DARKNESS = skin("sacthoth_darkness");

    /** From this tick of his death on the blade stands on its own, no longer in his hand. */
    private static final int BLADE_STANDS = 150;
    private static final float BLADE_SIZE = 2.35F;

    /** The ticks in which the breath leaves the hood, and how soon its parts follow each other at first and in the end. */
    private static final float EXHALES = 22.0F;
    private static final float EXHALED = 54.0F;
    private static final float GROWTH = 1.2F;
    private static final float ENDING = 0.5F;
    private static final int PARTS = 4;

    private static final int CLAWS = 5;
    private static final float PALM_DEPTH = 44.0F;

    /** The ball of darkness has so many sides around it and above each other, from below the ground up, in degrees. */
    private static final int SIDES = 32;
    private static final int ROWS = 8;
    private static final float BOTTOM = -15.0F;
    private static final float TOP = 75.0F;
    /** Without shaders: its widest piece, in blocks, and how high its pieces go, in degrees. */
    private static final float WIDEST = 8.0F;
    private static final float HIGHEST = 62.0F;

    private static final PosedModel<LivingEntity> BREATH = new PosedModel<>("effect/shadow_breath", skin("sacthoth_breath"),
        (bones, boss, partialTick) -> {
            float time = breathing((ModeledMob) boss, partialTick);
            bones.turnZ("stream", time * 0.45F);
            for (int part = 0; part < PARTS; part++) {
                // It comes out of the hood piece by piece, and in the end it leaves it in the same way.
                bones.hide("part_" + part, time < part * GROWTH || time > EXHALED - EXHALES - (PARTS - part) * ENDING);
                bones.turn("part_" + part, Mth.sin(time * 0.7F + part) * 0.05F, Mth.cos(time * 0.6F + part) * 0.05F, part * 0.4F);
            }
        });

    private static final PosedModel<ShadowClaws> HAND = new PosedModel<>("effect/shadow_claws", skin("sacthoth_claws"),
        (bones, claws, partialTick) -> {
            float open = 1.0F - claws.closed(partialTick);
            float risen = claws.risen(partialTick);
            bones.swell("pool", Math.max(risen, 0.01F));
            bones.raise("hand", (risen - 1.0F) * PALM_DEPTH);
            for (int claw = 0; claw < CLAWS; claw++) {
                bones.turnX("low_" + claw, -30.0F * Motion.DEGREE * open);
                bones.turnX("middle_" + claw, -34.0F * Motion.DEGREE * open);
                bones.turnX("tip_" + claw, -30.0F * Motion.DEGREE * open);
            }
        });

    private SacthothLook() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.SACTHOTH, SacthothLook.<BossMob>shadow()
            .pose((bones, boss, partialTick) -> pose(bones, (SacthothBoss) boss, partialTick))
            .leftHand("blade", 5.5F, 15.0F, 0.5F, BLADE_SIZE, boss -> blade(boss.getACDeathTime() < BLADE_STANDS))
            .leftHand("fallen", 8.0F, 5.2F, 1.6F, BLADE_SIZE, boss -> blade(boss.getACDeathTime() >= BLADE_STANDS))
            .growth("head", 0.0F, 60.0F, -6.0F, BREATH, boss -> breathing(boss, 0.0F) >= 0.0F));
        looks.add(BossEntities.SACTHOTH_IMAGE, SacthothLook.<SacthothImage>shadow().pose(SacthothLook::poseImage));
        looks.add(MiscEntities.SHADOW_CLAWS, Picture.<ShadowClaws>ofEntity(0.0F, (claws, partialTick, canvas) -> {
            canvas.pose().mulPose(Axis.YP.rotationDegrees(claws.getYRot()));
            HAND.draw(canvas, claws, partialTick);
        }));
        looks.add(MiscEntities.DARKNESS_WAVE, Picture.ofEntity(0.0F, SacthothLook::darkness));
    }

    private static <T extends ModeledMob> CreatureLook<T> shadow() {
        return CreatureLook.<T>of(MODEL, SKIN)
            .animated(MODEL)
            .eyes(EYES)
            .opacity(Shade::opacity)
            .shader(ShaderCompat.SHADOW, Shade::opacity)
            .diesUpright()
            .shadow(0.0F);
    }

    private static void pose(Bones bones, SacthothBoss boss, float partialTick) {
        boolean flat = boss.isFlat(partialTick);
        // A flat shadow has its eyes on the ground. In the death they open there once more.
        bones.hide("gaze", !flat && boss.isAlive());
        bones.hide("within_eyes", boss.phase() < 2);
        bones.hide("within_all", boss.phase() < 3);
        bones.hide("false_blade", true);
        // Among his images only his eyes cast light on the ground.
        bones.hide("glance", boss.phase() < 3 || flat || !boss.isAlive());
        if (!flat && boss.isAlive() && breathing(boss, partialTick) < 0.0F) Motion.of(boss, partialTick).look(bones, "head");
    }

    private static void poseImage(Bones bones, SacthothImage image, float partialTick) {
        boolean flat = image.isFlat(partialTick);
        bones.hide("gaze", !flat);
        bones.hide("glance", true);
        // It shares its bones with him, so what he hides has to be shown here.
        bones.hide("within_eyes", false);
        bones.hide("within_all", false);
        bones.hide("false_blade", false);
        if (!flat && image.isAlive()) Motion.of(image, partialTick).look(bones, "head");
    }

    private static ItemStack blade(boolean shown) {
        return shown ? SoulReaperItems.SOUL_REAPER_BLADE.get().getDefaultInstance() : ItemStack.EMPTY;
    }

    /** The ticks since the breath has left the hood, or a number below 0. */
    private static float breathing(ModeledMob boss, float partialTick) {
        float time = boss.moves().time(partialTick);
        return boss.moves().is(SacthothBoss.BREATH) && time >= EXHALES && time < EXHALED ? time - EXHALES : -1.0F;
    }

    private static void darkness(DarknessWave wave, float partialTick, WorldCanvas canvas) {
        float radius = Math.max(wave.radius(partialTick), 0.5F);
        int spread = 0xFF000000 | Math.round(wave.spread(partialTick) * 255.0F) << 16;
        boolean drawn = canvas.effect(ShaderCompat.DARKNESS, (place, vertices) -> {
            for (int row = 0; row < ROWS; row++) {
                for (int side = 0; side < SIDES; side++) {
                    onBall(place, vertices, side, row, radius, spread);
                    onBall(place, vertices, side + 1, row, radius, spread);
                    onBall(place, vertices, side + 1, row + 1, radius, spread);
                    onBall(place, vertices, side, row + 1, radius, spread);
                }
            }
        });
        if (!drawn) shreds(radius, canvas);
    }

    private static void onBall(PoseStack place, VertexConsumer vertices, int side, int row, float radius, int argb) {
        float around = (float) side / SIDES;
        float up = (float) row / ROWS;
        float tilt = Mth.lerp(up, BOTTOM, TOP) * Motion.DEGREE;
        float wide = Mth.cos(tilt) * radius;
        WorldCanvas.spot(place, vertices, Mth.cos(around * Mth.TWO_PI) * wide, Mth.sin(tilt) * radius, Mth.sin(around * Mth.TWO_PI) * wide,
            around, 1.0F - up, argb);
    }

    /** A ball of torn pieces. While it grows they grow with it, and from time to time there are twice as many. */
    private static void shreds(float radius, WorldCanvas canvas) {
        int around = 8;
        while (Mth.TWO_PI * radius / around > WIDEST) around *= 2;
        float width = Mth.TWO_PI * radius / around;
        float step = 360.0F / around;
        for (float tilt = -step; tilt < HIGHEST; tilt += step) {
            int pieces = Math.max(4, Math.round(around * Mth.cos(tilt * Motion.DEGREE)));
            for (int piece = 0; piece < pieces; piece++) {
                canvas.pose().pushPose();
                canvas.pose().mulPose(Axis.YP.rotationDegrees(360.0F * piece / pieces + tilt * 7.0F));
                canvas.pose().mulPose(Axis.XP.rotationDegrees(-tilt));
                canvas.pose().translate(0.0F, 0.0F, radius);
                canvas.pose().scale(width * 1.04F, width * 1.04F, 1.0F);
                canvas.picture(DARKNESS, WorldCanvas.FULL_LIGHT, WorldCanvas.WHITE);
                canvas.pose().popPose();
            }
        }
    }

    private static ResourceLocation skin(String name) {
        return ACRef.id("textures/model/boss/" + name + ".png");
    }
}
