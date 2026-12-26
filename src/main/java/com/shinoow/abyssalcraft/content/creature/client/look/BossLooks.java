package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.equipment.SoulReaperItems;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Cha'garoth, J'zahar and Sacthoth. */
final class BossLooks {

    /** J'zahar's death: first he sinks to the ground, then light breaks out of him. */
    private static final int JZAHAR_BURSTS = 400;

    private BossLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.CHAGAROTH, chagaroth());
        looks.add(BossEntities.JZAHAR, jzahar());
        looks.add(BossEntities.SACTHOTH, sacthoth());
    }

    private static CreatureLook<BossMob> chagaroth() {
        return CreatureLook.<BossMob>of("chagaroth", ACRef.id("textures/model/boss/chagaroth.png"))
            .pose(BossLooks::chagaroth)
            .diesUpright();
    }

    private static CreatureLook<BossMob> jzahar() {
        return CreatureLook.<BossMob>of("jzahar", ACRef.id("textures/model/boss/jzahar.png"))
            .pose(BossLooks::jzahar)
            .eyes(ACRef.id("textures/model/boss/jzahar_glowmask.png"))
            .shadow(1.0F)
            .diesUpright()
            .deathRays("body", 0.375F, 30, () -> ClientColors.current().get("lights/jzahar_death"), 1.0F, 1.0F, false,
                (boss, partialTick) -> boss.getACDeathTime() > JZAHAR_BURSTS
                    ? (boss.getACDeathTime() + partialTick) / JZAHAR_BURSTS : 0.0F);
    }

    private static CreatureLook<BossMob> sacthoth() {
        return CreatureLook.<BossMob>of("shadowboss", ACRef.id("textures/model/boss/sacthoth.png"))
            .pose(BossLooks::sacthoth)
            .eyes(ACRef.id("textures/model/boss/sacthoth_glowmask.png"))
            .opacity(Shade::opacity)
            .shadow(0.0F)
            .diesUpright()
            .leftHand("leftarm2", 10.5F, 25.0F, 0.0F, 1.2F, boss -> boss.getACDeathTime() > 0
                ? ItemStack.EMPTY : SoulReaperItems.SOUL_REAPER_BLADE.get().getDefaultInstance());
    }

    private static void chagaroth(Bones bones, BossMob boss, float partialTick) {
        Motion motion = Motion.of(boss, partialTick);
        boolean dying = boss.getACDeathTime() > 0;
        bones.hide("leftwall", dying);
        bones.hide("rightwall", dying);
        for (int index = 1; index <= 8; index++) {
            String tentacle = "walltentacle" + index;
            bones.hide(tentacle, dying);
            bones.turn(tentacle, motion.wave(0.07F, index) * 0.1F, motion.wave(0.05F, index * 2.0F) * 0.15F, 0.0F);
            bones.turnY(tentacle + "b", motion.wave(0.05F, index * 2.0F - 0.6F) * 0.2F);
            bones.turnY(tentacle + "c", motion.wave(0.05F, index * 2.0F - 1.2F) * 0.25F);
        }

        float bite = Mth.sin(motion.blow() * Mth.PI);
        bones.turnX("middlejaw", (motion.wave(0.1F, 0.0F) + 1.0F) * 0.08F + bite * 0.6F);
        bones.turnX("rightjaw", (motion.wave(0.09F, 2.0F) + 1.0F) * 0.08F + bite * 0.4F);
        bones.turnX("leftjaw", (motion.wave(0.11F, 4.0F) + 1.0F) * 0.08F + bite * 0.4F);
        if (dying) {
            float spin = (boss.getACDeathTime() + partialTick) / Mth.PI;
            bones.turn("lefthead", spin, -spin, spin);
            bones.turn("middlehead", -spin, spin, -spin);
            bones.turn("righthead", spin, spin, spin);
        } else {
            motion.look(bones, "middlehead");
            bones.turn("righthead", motion.wave(0.06F, 1.0F) * 0.08F, motion.wave(0.04F, 0.0F) * 0.15F, 0.0F);
            bones.turn("lefthead", motion.wave(0.06F, 3.0F) * 0.08F, motion.wave(0.04F, 2.0F) * 0.15F, 0.0F);
        }
    }

    private static void jzahar(Bones bones, BossMob boss, float partialTick) {
        Motion motion = Motion.of(boss, partialTick);
        boolean dying = boss.getACDeathTime() > 0;
        bones.hide("eye1", dying);
        bones.hide("abyssalnomicon", dying);
        bones.hide("staff1", dying);
        for (int index = 1; index <= 3; index++) {
            String strand = "fT" + index;
            float angle = motion.wave(0.06F, index * 0.5F) * 4.5F * Motion.DEGREE;
            bones.hide(strand, dying);
            bones.turnX(strand, angle);
            bones.turnX(strand + "2", angle);
            bones.turnX(strand + "3", angle);
        }
        for (int index = 1; index <= 8; index++) {
            String tentacle = "tentacle" + index;
            float angle = motion.wave(0.12F, index * 1.9F) * 0.2F;
            bones.hide(tentacle, dying);
            bones.turnX(tentacle, -angle);
            bones.turnX(tentacle + "2", angle);
            bones.turnX(tentacle + "3", angle);
            bones.turnX("foot" + index, angle);
        }

        float hover = Mth.cos((motion.age() + 12.0F) * 0.25F);
        if (dying) {
            bones.turnX("head", 1.15F);
            bones.raise("body", hover - 28.0F);
            return;
        }
        motion.look(bones, "head");
        bones.raise("body", hover);
        float drift = Mth.cos((motion.age() + 6.0F) * 0.25F) - hover;
        bones.raise("abyssalnomicon", drift);
        bones.raise("staff1", drift);
        float swing = Mth.sin(motion.blow() * Mth.PI);
        bones.turn("staff1", motion.hit() * 1.2F + swing * 0.75F, Mth.sin(Mth.sqrt(motion.blow()) * Mth.TWO_PI) * 0.4F,
            0.0F);
    }

    private static void sacthoth(Bones bones, BossMob boss, float partialTick) {
        Motion motion = Motion.of(boss, partialTick);
        motion.look(bones, "head");
        motion.swingArms(bones, "rightarm1", "leftarm1");
        motion.swingLegs(bones, "rightleg", "leftleg", 1.4F);
        motion.strikeLeft(bones, "leftarm1");
        for (int index = 1; index <= 5; index++) {
            String tentacle = "tentacle" + index;
            motion.sway(bones, tentacle, 0.06F + index * 0.01F, index, 4.5F, 2.5F);
            motion.sway(bones, tentacle + "b", 0.06F + index * 0.01F, index - 0.6F, 6.0F, 3.0F);
            motion.sway(bones, tentacle + "c", 0.06F + index * 0.01F, index - 1.2F, 7.5F, 3.5F);
        }
    }
}
