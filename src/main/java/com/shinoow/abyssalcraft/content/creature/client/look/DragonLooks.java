package com.shinoow.abyssalcraft.content.creature.client.look;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.Dragon;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;

/** Asorah and her minions. Neck and tail follow the way the dragon has flown. */
final class DragonLooks {

    private static final float DEATH_TICKS = 200.0F;
    /** How many ticks ago the body was where it is drawn. The head is ahead of it, the tail behind. */
    private static final int BODY = 7;
    private static final String[] NECK = {"neck", "neck2", "neck3", "head"};
    private static final int[] NECK_TICKS = {5, 3, 1, 0};
    private static final String[] TAIL = {"tail", "tail2", "tail3", "tail4"};
    private static final int[] TAIL_TICKS = {12, 15, 18, 22};

    private DragonLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.DRAGON_BOSS, asorah());
        looks.add(BossEntities.DRAGON_MINION, minion());
    }

    private static CreatureLook<BossMob> asorah() {
        return DragonLooks.<BossMob>look("boss/dragonboss")
            .scale(2.0F)
            .shadow(1.5F)
            .diesUpright()
            .dissolve(ACRef.id("textures/model/boss/dragonboss_exploding.png"), DragonLooks::dying)
            .deathRays("body", 0.75F, 60, () -> ClientColors.current().get("lights/asorah_death"), 10.0F, 2.0F, true,
                DragonLooks::dying);
    }

    private static CreatureLook<EliteMob> minion() {
        return DragonLooks.<EliteMob>look("elite/dragonminion").scale(0.65F).shadow(0.75F)
            .opacity((dragon, partialTick) -> 0.6F).shader(ShaderCompat.GHOST, (dragon, partialTick) -> 1.0F);
    }

    private static <T extends LivingEntity & GeoEntity> CreatureLook<T> look(String texture) {
        ResourceLocation skin = ACRef.id("textures/model/" + texture + ".png");
        return CreatureLook.<T>of("dragon", skin)
            .animated("dragon")
            .eyes(ACRef.id("textures/model/" + texture + "_eyes.png"))
            .place(DragonLooks::place)
            .pose(DragonLooks::pose);
    }

    private static float dying(BossMob boss, float partialTick) {
        return boss.getACDeathTime() > 0 ? (boss.getACDeathTime() + partialTick) / DEATH_TICKS : 0.0F;
    }

    private static void place(LivingEntity creature, PoseStack poseStack, float partialTick) {
        Dragon dragon = (Dragon) creature;
        double climb = dragon.pastY(5, partialTick) - dragon.pastY(10, partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(-dragon.pastYaw(BODY, partialTick)));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) Mth.clamp(climb * 10.0D, -45.0D, 45.0D)));
    }

    private static void pose(Bones bones, LivingEntity creature, float partialTick) {
        Dragon dragon = (Dragon) creature;
        follow(bones, dragon, NECK, NECK_TICKS, partialTick, -1.0F);
        follow(bones, dragon, TAIL, TAIL_TICKS, partialTick, 1.0F);
    }

    /** Turns each bone by what the course has changed between its own moment and that of the bone it hangs on. */
    private static void follow(Bones bones, Dragon dragon, String[] chain, int[] ticks, float partialTick, float lift) {
        float yaw = dragon.pastYaw(BODY, partialTick);
        double height = dragon.pastY(BODY, partialTick);
        for (int index = 0; index < chain.length; index++) {
            float ownYaw = dragon.pastYaw(ticks[index], partialTick);
            double ownHeight = dragon.pastY(ticks[index], partialTick);
            float turn = Mth.clamp(Mth.wrapDegrees(ownYaw - yaw) * 1.5F, -30.0F, 30.0F) * Motion.DEGREE;
            float rise = (float) Mth.clamp((ownHeight - height) * 0.15D, -0.25D, 0.25D) * lift;
            bones.turn(chain[index], rise, turn, 0.0F);
            yaw = ownYaw;
            height = ownHeight;
        }
    }
}
