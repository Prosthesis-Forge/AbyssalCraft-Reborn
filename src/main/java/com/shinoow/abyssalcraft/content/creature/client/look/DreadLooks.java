package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.ChagarothFistMob;
import com.shinoow.abyssalcraft.content.creature.boss.ChagarothSpawnMob;
import com.shinoow.abyssalcraft.content.creature.boss.DreadguardMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.Dreadling;
import com.shinoow.abyssalcraft.content.creature.mob.DreadSpawn;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The creatures of the dread, up to the guards and the brood of Cha'garoth. */
final class DreadLooks {

    private static final ResourceLocation SPITTER_EYES = skin("greater_dread_spawn_eyes");
    private static final ResourceLocation SPITTER_EYES_AND_SAC = skin("greater_dread_spawn_eyes_full");
    private static final ResourceLocation GUARD_EYES = skin("elite/dreadguard_eyes");
    private static final ResourceLocation GUARD_EYES_AND_CHEST = skin("elite/dreadguard_eyes_full");
    private static final int SACS = 3;

    private DreadLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.DREADLING, dreadling());
        looks.add(CommonEntities.DREAD_SPAWN, dreadSpawn());
        looks.add(CommonEntities.GREATER_DREAD_SPAWN, greaterDreadSpawn());
        looks.add(CommonEntities.LESSER_DREADBEAST, lesserDreadbeast());
        looks.add(BossEntities.DREADGUARD, dreadguard());
        looks.add(BossEntities.CHAGAROTH_FIST, chagarothFist());
        looks.add(BossEntities.CHAGAROTH_SPAWN, chagarothSpawn());
    }

    private static CreatureLook<Dreadling> dreadling() {
        return CreatureLook.<Dreadling>of("dreadling", skin("dreadling"))
            .animated("dreadling")
            .eyes(skin("dreadling_eyes"))
            .pose((bones, dreadling, partialTick) -> {
                // The second head looks after the first one, as far as the shoulder lets it.
                Motion motion = Motion.of(dreadling, partialTick);
                bones.turn("head", motion.headPitch(), motion.headYaw() * 0.7F, 0.0F);
                bones.turn("second_head", motion.headPitch() * 0.3F, motion.headYaw() * 0.35F, 0.0F);
            })
            .headItem("head", -3.0F, 26.0F, -2.5F, 0.95F)
            .diesUpright();
    }

    private static CreatureLook<DreadSpawn> dreadSpawn() {
        return CreatureLook.<DreadSpawn>of("dread_spawn", skin("dread_spawn"))
            .animated("dread_spawn")
            .eyes(skin("dread_spawn_eyes"))
            .pose((bones, spawn, partialTick) -> {
                Motion motion = Motion.of(spawn, partialTick);
                bones.turn("eye", Mth.clamp(motion.headPitch(), -0.3F, 0.3F), Mth.clamp(motion.headYaw(), -0.5F, 0.5F), 0.0F);
                melt(bones, spawn, partialTick);
            })
            .shadow(0.35F)
            .diesUpright();
    }

    private static CreatureLook<DreadSpawn> greaterDreadSpawn() {
        return CreatureLook.<DreadSpawn>of("greater_dread_spawn", skin("greater_dread_spawn"))
            .animated("greater_dread_spawn")
            .eyes(spawn -> isSacGlowing(spawn) ? SPITTER_EYES_AND_SAC : SPITTER_EYES)
            .pose((bones, spawn, partialTick) -> {
                Motion motion = Motion.of(spawn, partialTick);
                bones.turn("eyes", Mth.clamp(motion.headPitch(), -0.2F, 0.2F), Mth.clamp(motion.headYaw(), -0.3F, 0.3F), 0.0F);
                melt(bones, spawn, partialTick);
            })
            .shadow(0.7F)
            .diesUpright();
    }

    /** The sac flickers while it fills, and then glows until it is empty. */
    private static boolean isSacGlowing(DreadSpawn spawn) {
        float time = spawn.moves().time(0.0F);
        return spawn.moves().is("attack.spit") && spawn.moves().phase() == Moves.Phase.WINDING_UP
            && (time > 12.0F || time > 3.0F && (int) time / 2 % 2 == 0);
    }

    /** What melts together with others spreads into the heap. */
    private static void melt(Bones bones, DreadSpawn spawn, float partialTick) {
        bones.swell("root", 1.0F + 0.35F * spawn.moves().progress("misc.merge", partialTick));
    }

    private static CreatureLook<DreadSpawn> lesserDreadbeast() {
        return CreatureLook.<DreadSpawn>of("lesser_dreadbeast", skin("elite/lesser_dreadbeast"))
            .animated("lesser_dreadbeast")
            .eyes(skin("elite/lesser_dreadbeast_eyes"))
            .pose((bones, beast, partialTick) -> {
                Motion motion = Motion.of(beast, partialTick);
                bones.turn("head", Mth.clamp(motion.headPitch(), -0.4F, 0.4F), Mth.clamp(motion.headYaw(), -0.6F, 0.6F), 0.0F);
                // The last sac swells until something tears itself out of it, at three quarters of the move.
                float birth = beast.moves().progress("misc.birth", partialTick);
                float swelling = birth < 0.75F ? birth / 0.75F : (1.0F - birth) * 4.0F;
                for (int sac = 1; sac <= SACS; sac++) {
                    boolean whole = sac <= beast.sacs();
                    bones.hide("sac" + sac, !whole);
                    bones.hide("torn" + sac, whole);
                    if (sac == beast.sacs()) bones.swell("sac" + sac, 1.0F + 0.7F * swelling);
                }
            })
            .shadow(1.1F)
            .diesUpright();
    }

    private static CreatureLook<EliteMob> dreadguard() {
        return CreatureLook.<EliteMob>of("dreadguard", skin("elite/dreadguard"))
            .animated("dreadguard")
            .eyes(guard -> isChestGlowing(guard) ? GUARD_EYES_AND_CHEST : GUARD_EYES)
            .pose((bones, guard, partialTick) -> {
                Motion motion = Motion.of(guard, partialTick);
                float raised = ((DreadguardMob) guard).guarded(partialTick) * Motion.DEGREE;
                bones.turn("head", motion.headPitch(), motion.headYaw() - 16.0F * raised, 0.0F);
                bones.turn("chest", 3.0F * raised, 16.0F * raised, 0.0F);
                bones.turn("left_arm", -30.0F * raised, 0.0F, 20.0F * raised);
                bones.turnX("shield_mount", 34.0F * raised);
                bones.turnZ("shield", -16.0F * raised);
                bones.turn("right_arm", 14.0F * raised, 0.0F, 14.0F * raised);
            })
            .shadow(0.6F)
            .diesUpright();
    }

    /** The mouth in the chest flickers before it opens. */
    private static boolean isChestGlowing(EliteMob guard) {
        float time = guard.moves().time(0.0F);
        return guard.moves().is("attack.breath") && guard.moves().phase() != Moves.Phase.RECOVERING && (time > 8.0F || (int) time / 2 % 2 == 1);
    }

    private static CreatureLook<EliteMob> chagarothFist() {
        return CreatureLook.<EliteMob>of("chagarothfist", skin("chagarothfist"))
            .animated("chagarothfist")
            .eyes(skin("chagarothfist_eyes"))
            .pose((bones, fist, partialTick) -> {
                Motion motion = Motion.of(fist, partialTick);
                bones.turn("eye", Mth.clamp(motion.headPitch(), -0.35F, 0.35F), Mth.clamp(motion.headYaw(), -0.35F, 0.35F), 0.0F);
                bones.hide("root", ((ChagarothFistMob) fist).isBelow());
            })
            .shadow(0.6F)
            .diesUpright();
    }

    private static CreatureLook<EliteMob> chagarothSpawn() {
        return CreatureLook.<EliteMob>of("chagarothspawn", skin("spawn_of_chagaroth"))
            .animated("chagarothspawn")
            .eyes(skin("chagarothspawn_eyes"))
            .pose((bones, spawn, partialTick) -> {
                // It turns its belly to the wall that it climbs.
                bones.turnX("mount", -90.0F * ((ChagarothSpawnMob) spawn).tilted(partialTick) * Motion.DEGREE);
                if (spawn.moves().current() != null && spawn.moves().current().isEndless()) return;
                Motion motion = Motion.of(spawn, partialTick);
                bones.turn("head", Mth.clamp(motion.headPitch(), -0.4F, 0.4F), Mth.clamp(motion.headYaw(), -0.6F, 0.6F), 0.0F);
            })
            .shadow(0.35F)
            .diesUpright();
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
