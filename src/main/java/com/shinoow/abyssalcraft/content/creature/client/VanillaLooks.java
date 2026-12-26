package com.shinoow.abyssalcraft.content.creature.client;

import com.shinoow.abyssalcraft.content.creature.anti.AntiCreeper;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.anti.AntiPlayer;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.demon.EvilAnimal;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.AnimalBody;
import com.shinoow.abyssalcraft.platform.client.AnimalRenderer;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.PlayerSkinCompat;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.VanillaSkins;
import net.minecraft.client.player.AbstractClientPlayer;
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
        renderers.register(AntiEntities.ANTI_PLAYER.get(), VanillaSkins.player(VanillaLooks::copied));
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

        renderers.register(DemonEntities.EVIL_CHICKEN.get(), AnimalRenderer.disguised(AnimalBody.CHICKEN, animal -> null));
        renderers.register(DemonEntities.EVIL_COW.get(), AnimalRenderer.disguised(AnimalBody.COW, animal -> null));
        renderers.register(DemonEntities.EVIL_PIG.get(), AnimalRenderer.disguised(AnimalBody.PIG, animal -> null));
        renderers.register(DemonEntities.EVIL_SHEEP.get(), AnimalRenderer.disguised(AnimalBody.SHEEP, VanillaLooks::killedPlayer));
    }

    /** Antimatter flickers, and glows when it is about to do something. */
    public static void queueVeils() {
        for (Supplier<? extends EntityType<? extends LivingEntity>> type : List.of(AntiEntities.ANTI_ZOMBIE,
                AntiEntities.ANTI_ABYSSAL_ZOMBIE, AntiEntities.ANTI_SKELETON, AntiEntities.ANTI_PLAYER, AntiEntities.ANTI_CREEPER,
                AntiEntities.ANTI_SPIDER, AntiEntities.ANTI_BAT, AntiEntities.ANTI_COW, AntiEntities.ANTI_PIG, AntiEntities.ANTI_CHICKEN)) {
            EntityRendererCompat.queueVeil(type, ShaderCompat.ANTIMATTER, VanillaLooks::glow);
        }
    }

    private static float glow(LivingEntity creature, float partialTick) {
        float glow = ((AntiEntity) creature).annihilation().glow(partialTick);
        if (creature instanceof AntiCreeper creeper) return Math.max(glow, creeper.getSwelling(partialTick));
        // The skin of a player has the colours of matter. From the half on all of them are turned around.
        return creature instanceof AntiPlayer copy && copy.twin() != null ? 0.5F + 0.5F * glow : glow;
    }

    /** The skin of the player whom it copies. Without the shader that would turn it around it wears one of its own. */
    private static VanillaSkins.PlayerSkin copied(AntiPlayer creature) {
        ResourceLocation own = skin("anti/steve");
        return creature.twin() instanceof AbstractClientPlayer player && ShaderCompat.skin(ShaderCompat.ANTIMATTER, own) != null
            ? VanillaSkins.PlayerSkin.of(player) : new VanillaSkins.PlayerSkin(own, false);
    }

    /** The player skin that the sheep wears instead of its wool, or null. */
    private static ResourceLocation killedPlayer(EvilAnimal sheep) {
        return sheep.killedPlayerId() == null ? null
            : PlayerSkinCompat.skin(sheep.killedPlayerId(), sheep.killedPlayerName());
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
