package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothKind;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The shoggoths, whose skin depends on the dimension they come from. Their animations move the body as a whole. Eyes,
 * mouths, blisters and small feelers come and go by the age and the number of the creature, so that no two look alike.
 */
final class ShoggothLooks {

    private static final List<ResourceLocation> SKINS = skins("");
    private static final List<ResourceLocation> EYES = skins("_eyes");

    private static final float LESSER = 0.75F;
    private static final float GREATER = 1.5F;
    private static final List<String> EYE_BONES = names("eye", 18);
    private static final List<String> MAW_BONES = names("maw", 3);
    private static final List<String> BLISTER_BONES = names("blister", 6);
    private static final List<String> STUB_BONES = names("stub", 4);
    /** The eye on top of the body, which a pool looks up with. */
    private static final int TOP_EYE = 16;
    /** Smaller parts are not drawn. */
    private static final float NOTHING = 0.05F;
    /** The ticks of its acid moves in which all eyes open, stay open and close again. */
    private static final float ALL_OPEN = 8.0F;
    private static final float STILL_OPEN = 26.0F;
    private static final float ALL_CLOSED = 40.0F;

    private ShoggothLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(ShoggothEntities.LESSER_SHOGGOTH, shoggoth(LESSER)
            .scale((shoggoth, partialTick) -> Mth.lerp(shoggoth.growth(partialTick), LESSER, 1.0F)));
        looks.add(ShoggothEntities.SHOGGOTH, shoggoth(1.0F));
        looks.add(ShoggothEntities.GREATER_SHOGGOTH, shoggoth(GREATER)
            .scale((shoggoth, partialTick) -> GREATER * (1.0F - 0.1F * shoggoth.shrinkage(partialTick))));
    }

    private static CreatureLook<Shoggoth> shoggoth(float scale) {
        return CreatureLook.<Shoggoth>of("shoggoth", shoggoth -> SKINS.get(shoggoth.kind().ordinal()))
            .animated("shoggoth")
            .pose(ShoggothLooks::pose)
            .diesUpright()
            .scale(scale)
            .shadow(0.7F * scale)
            .opacity((shoggoth, partialTick) -> shoggoth.kind() == ShoggothKind.SHADOW ? Shade.opacity(shoggoth, partialTick) : 1.0F)
            .eyes(shoggoth -> ACConfig.shoggothGlowingEyes.get() ? EYES.get(shoggoth.kind().ordinal()) : null);
    }

    /** In the order of the kinds. */
    private static List<ResourceLocation> skins(String part) {
        return Stream.of("lesser", "abyssal", "dreaded", "omothol", "shadow")
            .map(kind -> ACRef.id("textures/model/shoggoth/" + kind + "shoggoth" + part + ".png")).toList();
    }

    private static List<String> names(String part, int count) {
        return IntStream.rangeClosed(1, count).mapToObj(number -> part + number).toList();
    }

    private static void pose(Bones bones, Shoggoth shoggoth, float partialTick) {
        Motion motion = Motion.of(shoggoth, partialTick);
        Moves moves = shoggoth.moves();
        showTools(bones, moves, partialTick);

        // A pool lies nearly still, and comes to life while it rises.
        float life = moves.is(RestGoal.REST) ? 0.15F
            : moves.is(RestGoal.RISE) ? Math.max(moves.progress(RestGoal.RISE, partialTick), 0.15F) : 1.0F;
        life *= 1.0F - motion.dying();
        if (!shoggoth.isFlat()) motion.look(bones, "headJoint");
        float voice = shoggoth.voice(partialTick);
        float speech = voice * (0.5F + 0.3F * Mth.sin(motion.age() * 1.3F));
        mouth(bones, "mouth01", motion.age() * 0.25F, speech);
        mouth(bones, "mouth02", motion.age() * 0.23F, speech);
        mouth(bones, "mouth03", motion.age() * 0.27F, speech);
        whips(bones, motion, life);

        float age = motion.age() + shoggoth.getId() * 137.0F;
        float stare = stare(moves, partialTick);
        for (int eye = 0; eye < EYE_BONES.size(); eye++) {
            // Each one opens for a few seconds and stays closed for about as long.
            float share = eye == TOP_EYE ? 1.0F - motion.dying() : life;
            float open = Mth.clamp((wave(age, 0.031F, eye) + 0.3F) * 4.0F - (1.0F - share) * 6.0F, 0.0F, 1.0F);
            open *= 0.75F + 0.25F * wave(age, 0.013F, eye + 5);
            grow(bones, EYE_BONES.get(eye), Mth.lerp(stare, open, 1.25F + 0.06F * Mth.sin(age * 0.9F + eye)));
        }
        boolean busy = isLowestMawBusy(moves);
        for (int maw = 0; maw < MAW_BONES.size(); maw++) {
            boolean waits = maw == 0 && busy;
            float open = Mth.clamp(wave(age, 0.021F, maw * 3) * 3.0F, 0.0F, 1.0F) * life;
            grow(bones, MAW_BONES.get(maw), waits ? 1.0F : Math.max(open, voice));
            if (!waits) mouth(bones, MAW_BONES.get(maw), motion.age() * (0.22F + 0.03F * maw), speech);
        }
        for (int blister = 0; blister < BLISTER_BONES.size(); blister++) {
            // Swells slowly and bursts at once.
            float time = Mth.frac(age * 0.0065F * (1.0F + 0.13F * blister) + blister * 0.37F);
            float size = time < 0.85F ? time * 1.25F : 1.1F * (1.0F - time) / 0.15F;
            grow(bones, BLISTER_BONES.get(blister), size * life);
        }
        for (int stub = 0; stub < STUB_BONES.size(); stub++) {
            String bone = STUB_BONES.get(stub);
            grow(bones, bone + "a", Mth.clamp(wave(age, 0.026F, stub * 5) * 2.0F, 0.0F, 1.0F) * life);
            bones.turn(bone + "a", 0.3F * wave(age, 0.09F, stub), 0.0F, 0.3F * wave(age, 0.11F, stub + 2));
            bones.turn(bone + "b", 0.6F * wave(age, 0.09F, stub - 1), 0.0F, 0.6F * wave(age, 0.11F, stub + 1));
        }
    }

    /** Shows what the body forms only for a move. */
    private static void showTools(Bones bones, Moves moves, float partialTick) {
        boolean low = moves.is("attack.slap_low");
        bones.hide("rPod1", !low && !moves.is("attack.slap_right"));
        bones.hide("lPod1", !moves.is("attack.slap_left"));
        bones.hide("drag1", !moves.is("attack.drag"));
        bones.hide("stone", !moves.is("misc.build") || moves.time(partialTick) < 12.0F || moves.time(partialTick) > 42.0F);
    }

    /** The arm comes out of the lowest mouth, and so do stones and young ones. */
    private static boolean isLowestMawBusy(Moves moves) {
        return moves.is("attack.drag") || moves.is("attack.swallow") || moves.is("attack.disgorge") || moves.is("misc.build")
            || moves.is("misc.birth");
    }

    /** How far all eyes are open because acid follows, from 0 to 1. */
    private static float stare(Moves moves, float partialTick) {
        if (!moves.is("attack.acid_fan") && !moves.is("attack.acid_volley")) return 0.0F;
        float time = moves.time(partialTick);
        return time < STILL_OPEN ? Math.min(time / ALL_OPEN, 1.0F)
            : Mth.clamp((ALL_CLOSED - time) / (ALL_CLOSED - STILL_OPEN), 0.0F, 1.0F);
    }

    /** A slow wave of its own for each part, from -1 to 1. */
    private static float wave(float age, float speed, int part) {
        return Mth.sin(age * speed * (1.0F + (part * 7 % 5) * 0.17F) + part * 2.4F);
    }

    private static void grow(Bones bones, String bone, float size) {
        bones.hide(bone, size < NOTHING);
        bones.swell(bone, Math.max(size, NOTHING));
    }

    private static void whips(Bones bones, Motion motion, float life) {
        float shake = Mth.sin((motion.steps() * 0.4F + 2.0F) * 1.5F) * 0.09F * motion.stride();
        float flap = Mth.sin(motion.age() * 0.2F) * 0.3F * life;
        float bend = Mth.cos(motion.age() * 0.2F) * -0.4F * life;

        float hind = flap * 0.05F + shake * 0.4F;
        whip(bones, "HindTentacle01", "abcde", hind, hind);
        whip(bones, "HindTentacle02", "abc", hind, hind);
        whip(bones, "tail01", "abcd", flap * 0.1F + shake * 0.4F);
        whip(bones, "BackTentacle01", "abc", -flap * 0.2F + shake * 0.5F, flap * 0.2F + shake * 0.5F);
        whip(bones, "BackTentacle02", "ab", -flap * 0.2F + shake * 0.5F, flap * 0.2F + shake * 0.5F);
        for (String side : new String[] {"r", "l"}) {
            bones.turnX(side + "BackTentacle01a", bend * 0.5F);
            bones.turnX(side + "BackTentacle01b", bend * 0.75F);
            bones.turnX(side + "BackTentacle01c", bend);
            bones.turnX(side + "BackTentacle02a", bend * 0.5F);
            bones.turnX(side + "BackTentacle02b", bend * 0.75F);
        }
        whip(bones, "Arm01", "abcd", -flap * 0.1F, flap * 0.1F);
        whip(bones, "BodyTentacle01", "abc", -flap * 0.1F, flap * 0.1F);
        whip(bones, "BodyTentacle02", "abc", -flap * 0.2F + shake, flap * 0.2F + shake);
        whip(bones, "BodyTentacle03", "ab", flap * 0.3F + shake, -flap * 0.3F + shake);
    }

    private static void mouth(Bones bones, String mouth, float time, float speech) {
        bones.turnX(mouth + "Upper", Mth.cos(time) * -0.2F - speech);
        bones.turnX(mouth + "Lower", Mth.cos(time) * 0.4F + speech * 0.7F);
    }

    /** Bends the right and the left tentacle of a pair. */
    private static void whip(Bones bones, String tentacle, String segments, float right, float left) {
        whip(bones, "r" + tentacle, segments, right);
        whip(bones, "l" + tentacle, segments, left);
    }

    /** Turns the segments of a tentacle to the side, each one further than the one it hangs on. */
    private static void whip(Bones bones, String tentacle, String segments, float angle) {
        for (int index = 0; index < segments.length(); index++) {
            bones.turnY(tentacle + segments.charAt(index), angle);
            angle *= 1.5F + index * 0.25F;
        }
    }
}
