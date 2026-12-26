package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.JzaharBoss;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.util.Mth;

/**
 * J'zahar. One model holds the scholar, the gate that he becomes and the eye that watches over his end, and only what he is
 * in this moment is shown.
 */
final class JzaharLook {

    /** When the staff leaves his hand and the book comes out, in ticks of the move that begins the second phase. */
    private static final float STAFF_FREE = 18.0F;
    private static final float BOOK_OPEN = 19.0F;
    /** When the gate appears out of him and he is gone, in ticks of the move that begins the third phase. */
    private static final float GATE_COMES = 28.0F;
    private static final float SCHOLAR_GOES = 34.0F;
    private static final float FULL_GROWN = 44.0F;
    /** In ticks of his death: the gate breaks up around the scholar, he is dust, and the eye has opened over him. */
    private static final int SCHOLAR_BACK = 118;
    private static final int GATE_GONE = 126;
    private static final int DUST = 240;
    private static final int EYE = 150;

    /** The free staff in degrees: how far it stands in from its largest circle, and in pixels: how far it sinks when it lies. */
    private static final float FOLDED = 60.0F;
    private static final float SINKING = 24.0F;

    private JzaharLook() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.JZAHAR, look());
    }

    private static CreatureLook<BossMob> look() {
        return CreatureLook.<BossMob>of("jzahar", ACRef.id("textures/model/boss/jzahar.png"))
            .animated("jzahar")
            .pose((bones, boss, partialTick) -> pose(bones, (JzaharBoss) boss, partialTick))
            .scale(JzaharLook::scale)
            .eyes(ACRef.id("textures/model/boss/jzahar_glowmask.png"))
            .shadow(1.0F)
            .diesUpright()
            .deathRays("last_eye", 0.375F, 30, () -> ClientColors.current().get("lights/jzahar_death"), 1.0F, 1.0F, false,
                (boss, partialTick) -> boss.getACDeathTime() > JzaharBoss.DEATH_COLLAPSE
                    ? (boss.getACDeathTime() + partialTick) / JzaharBoss.DEATH_COLLAPSE : 0.0F);
    }

    /** The gate is larger than the scholar. */
    private static float scale(BossMob boss, float partialTick) {
        if (boss.phase() < 3) return 1.0F;
        float grown = 1.0F;
        if (boss.getACDeathTime() > 0) {
            grown = 1.0F - ease((boss.getACDeathTime() + partialTick - 60.0F) / (SCHOLAR_BACK - 60.0F));
        } else if (boss.moves().is(JzaharBoss.PHASE_THREE)) {
            grown = ease((boss.moves().time(partialTick) - GATE_COMES) / (FULL_GROWN - GATE_COMES));
        }
        return Mth.lerp(grown, 1.0F, JzaharBoss.GROWTH);
    }

    private static float ease(float progress) {
        float share = Mth.clamp(progress, 0.0F, 1.0F);
        return share * share * (3.0F - 2.0F * share);
    }

    private static void pose(Bones bones, JzaharBoss boss, float partialTick) {
        Motion motion = Motion.of(boss, partialTick);
        Moves moves = boss.moves();
        float time = moves.time(partialTick);
        int death = boss.getACDeathTime();
        int phase = boss.phase();
        boolean alive = death == 0;
        boolean opening = moves.is(JzaharBoss.PHASE_TWO);
        boolean tearing = moves.is(JzaharBoss.PHASE_THREE);
        boolean seated = moves.is(RestGoal.REST) || moves.is(RestGoal.RISE);

        boolean scholar = alive ? phase < 3 || tearing && time < SCHOLAR_GOES
            : death < DUST && (phase < 3 || death >= SCHOLAR_BACK);
        boolean gate = phase == 3 && (alive ? !tearing || time >= GATE_COMES : death < GATE_GONE);
        boolean staffFree = scholar && alive && (phase == 3 || phase == 2 && !(opening && time < STAFF_FREE));
        boolean reads = scholar && alive && (phase == 3 || phase == 2 && !(opening && time < BOOK_OPEN));
        bones.hide("scholar", !scholar);
        bones.hide("gatekeeper", !gate);
        bones.hide("staff", !alive || phase > 1 && !(opening && time < STAFF_FREE));
        bones.hide("staff_orbit", !staffFree);
        bones.hide("book", !reads && !(alive && phase == 1 && seated));
        bones.hide("book_closed", phase == 1 ? seated : !(opening && time < BOOK_OPEN));
        bones.hide("pages", !reads);
        bones.hide("last", death < EYE);
        bones.hide("sigil", !alive || !boss.hasSigil());

        if (alive) {
            motion.look(bones, "head");
            bones.turn("eye", motion.headPitch() * 0.5F, motion.headYaw() * 0.5F, 0.0F);
        }
        bones.turnY("sigil", motion.age() * 0.08F);
        bones.turnY("crystal", motion.age() * 0.05F);
        bones.turnY("pages_high", motion.age() * 0.03F);
        bones.turnY("pages_low", motion.age() * -0.025F);
        if (staffFree) staff(bones, boss, partialTick);
    }

    /** The staff goes around him where the server says, however he turns. When it lies its head points away from him. */
    private static void staff(Bones bones, JzaharBoss boss, float partialTick) {
        float lying = boss.staffLying(partialTick);
        float body = Mth.rotLerp(partialTick, boss.yBodyRotO, boss.yBodyRot);
        // At rest it stands to his right.
        float around = (boss.staffAngle(partialTick) - body - 90.0F) * Mth.DEG_TO_RAD;
        float folded = FOLDED * (1.0F - lying) * Mth.DEG_TO_RAD;
        bones.raise("staff_orbit", -SINKING * lying);
        bones.turnY("staff_orbit", around + folded);
        bones.turnY("staff_joint", -2.0F * folded);
        bones.turn("staff_loose", 0.0F, folded, -Mth.HALF_PI * lying);
    }
}
