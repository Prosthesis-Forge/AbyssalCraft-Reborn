package com.shinoow.abyssalcraft.content.creature.client.look;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.Dragon;
import com.shinoow.abyssalcraft.content.creature.boss.DragonBoss;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.misc.CoralGrowth;
import com.shinoow.abyssalcraft.content.creature.misc.LifeLink;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.Picture;
import com.shinoow.abyssalcraft.platform.client.RenderTypeCompat;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import com.shinoow.abyssalcraft.platform.client.geo.PosedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;

/**
 * Asorah with what the coral does for her, and her minions. Neck and tail follow the way the dragon has flown.
 */
final class DragonLooks {

    /** The ticks of her death in which light breaks out of her, in which she begins to crumble, and in which nothing is left. */
    private static final float DEATH_SHINES = 110.0F;
    private static final float DEATH_CRUMBLES = 132.0F;
    private static final float DEATH_TICKS = 200.0F;
    /** How many ticks a minion takes to appear. */
    private static final float GATHERING = 20.0F;
    /** How many ticks ago the body was where it is drawn. The head is ahead of it, the tail behind. */
    private static final int BODY = 7;
    private static final String[] NECK = {"neck", "neck2", "neck3", "head"};
    private static final int[] NECK_TICKS = {5, 3, 1, 0};
    private static final String[] TAIL = {"tail", "tail2", "tail3", "tail4"};
    private static final int[] TAIL_TICKS = {12, 15, 18, 22};

    private static final String SKIN = "boss/dragonboss";
    private static final ResourceLocation EYES = skin(SKIN + "_eyes");
    /** Her glow while she draws breath, and while she calls the crystals. */
    private static final ResourceLocation CHARGED = skin(SKIN + "_charged");
    private static final String[] SIDES = {"_right", "_left", "_right_tip", "_left_tip"};

    private static final int BREATH_PARTS = 5;
    /** So many ticks each part of the breath follows the one before it. */
    private static final float BREATH_PACE = 0.7F;

    private static final int SPIKES = 7;
    private static final int BUDS = 9;
    /** How deep in the ground the crystals are at first, in pixels. */
    private static final float DEPTH = 48.0F;
    private static final float ABOVE_GROUND = 0.03F;

    /** The beam is drawn in pieces, so that knots of light can run through it. */
    private static final int BEAM_PIECES = 28;
    private static final int BEAM_SIDES = 4;
    private static final float BEAM_CORE = 0.09F;
    private static final float BEAM_HAZE = 0.24F;

    private static final PosedModel<LivingEntity> BREATH = new PosedModel<LivingEntity>("effect/coral_breath",
        skin(SKIN + "_breath"),
        (bones, creature, partialTick) -> {
            DragonBoss dragon = (DragonBoss) creature;
            float time = dragon.breathes(partialTick);
            float left = dragon.breathesOn(partialTick);
            bones.turnZ("stream", time * 0.5F);
            for (int part = 0; part < BREATH_PARTS; part++) {
                // It leaves the mouth piece by piece, and in the end nothing follows.
                bones.hide("part_" + part, time < part * BREATH_PACE || left < (BREATH_PARTS - part) * BREATH_PACE);
                bones.turn("part_" + part, Mth.sin(time * 0.9F + part) * 0.04F, Mth.cos(time * 0.8F + part) * 0.04F, part * 0.5F);
            }
        }).glowing();

    private static final PosedModel<CoralGrowth> GROWTH = new PosedModel<CoralGrowth>("effect/coral_growth", skin(SKIN + "_growth"),
        (bones, coral, partialTick) -> {
            bones.hide("sheaf", coral.isPool() || coral.risen(0, partialTick) <= 0.0F);
            bones.hide("buds", !coral.isPool());
            for (int spike = 0; spike < SPIKES; spike++) {
                bones.raise("spike_" + spike, (coral.risen(spike, partialTick) - 1.0F) * DEPTH);
            }
            bones.raise("crust", (coral.risen(0, partialTick) - 1.0F) * 6.0F);
            for (int bud = 0; bud < BUDS; bud++) bones.swell("bud_" + bud, Math.max(coral.risen(bud, partialTick), 0.01F));
        }).glowing();

