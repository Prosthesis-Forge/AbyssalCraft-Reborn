package com.shinoow.abyssalcraft.content.creature.client.look;

import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.content.creature.boss.ChagarothTentacle;
import com.shinoow.abyssalcraft.content.creature.boss.PlagueFog;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.PosedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** What Cha'garoth sends out: the tentacles that strike, and the plague that creeps over the floor. */
public final class ChagarothEffects {

    private static final PosedModel<ChagarothTentacle> TENTACLE = new PosedModel<>("effect/chagaroth_tentacle",
        ACRef.id("textures/model/boss/chagaroth_tentacle.png"), ChagarothEffects::bend);

    private static final int JOINTS = 10;
    /** The length of a joint in blocks, before the model grows, and how high its middle lies above the ground then. */
    private static final float JOINT = 11.0F / 16.0F;
    private static final float THICK = 0.2F;
    /** So many of the last joints lie flat on the ground after the blow, and those of a tentacle from the rock. */
    private static final int FLAT = 3;
    private static final int LONG_FLAT = 6;
    /** The rest of it is longer than the way by this, so that it can bend. */
    private static final float SLACK = 1.12F;
    private static final float LARGEST = 2.2F;
    /** The ticks before the blow in which it comes down. */
    private static final float FALLING = 5.0F;
    /** How large a tentacle of his wall is when it lets go of it. */
    private static final float IN_THE_WALL = 0.45F;

    private static final int FOG_LAYERS = 5;
    /** How high the lowest layer lies. */
    private static final float LOWEST = 0.12F;
    private static final ResourceLocation RING = ACRef.id("textures/model/omen.png");
    private static final int FOG_COLOR = 0xFFE0561E;

    private ChagarothEffects() {}

    /** The model starts at the root, with its front to the place that it strikes. */
    public static void tentacle(ChagarothTentacle tentacle, float partialTick, WorldCanvas canvas) {
        Vec3 root = tentacle.wayToRoot();
        float size = size(tentacle);
        canvas.pose().translate((float) root.x, (float) root.y, (float) root.z);
        canvas.pose().mulPose(Axis.YP.rotationDegrees((float) Mth.atan2(root.x, root.z) * Mth.RAD_TO_DEG));
        canvas.pose().scale(size, size, size);
        TENTACLE.draw(canvas, tentacle, partialTick);
    }

    private static int flat(ChagarothTentacle tentacle) {
        return tentacle.root() == ChagarothTentacle.Root.ROCK ? LONG_FLAT : FLAT;
    }

    /** How large it has to be so that it reaches its place. */
    private static float size(ChagarothTentacle tentacle) {
        float size = 1.0F;
        while (size < LARGEST && (JOINTS - flat(tentacle)) * JOINT * size < way(tentacle, size).length() * SLACK) size += 0.05F;
        return size;
    }

    /** The way from the root to the joint that lies on the ground first: over the ground and up. */
    private static Vec3 way(ChagarothTentacle tentacle, float size) {
        Vec3 root = tentacle.wayToRoot();
        return new Vec3(Math.max(root.horizontalDistance() - flat(tentacle) * JOINT * size * 0.5D, 0.1D), THICK * size - root.y, 0.0D);
    }

    /** Before the blow it rears up and leans back, then it comes down, lies there and shrinks away. */
    private static void bend(Bones bones, ChagarothTentacle tentacle, float partialTick) {
        float age = tentacle.tickCount + partialTick;
        float strikes = tentacle.strikesAt();
        float leaving = Mth.clamp((age - strikes - ChagarothTentacle.LYING) / ChagarothTentacle.LEAVING, 0.0F, 1.0F);
        boolean inWall = tentacle.root() == ChagarothTentacle.Root.FLANK;
        boolean inGround = tentacle.root() == ChagarothTentacle.Root.GROUND;
        float smallest = inWall ? IN_THE_WALL : 0.02F;
        float grown = age < strikes ? Mth.clamp(age / (strikes * 0.6F), 0.0F, 1.0F) : 1.0F - leaving * leaving;
        bones.swell("joint0", Mth.lerp(grown * (2.0F - grown), smallest, 1.0F));
        bones.hide("hole", inWall);
        bones.swell("hole", Math.min(1.0F, grown * 2.0F));
        if (inGround) bones.turnX("hole", -Mth.HALF_PI);

        int bent = JOINTS - flat(tentacle);
        float size = size(tentacle);
        Vec3 way = way(tentacle, size);
        float middle = (float) Mth.atan2(way.y, way.x);
        float spread = spread(bent, (float) way.length() / (JOINT * size));
        float fall = Mth.clamp((age - strikes + FALLING) / FALLING, 0.0F, 1.0F);
        float shake = age > strikes ? (float) Math.exp((strikes - age) * 0.35F) * Mth.sin((age - strikes) * 1.4F) * 0.25F : 0.0F;
        float before = 0.0F;
        for (int joint = 0; joint < JOINTS; joint++) {
            float along = joint / (JOINTS - 1.0F);
            float reared = (inGround ? 78.0F : 30.0F) * Motion.DEGREE + along * 1.5F + Mth.sin(age * 0.25F - joint * 0.6F) * 0.1F;
            float lying = joint < bent ? middle + spread * (1.0F - 2.0F * joint / (bent - 1.0F)) : Mth.sin(age * 0.5F - joint) * 0.03F;
            // The tip follows the root like that of a whip.
            float down = Mth.clamp(fall * 1.6F - along * 0.6F, 0.0F, 1.0F);
            float angle = Mth.lerp(down * down * (1.0F - leaving * 0.6F), reared, lying + shake * along);
            bones.turnX("joint" + joint, before - angle);
            before = angle;
        }
    }

    /** How far the first and the last of some joints turn away from their middle direction, so that they span so many lengths. */
    private static float spread(int joints, float lengths) {
        float low = 0.0F;
        float high = Mth.PI;
        for (int step = 0; step < 16; step++) {
            float angle = (low + high) * 0.5F;
            float span = 0.0F;
            for (int joint = 0; joint < joints; joint++) span += Mth.cos(angle * (1.0F - 2.0F * joint / (joints - 1.0F)));
            if (span > lengths) low = angle;
            else high = angle;
        }
        return low;
    }

    /** Some layers above each other, or without shaders a ring that shows how far it has come. */
    public static void fog(PlagueFog fog, float partialTick, WorldCanvas canvas) {
        int spread = Math.round(fog.spread(partialTick) * 255.0F);
        for (int layer = 0; layer < FOG_LAYERS; layer++) {
            float height = layer / (FOG_LAYERS - 1.0F);
            float above = Mth.lerp(height, LOWEST, PlagueFog.DEPTH);
            boolean drawn = canvas.ground(ShaderCompat.PLAGUE_FOG, 0xFF000000 | Math.round(height * 255.0F) << 16 | spread << 8, fog.radius(),
                squares -> {
                    for (Omen.Tile tile : fog.tiles()) {
                        if (tile.height() < above) squares.add(tile.west(), tile.north(), tile.east(), tile.south(), above);
                    }
                });
            if (!drawn) break;
            canvas.nextLayer();
            if (layer == FOG_LAYERS - 1) return;
        }
        float wide = fog.radius() * 2.0F * fog.spread(partialTick);
        canvas.pose().translate(0.0F, LOWEST, 0.0F);
        canvas.pose().mulPose(Axis.XP.rotationDegrees(-90.0F));
        canvas.pose().scale(wide, wide, 1.0F);
        canvas.picture(RING, WorldCanvas.FULL_LIGHT, FOG_COLOR);
    }
}
