package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.misc.CompassTentacle;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.PosedModel;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** The tentacle that grows on carriers of the dread plague, and the larger one of the compass spell. */
public final class DreadTentacle {

    /** Leans back and to the side, and flaps while its carrier walks. */
    public static final PosedModel<LivingEntity> CARRIED = new PosedModel<>("effect/dread_tentacle",
        ACRef.id("textures/model/dread_tentacle.png"), (bones, carrier, partialTick) -> {
            Motion motion = Motion.of(carrier, partialTick);
            float shake = Mth.sin((motion.steps() * 0.4F + 2.0F) * 1.5F) * 0.036F * motion.stride();
            wave(bones, motion.age());
            bones.turn("base", -40.0F * Motion.DEGREE, 35.0F * Motion.DEGREE, 0.0F);
            bones.turn("tentacle_1", -shake, shake, 0.0F);
        });

    /** Stands upright and bends its tip to the south of the model. */
    public static final PosedModel<CompassTentacle> COMPASS = new PosedModel<>("effect/dread_tentacle",
        ACRef.id("textures/model/compass_tentacle.png"), (bones, tentacle, partialTick) -> {
            wave(bones, tentacle.tickCount + partialTick);
            bones.turnX("tentacle_1", -0.5F);
        });

    private DreadTentacle() {}

    private static void wave(Bones bones, float age) {
        float aside = Mth.sin(age * 0.2F) * 0.03F;
        float bend = Mth.cos(age * 0.2F) * 0.4F;
        // The base lies ten pixels above the origin of the model.
        bones.raise("base", -10.0F);
        bones.turn("tentacle_1", -bend * 0.1F, aside, 0.0F);
        bones.turnX("tentacle_2", -bend * 0.75F);
        bones.turnX("tentacle_3", -bend);
    }
}
