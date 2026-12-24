package com.shinoow.abyssalcraft.content.creature.client;

import java.util.Set;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import com.shinoow.abyssalcraft.content.creature.client.boss.BossGeoRenderer;
import com.shinoow.abyssalcraft.content.creature.client.boss.ChagarothGeoRenderer;
import com.shinoow.abyssalcraft.content.creature.client.boss.DragonRenderer;
import com.shinoow.abyssalcraft.content.creature.client.boss.EliteGeoRenderer;
import com.shinoow.abyssalcraft.content.creature.client.boss.EliteArmorGeoLayer;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

/** Renderers of the bosses and elites. */
public final class BossRenderers {

    private BossRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled) {
        // Three bar-bosses (BossMob) -> GeckoLib meshes.
        boss(renderers, handled, BossEntities.CHAGAROTH.get(), ChagarothGeoRenderer::new);
        boss(renderers, handled, BossEntities.JZAHAR.get(), BossGeoRenderer::new);
        boss(renderers, handled, BossEntities.SACTHOTH.get(), BossGeoRenderer::new);

        // Seven elites (EliteMob) -> GeckoLib meshes (resolved per id by EliteGeoModel). Six converter- generated;
        // the Dreadguard via a hand-written standard-biped geo.
        elite(renderers, handled, BossEntities.SKELETON_GOLIATH.get(), false,
            EliteArmorGeoLayer.Mode.NONE, false, 0.0F);
        elite(renderers, handled, BossEntities.REMNANT.get(), false, EliteArmorGeoLayer.Mode.NONE, false, 0.0F);
        elite(renderers, handled, BossEntities.SHUB_OFFSPRING.get(), true, EliteArmorGeoLayer.Mode.NONE, false, 0.0F);
        elite(renderers, handled, BossEntities.GATEKEEPER_MINION.get(), true, EliteArmorGeoLayer.Mode.NONE, false, 0.0F);
        elite(renderers, handled, BossEntities.CHAGAROTH_FIST.get(), false, EliteArmorGeoLayer.Mode.NONE, false, 0.0F);
        elite(renderers, handled, BossEntities.CHAGAROTH_SPAWN.get(), false, EliteArmorGeoLayer.Mode.NONE, false, 0.0F);
        elite(renderers, handled, BossEntities.DREADGUARD.get(), false, EliteArmorGeoLayer.Mode.DREADGUARD, true, 32.0F);

        // The two ender-dragon-derived bosses use a Java HierarchicalModel (DragonModel), NOT GeckoLib: their model
        // is procedural (neck/tail rendered as multi-segment splines) and does not export as a coherent static mesh.
        dragon(renderers, handled, BossEntities.DRAGON_BOSS.get(), "textures/model/boss/dragonboss.png",
            "textures/model/boss/dragonboss_eyes.png");
        dragon(renderers, handled, BossEntities.DRAGON_MINION.get(), "textures/model/elite/dragonminion.png",
            "textures/model/elite/dragonminion_eyes.png");
    }

    private static void boss(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                             EntityType<?> type, EntityRendererProvider<BossMob> provider) {
        renderers.register(type, provider);
        handled.add(type);
    }

    private static void elite(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                              EntityType<?> type, boolean glowingEyes, EliteArmorGeoLayer.Mode armorMode,
                              boolean dreadCarrier, float carrierY) {
        boolean skeletonGoliath = type == BossEntities.SKELETON_GOLIATH.get();
        EntityRendererProvider<EliteMob> provider =
            context -> new EliteGeoRenderer(context, glowingEyes, armorMode, skeletonGoliath,
                dreadCarrier, carrierY);
        renderers.register(type, provider);
        handled.add(type);
    }

    private static void dragon(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                               EntityType<?> type, String texturePath, String eyesPath) {
        ResourceLocation texture = ACRef.id(texturePath);
        ResourceLocation eyes = ACRef.id(eyesPath);
        EntityRendererProvider<Mob> provider = ctx -> new DragonRenderer<>(ctx, texture, eyes);
        renderers.register(type, provider);
        handled.add(type);
    }
}
