package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Where head and tail of Asorah are in her animations, measured in her model, so that a blow meets what one sees. All
 * places are in blocks: x to her right, y up and z ahead of the middle between her feet.
 */
final class DragonPoses {

    /** The way of a part of the body: the tick, and how far it is ahead, up and to the right then, again and again. */
    private record Way(double... numbers) {

        private Vec3 at(float time) {
            int row = 0;
            while (row + 8 < numbers.length && numbers[row + 4] < time) row += 4;
            if (numbers.length == 4) return place(0);
            double share = (time - numbers[row]) / (numbers[row + 4] - numbers[row]);
            return place(row).lerp(place(row + 4), Math.max(0.0D, Math.min(share, 1.0D)));
        }

        private Vec3 place(int row) {
            return new Vec3(numbers[row + 3], numbers[row + 2], numbers[row + 1]);
        }
    }

    private static final Way FLYING = new Way(0, 9.5, 4.2, 0);
    private static final Way STANDING = new Way(0, 8.4, 6.3, 0);

    private static final Map<String, Way> HEAD = Map.ofEntries(
        Map.entry(DragonFlying.DIVE, new Way(0, 9.5, 4.2, 0, 18, 6.2, 8.4, 1.4, 22, 5.7, 9, -0.9,
            32, 9.8, 2.5, 0.1, 80, 9.5, 4.2, 0)),
        Map.entry(DragonFlying.STRAFE, new Way(0, 9.5, 4.2, 0, 10, 9.7, 2.9, 0, 32, 6.6, 7.3, 0, 36, 8.8, 1.1, -0.4,
            40, 7.7, -2.1, -0.3, 78, 8, -1.5, -0.5, 90, 9.6, 3.4, 0, 100, 9.5, 4.2, 0)),
        Map.entry(DragonFlying.GUST, new Way(0, 8.5, 6, 0, 8, 9.4, 4.5, 0, 18, 6.9, 7.4, 0, 28, 9, 5.6, 0, 34, 7.3, 7.1, 0,
            38, 9.3, 4.7, 0, 44, 8.5, 0.4, 0, 76, 8.5, 0.4, 0, 84, 8.5, 6, 0)),
        Map.entry(DragonFlying.LAND, new Way(0, 8.5, 6, 0, 42, 9.4, 3.2, 0, 66, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.BITE, new Way(0, 8.5, 6.3, 0, 8, 6.2, 7.1, 0, 12, 10.6, 1.8, 0, 24, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.RIGHT_CLAW, new Way(0, 8.5, 6.3, 0, 10, 7.9, 7.4, -0.5, 14, 10.2, 3.3, -0.3, 22, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.LEFT_CLAW, new Way(0, 8.5, 6.3, 0, 8, 7.9, 7.4, 0.5, 12, 10.2, 3.3, 0.3, 20, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.SLAM, new Way(0, 8.5, 6.3, 0, 14, 4.9, 9.6, 0, 18, 10.3, 2.3, 0, 20, 10.4, 1.7, 0, 46, 8.5, 6.2, 0)),
        Map.entry(DragonOnFoot.TAIL, new Way(0, 8.5, 6.3, 0, 8, 5.7, 5.5, 5.8, 14, 2.5, 5.2, 6.8, 16, 4.9, 5.2, 6.2,
            18, 8.5, 4.8, 2.4, 20, 8.5, 4.8, -2.2, 24, 4.1, 5.4, -6.7, 34, 8.3, 6.3, -1.5, 44, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.BREATH, new Way(0, 8.5, 6.3, 0, 10, 7.2, 5.8, 0, 22, 5, 9.3, 0.7, 28, 4.8, 4.6, 4.2,
            42, 6.9, 6.2, 0, 56, 4.9, 4.9, -4.1, 62, 6.2, 5.8, -3, 72, 9.8, 2.5, 0, 86, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.TAKEOFF, new Way(0, 8.5, 6.3, 0, 10, 8.8, 3.7, 0, 20, 8.6, 7.5, 0, 32, 9.5, 4.2, 0)),
        Map.entry(DragonOnFoot.LEAP, new Way(0, 8.5, 6.3, 0, 14, 6.8, 5.9, 0, 20, 9.1, 2.6, 0, 30, 8.4, -0.7, 0, 34, 9.5, 3.6, 0,
            58, 8.5, 6.3, 0)),
        Map.entry(DragonOnFoot.CRYSTALS, new Way(0, 8.5, 6.3, 0, 8, 7.3, 5.8, 0, 22, 4.9, 10.4, 0, 26, 10.3, 2.3, 0,
            28, 10.4, 1.6, 0, 66, 8.5, 6.3, 0)),
        Map.entry(DragonBoss.PHASE_TWO, new Way(0, 8.5, 6, 0, 10, 8.4, -0.5, 0, 16, 3.5, 11.4, 1.3, 36, 3.5, 11.1, -1.6,
            46, 3.1, 11.6, 0.8, 54, 8.6, 4.8, 0, 62, 8.5, 6, 0)),
        Map.entry(DragonBoss.PHASE_THREE, new Way(0, 8.5, 6, 0, 8, 5, 7.9, 4.3, 16, 2.1, 10.7, -1.8, 24, 2.1, 10.2, 2.6,
            34, 9.7, 2.7, 0.6, 46, 9.6, 2.3, 0, 58, 9.3, 6, 1.7, 64, 9.3, 5.9, -1.7, 84, 8.5, 6.3, 0)),
        Map.entry(DragonBoss.FALL, new Way(0, 8.6, 4, 0)),
        Map.entry(DragonBoss.STUNNED, new Way(0, 8.3, 4.5, 3.8, 4, 8.5, 2, 4, 80, 8.3, 1.9, 4.2, 98, 9, 3, -1.2, 106, 8.5, 6.3, 0)),
        Map.entry(RestGoal.REST, new Way(0, 3, 1.2, 6)),
        Map.entry(RestGoal.RISE, new Way(0, 3, 1.2, 6, 8, 3.9, 1.8, 6, 16, 8.1, 2.6, 3.8, 28, 8.1, 6.8, -1.6, 42, 9, 7.1, 0.9,
            50, 9, 7.1, -0.9, 70, 8.5, 6.3, 0)));

    /** The three parts of the tail while it sweeps. */
    private static final Way[] SWEEP = {
        new Way(0, -4.2, 3.2, 0, 14, -2.6, 3.3, -3.5, 20, -4.2, 3.1, 0.9, 24, -2.5, 3.1, 3.4, 44, -4.2, 3.2, 0),
        new Way(0, -6.2, 3, 0, 14, -2.3, 3.3, -5.4, 16, -3.5, 3.2, -4.9, 20, -6.2, 2.9, 1, 24, -1.9, 2.8, 5.2, 44, -6.2, 3, 0),
        new Way(0, -11, 2.9, 0, 6, -6.6, 3, -7.7, 10, -1, 2.6, -8.6, 14, 1, 2.4, -8.2, 18, -4.8, 2.3, -6.7, 20, -10.3, 2.3, -0.7,
            22, -3, 2.1, 9.1, 24, 2, 2.2, 6.3, 28, -0.2, 2.3, 8, 32, -5.7, 2.7, 8.1, 38, -10.2, 2.8, 3.7, 44, -11, 2.9, 0)};

    private DragonPoses() {}

    /** The middle of the head, some ticks after a move has begun. */
    static Vec3 head(@Nullable Move move, float time, boolean flies) {
        Way way = move == null ? null : HEAD.get(move.animation());
        return way == null ? (flies ? FLYING : STANDING).at(0.0F) : way.at(time);
    }

    static Vec3 sweepingTail(int part, float time) {
        return SWEEP[part].at(time);
    }
}
