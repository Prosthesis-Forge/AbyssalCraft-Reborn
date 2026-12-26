package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.ShadowBeast;
import com.shinoow.abyssalcraft.content.creature.mob.ShadowMob;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** The creatures of the shadow. */
final class ShadowLooks {

    /** For so many ticks one still sees the eyes on the ground after a shadow has begun to rise. */
    private static final float RISING = 3.0F;
    /** From this tick of its winding up on, a beast has the ball between its jaws. */
    private static final float GATHERED = -14.0F;
    private static final float PIXELS = 16.0F;

    private ShadowLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.SHADOW_CREATURE, shadow("shadow_creature", "shadowcreature")
            .headItem("head", 0.0F, 13.0F, -3.0F, 0.7F));
        looks.add(CommonEntities.SHADOW_MONSTER, shadow("shadow_monster", "shadowmonster")
            .headItem("head", 0.0F, 23.0F, -2.0F, 0.8F));
        looks.add(CommonEntities.SHADOW_BEAST, shadow("shadow_beast", "elite/shadowbeast")
            .headItem("head", 0.0F, 24.0F, -17.0F, 1.4F));
    }

    private static CreatureLook<ShadowMob> shadow(String model, String texture) {
        return CreatureLook.<ShadowMob>of(model, skin(texture))
            .animated(model)
            .pose((bones, shadow, partialTick) -> {
                boolean rises = shadow.moves().is(RestGoal.RISE) && shadow.moves().time(partialTick) < RISING;
                boolean flat = shadow.isGliding() || shadow.moves().is(RestGoal.REST) || rises;
                // A flat shadow has its eyes on the ground.
                bones.hide("gaze", !flat);
                if (!flat && shadow.isAlive()) Motion.of(shadow, partialTick).look(bones, "head");
                if (shadow instanceof ShadowBeast beast) rollBall(bones, beast, partialTick);
            })
            .eyes(skin(texture + "_eyes"))
            .opacity(Shade::opacity)
            .shader(ShaderCompat.SHADOW, Shade::opacity)
            .diesUpright()
            .shadow(0.0F);
    }

    /** The animation rolls the ball over level ground. Where the ground rises or falls, the ball follows it. */
    private static void rollBall(Bones bones, ShadowBeast beast, float partialTick) {
        float time = beast.moves().is(ShadowBeast.BREATH) ? beast.rolling(partialTick) : GATHERED;
        Vec3 place = time <= 0.0F ? null : beast.ball(time);
        bones.hide("orb", time <= GATHERED || time > 0.0F && place == null);
        if (place != null) bones.raise("orb", (float) (place.y - beast.getY()) * PIXELS);
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
