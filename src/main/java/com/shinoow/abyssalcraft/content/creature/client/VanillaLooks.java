package com.shinoow.abyssalcraft.content.creature.client;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.client.look.DreadTentacle;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.demon.EvilAnimal;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.AnimalBody;
import com.shinoow.abyssalcraft.platform.client.AnimalRenderer;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.Picture;
import com.shinoow.abyssalcraft.platform.client.PlayerSkinCompat;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.VanillaSkins;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.function.Supplier;

/** What creatures look like that have the bodies of vanilla creatures. */
public final class VanillaLooks {

    private VanillaLooks() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.register(AntiEntities.ANTI_ZOMBIE.get(), VanillaSkins.zombie(skin("anti/zombie")));
        renderers.register(AntiEntities.ANTI_ABYSSAL_ZOMBIE.get(), VanillaSkins.zombie(skin("anti/abyssal_zombie")));
        renderers.register(AntiEntities.ANTI_SKELETON.get(), VanillaSkins.skeleton(skin("anti/skeleton")));
        renderers.register(AntiEntities.ANTI_PLAYER.get(), VanillaSkins.player(skin("anti/steve")));
        renderers.register(AntiEntities.ANTI_CREEPER.get(), VanillaSkins.creeper(skin("anti/creeper")));
        renderers.register(AntiEntities.ANTI_SPIDER.get(),
            VanillaSkins.spider(skin("anti/spider"), skin("anti/spider_eyes")));
        renderers.register(AntiEntities.ANTI_BAT.get(), VanillaSkins.bat(skin("anti/bat"), skin("anti/bat_1_21")));
        renderers.register(AntiEntities.ANTI_COW.get(),
            AnimalRenderer.of(AnimalBody.COW, skin("anti/cow"), null, null));
        renderers.register(AntiEntities.ANTI_PIG.get(),
            AnimalRenderer.of(AnimalBody.PIG, skin("anti/pig"), null, null));
        renderers.register(AntiEntities.ANTI_CHICKEN.get(),
            AnimalRenderer.of(AnimalBody.CHICKEN, skin("anti/chicken"), null, null));

        renderers.register(DemonEntities.DEMON_CHICKEN.get(),
            AnimalRenderer.of(AnimalBody.CHICKEN, skin("demon_chicken"), null, tentacle(13.5F, 2.0F)));
        renderers.register(DemonEntities.DEMON_COW.get(),
            AnimalRenderer.of(AnimalBody.COW, skin("demon_cow"), null, tentacle(2.5F, 5.0F)));
        renderers.register(DemonEntities.DEMON_PIG.get(),
            AnimalRenderer.of(AnimalBody.PIG, skin("demon_pig"), null, tentacle(10.5F, 4.0F)));
        renderers.register(DemonEntities.DEMON_SHEEP.get(),
            AnimalRenderer.of(AnimalBody.SHEEP, skin("demon_sheep"), skin("demon_sheep_fur"), tentacle(4.5F, 3.0F)));

        renderers.register(DemonEntities.EVIL_CHICKEN.get(), AnimalRenderer.disguised(AnimalBody.CHICKEN, animal -> null));
        renderers.register(DemonEntities.EVIL_COW.get(), AnimalRenderer.disguised(AnimalBody.COW, animal -> null));
        renderers.register(DemonEntities.EVIL_PIG.get(), AnimalRenderer.disguised(AnimalBody.PIG, animal -> null));
        renderers.register(DemonEntities.EVIL_SHEEP.get(), AnimalRenderer.disguised(AnimalBody.SHEEP, VanillaLooks::killedPlayer));
    }

    /** Antimatter flickers. */
    public static void queueVeils() {
        for (Supplier<? extends EntityType<? extends LivingEntity>> type : List.of(AntiEntities.ANTI_ZOMBIE,
                AntiEntities.ANTI_ABYSSAL_ZOMBIE, AntiEntities.ANTI_SKELETON, AntiEntities.ANTI_PLAYER, AntiEntities.ANTI_CREEPER,
                AntiEntities.ANTI_SPIDER, AntiEntities.ANTI_BAT, AntiEntities.ANTI_COW, AntiEntities.ANTI_PIG, AntiEntities.ANTI_CHICKEN)) {
            EntityRendererCompat.queueVeil(type, ShaderCompat.ANTIMATTER, (creature, partialTick) -> 0.0F);
        }
    }

    /** The player skin that the sheep wears instead of its wool, or null. */
    private static ResourceLocation killedPlayer(EvilAnimal sheep) {
        return sheep.killedPlayerId() == null ? null
            : PlayerSkinCompat.skin(sheep.killedPlayerId(), sheep.killedPlayerName());
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }

    /** The tentacle on the back of a carrier of the dread plague. The place is in pixels of the vanilla model. */
    private static Picture<LivingEntity> tentacle(float y, float z) {
        return (carrier, partialTick, canvas) -> {
            if (!CreatureKinds.is(carrier, CreatureKinds.DREAD_CARRIERS)) return;
            canvas.pose().translate(0.0F, y / 16.0F, z / 16.0F);
            DreadTentacle.CARRIED.drawOnPart(canvas, carrier, partialTick);
        };
    }
}
