package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.ChagarothBoss;
import com.shinoow.abyssalcraft.content.creature.boss.ChagarothHead;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;

/**
 * Cha'garoth in the wall of his lair. His animations do most of it. The heads turn to whoever he looks at, broken ones
 * show their wounds, a tentacle that is out striking is not in the wall, and in each phase more eyes open around him.
 */
final class ChagarothLook {

    private static final int TENTACLES = 8;
    private static final int EYES = 10;
    /** How many eyes are open in each phase. */
    private static final int[] OPEN = {2, 6, EYES};
    /** An eye shuts for some ticks, and each one at another time. */
    private static final float BLINKING = 110.0F;
    private static final float SHUT = 5.0F;

    private ChagarothLook() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.CHAGAROTH, CreatureLook.<BossMob>of("chagaroth", ACRef.id("textures/model/boss/chagaroth.png"))
            .animated("chagaroth")
            .eyes(ACRef.id("textures/model/boss/chagaroth_eyes.png"))
            .pose((bones, boss, partialTick) -> pose(bones, (ChagarothBoss) boss, partialTick))
            .shadow(0.0F)
            .diesUpright());
    }

    private static void pose(Bones bones, ChagarothBoss boss, float partialTick) {
        for (ChagarothHead head : ChagarothHead.values()) {
            bones.hide(head == ChagarothHead.MIDDLE ? "wound" : head.id() + "_wound", !boss.isBroken(head));
        }
        for (int tentacle = 0; tentacle < TENTACLES; tentacle++) bones.hide("tentacle" + (tentacle + 1), boss.isLashing(tentacle));
        float age = boss.tickCount + partialTick;
        for (int eye = 1; eye <= EYES; eye++) {
            boolean open = eye <= OPEN[boss.phase() - 1] && !boss.isDeadOrDying() && (age + eye * 37.0F) % BLINKING > SHUT;
            bones.hide("eye" + eye + "_lid", open);
        }
        if (!boss.isDeadOrDying()) look(bones, boss, partialTick);
    }

    /** The middle head turns the most. The others bend after it. */
    private static void look(Bones bones, ChagarothBoss boss, float partialTick) {
        Motion motion = Motion.of(boss, partialTick);
        float attention = boss.attention(partialTick);
        float yaw = motion.headYaw() * attention;
        float pitch = motion.headPitch() * attention;
        if (!boss.isBroken(ChagarothHead.MIDDLE)) {
            bones.turnY("neck1", yaw * 0.65F);
            bones.turn("head", pitch * 0.5F, yaw * 0.35F, 0.0F);
        }
        for (ChagarothHead head : new ChagarothHead[] {ChagarothHead.RIGHT, ChagarothHead.LEFT}) {
            if (boss.isBroken(head)) continue;
            bones.turnY(head.id() + "_neck1", yaw * 0.25F);
            bones.turn(head.id() + "_head", pitch * 0.4F, yaw * 0.35F, 0.0F);
        }
    }
}
