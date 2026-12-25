package com.shinoow.abyssalcraft.core.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.platform.client.RenderTypeCompat;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Beams of light between two points of the world that fade within a few ticks. */
public final class Beams {

    private static final int MOST_BEAMS = 128;
    private static final int LONGEST_TIME = 40;
    private static final double LONGEST = 128.0D;
    private static final int SIDES = 8;
    private static final float RADIUS = 0.055F;
    private static final Vec3 LIGHT_DIRECTION = new Vec3(0.35D, 0.8D, -0.45D).normalize();
    private static final List<Beam> BEAMS = new ArrayList<>();

    /** The colours have an opacity. */
    private record Beam(ClientLevel level, Vec3 start, Vec3 end, int startColor, int endColor, int duration,
                        long startedAt) {}

    private Beams() {}

    public static void add(Vec3 start, Vec3 end, int startColor, int endColor, int ticks) {
        ClientLevel level = Minecraft.getInstance().level;
        double length = start.distanceTo(end);
        // A length that is no number fails the test as well.
        if (level == null || !(length > 1.0E-3D && length <= LONGEST)) return;
        if (BEAMS.size() >= MOST_BEAMS) BEAMS.remove(0);
        BEAMS.add(new Beam(level, start, end, startColor, endColor, Mth.clamp(ticks, 1, LONGEST_TIME),
            level.getGameTime()));
    }

    public static void draw(WorldCanvas canvas, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || BEAMS.isEmpty()) return;
        float now = level.getGameTime() + partialTick;
        BEAMS.removeIf(beam -> beam.level() != level || now - beam.startedAt() >= beam.duration());
        for (Beam beam : BEAMS) draw(canvas, beam, (now - beam.startedAt()) / beam.duration());
    }

    private static void draw(WorldCanvas canvas, Beam beam, float progress) {
        Vec3 direction = beam.end().subtract(beam.start());
        Vec3 aside = direction.cross(Math.abs(direction.y) < 0.9D * direction.length()
            ? new Vec3(0.0D, 1.0D, 0.0D) : new Vec3(1.0D, 0.0D, 0.0D)).normalize();
        Vec3 across = direction.cross(aside).normalize();
        double radius = RADIUS * (1.0F - progress * 0.25F);
        float fade = (1.0F - progress) * (1.0F - progress);
        canvas.pose().pushPose();
        // Near the beam, because the numbers of a vertex are too coarse far away from the origin of the world.
        canvas.pose().translate(beam.start().x(), beam.start().y(), beam.start().z());
        canvas.shape(RenderTypeCompat.colors(), (place, vertices) -> {
            for (int side = 0; side < SIDES; side++) {
                Vec3 left = edge(aside, across, side);
                Vec3 right = edge(aside, across, side + 1);
                float shade = 0.68F + 0.32F * (float) Math.max(0.0D, left.add(right).normalize().dot(LIGHT_DIRECTION));
                int start = shaded(beam.startColor(), shade, fade);
                int end = shaded(beam.endColor(), shade, fade);
                point(place, vertices, left.scale(radius), start);
                point(place, vertices, right.scale(radius), start);
                point(place, vertices, direction.add(right.scale(radius)), end);
                point(place, vertices, direction.add(left.scale(radius)), end);
            }
        });
        canvas.pose().popPose();
    }

    private static Vec3 edge(Vec3 aside, Vec3 across, int side) {
        double angle = Math.PI * 2.0D * side / SIDES;
        return aside.scale(Math.cos(angle)).add(across.scale(Math.sin(angle)));
    }

    private static void point(PoseStack place, VertexConsumer vertices, Vec3 at, int argb) {
        WorldCanvas.point(place, vertices, (float) at.x, (float) at.y, (float) at.z, argb);
    }

    private static int shaded(int argb, float shade, float fade) {
        return Math.round((argb >>> 24) * fade) << 24 | Math.round((argb >> 16 & 0xFF) * shade) << 16
            | Math.round((argb >> 8 & 0xFF) * shade) << 8 | Math.round((argb & 0xFF) * shade);
    }
}