    private DragonLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.DRAGON_BOSS, asorah());
        looks.add(BossEntities.DRAGON_MINION, minion());
        looks.add(MiscEntities.CORAL_GROWTH, Picture.ofEntity(0.0F, DragonLooks::coral));
        looks.add(MiscEntities.LIFE_LINK, Picture.ofEntity(0.0F, DragonLooks::beam));
    }

    private static CreatureLook<BossMob> asorah() {
        return DragonLooks.<BossMob>look("dragon", SKIN)
            .place((boss, poseStack, partialTick) -> place((DragonBoss) boss, poseStack, partialTick))
            .pose((bones, boss, partialTick) -> pose(bones, (DragonBoss) boss, partialTick))
            .eyes(boss -> isCharged((DragonBoss) boss) ? CHARGED : EYES)
            .scale(2.0F)
            .shadow(3.0F)
            .diesUpright()
            .growth("head", 0.0F, 17.0F, -90.0F, BREATH, boss -> ((DragonBoss) boss).breathes(0.0F) >= 0.0F)
            .dissolve(skin(SKIN + "_exploding"), (boss, partialTick) -> dying(boss, partialTick, DEATH_CRUMBLES))
            .deathRays("body", 0.5F, 30, () -> ClientColors.current().get("lights/asorah_death"), 10.0F, 2.0F, true,
                (boss, partialTick) -> dying(boss, partialTick, DEATH_SHINES));
    }

    private static void place(DragonBoss dragon, PoseStack poseStack, float partialTick) {
        poseStack.mulPose(Axis.YP.rotationDegrees(-dragon.pastYaw(BODY, partialTick)));
        poseStack.mulPose(Axis.XP.rotationDegrees(dragon.pitch(partialTick)));
    }

    private static void pose(Bones bones, DragonBoss dragon, float partialTick) {
        for (String side : SIDES) {
            bones.hide("sail" + side, dragon.isTorn());
            bones.hide("rags" + side, !dragon.isTorn());
        }
        bones.hide("grave", dragon.isAlive());
        // A dead dragon does not follow anything, and the animations of the moves leave some room for it.
        if (dragon.isAlive()) pose(bones, (LivingEntity) dragon, partialTick);
    }

    private static boolean isCharged(DragonBoss dragon) {
        return dragon.breathes(0.0F) >= 0.0F || dragon.drawsBreath();
    }

    /** A pool of light with buds in it, or a sheaf of crystals. */
    private static void coral(CoralGrowth coral, float partialTick, WorldCanvas canvas) {
        if (coral.isPool()) {
            canvas.pose().pushPose();
            canvas.pose().translate(0.0F, ABOVE_GROUND, 0.0F);
            int bright = Math.round(coral.risen(0, partialTick) * 255.0F);
            canvas.ground(ShaderCompat.OMEN, bright << 24 | CoralGrowth.COLOR, CoralGrowth.RADIUS, squares -> coral.tiles()
                .forEach(tile -> squares.add(tile.west(), tile.north(), tile.east(), tile.south(), tile.height())));
            canvas.pose().popPose();
        }
        canvas.pose().mulPose(Axis.YP.rotationDegrees(coral.getYRot()));
        GROWTH.draw(canvas, coral, partialTick);
    }

    /** A beam in which knots of light run from the ghost to Asorah. */
    private static void beam(LifeLink link, float partialTick, WorldCanvas canvas) {
        Vec3 start = link.start(partialTick);
        Vec3 end = link.end(partialTick);
        if (start == null || end == null) return;
        Vec3 origin = link.getPosition(partialTick);
        Vec3 way = end.subtract(start);
        Vec3 aside = way.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (aside.lengthSqr() < 1.0E-4D) return;
        aside = aside.normalize();
        Vec3 across = way.cross(aside).normalize();
        canvas.pose().translate(start.x - origin.x, start.y - origin.y, start.z - origin.z);
        float time = (link.tickCount + partialTick) * 0.09F;
        beam(canvas, way, aside, across, time, BEAM_HAZE, 0x55000000 | CoralGrowth.COLOR);
        canvas.nextLayer();
        beam(canvas, way, aside, across, time, BEAM_CORE, 0xE6D8FFF4);
    }

    private static void beam(WorldCanvas canvas, Vec3 way, Vec3 aside, Vec3 across, float time, float radius, int argb) {
        canvas.shape(RenderTypeCompat.colors(), (place, vertices) -> {
            for (int piece = 0; piece < BEAM_PIECES; piece++) {
                for (int side = 0; side < BEAM_SIDES; side++) {
                    point(place, vertices, way, aside, across, time, radius, piece, side, argb);
                    point(place, vertices, way, aside, across, time, radius, piece, side + 1, argb);
                    point(place, vertices, way, aside, across, time, radius, piece + 1, side + 1, argb);
                    point(place, vertices, way, aside, across, time, radius, piece + 1, side, argb);
                }
            }
        });
    }

    private static void point(PoseStack place, VertexConsumer vertices, Vec3 way, Vec3 aside, Vec3 across, float time, float radius,
                              int piece, int side, int argb) {
        float along = (float) piece / BEAM_PIECES;
        float knot = Mth.sin((along * 4.0F - time) * Mth.TWO_PI);
        double width = radius * (1.0F + 0.9F * Math.max(knot, 0.0F) * knot);
        double angle = Math.PI * 2.0D * side / BEAM_SIDES;
        Vec3 at = way.scale(along).add(aside.scale(Math.cos(angle) * width)).add(across.scale(Math.sin(angle) * width));
        WorldCanvas.point(place, vertices, (float) at.x, (float) at.y, (float) at.z, argb);
    }

    /** A skeleton within a skin that the shader thins out. Without shaders all of it is translucent. */
    private static CreatureLook<EliteMob> minion() {
        return DragonLooks.<EliteMob>look("dragonminion", "elite/dragonminion")
            .shadow(0.75F)
            .diesUpright()
            .opacity((ghost, partialTick) -> 0.7F * presence(ghost, partialTick))
            .shader(ShaderCompat.GHOST, DragonLooks::presence);
    }

    /** A ghost gathers out of the air, and dissolves when it dies. */
    private static float presence(EliteMob ghost, float partialTick) {
        return ghost.isAlive() ? Math.min((ghost.tickCount + partialTick) / GATHERING, 1.0F)
            : 1.0F - 0.9F * Motion.of(ghost, partialTick).dying();
    }

    private static ResourceLocation skin(String texture) {
        return ACRef.id("textures/model/" + texture + ".png");
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> look(String model, String texture) {
        return CreatureLook.<T>of(model, skin(texture))
            .animated(model)
            .eyes(skin(texture + "_eyes"))
            .place(DragonLooks::place)
            .pose(DragonLooks::pose);
    }

    /** How far her death has come from a tick of it on, from 0 to 1. */
    private static float dying(BossMob boss, float partialTick, float from) {
        return Mth.clamp((boss.getACDeathTime() + partialTick - from) / (DEATH_TICKS - from), 0.0F, 1.0F);
    }

    private static void place(LivingEntity creature, PoseStack poseStack, float partialTick) {
        Dragon dragon = (Dragon) creature;
        double climb = dragon.pastY(5, partialTick) - dragon.pastY(10, partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(-dragon.pastYaw(BODY, partialTick)));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) Mth.clamp(climb * 10.0D, -45.0D, 45.0D)));
    }

    private static void pose(Bones bones, LivingEntity creature, float partialTick) {
        Dragon dragon = (Dragon) creature;
        follow(bones, dragon, NECK, NECK_TICKS, partialTick, -1.0F);
        follow(bones, dragon, TAIL, TAIL_TICKS, partialTick, 1.0F);
    }

    /** Turns each bone by what the course has changed between its own moment and that of the bone it hangs on. */
    private static void follow(Bones bones, Dragon dragon, String[] chain, int[] ticks, float partialTick, float lift) {
        float yaw = dragon.pastYaw(BODY, partialTick);
        double height = dragon.pastY(BODY, partialTick);
        for (int index = 0; index < chain.length; index++) {
            float ownYaw = dragon.pastYaw(ticks[index], partialTick);
            double ownHeight = dragon.pastY(ticks[index], partialTick);
            float turn = Mth.clamp(Mth.wrapDegrees(ownYaw - yaw) * 1.5F, -30.0F, 30.0F) * Motion.DEGREE;
            float rise = (float) Mth.clamp((ownHeight - height) * 0.15D, -0.25D, 0.25D) * lift;
            bones.turn(chain[index], rise, turn, 0.0F);
            yaw = ownYaw;
            height = ownHeight;
        }
    }
}
