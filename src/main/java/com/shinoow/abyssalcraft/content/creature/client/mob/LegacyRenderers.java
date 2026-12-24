package com.shinoow.abyssalcraft.content.creature.client.mob;

import java.util.Set;

import com.shinoow.abyssalcraft.content.creature.mob.CoraliumSquid;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyEntities;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyHostileMob;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;

public final class LegacyRenderers {

    private LegacyRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled) {
        EntityType<?> zombie = LegacyEntities.ABYSSAL_ZOMBIE.get();
        EntityRendererProvider<Zombie> zombieRenderer = AbyssalZombieRenderer::new;
        renderers.register(zombie, zombieRenderer);
        handled.add(zombie);

        EntityType<?> squid = LegacyEntities.CORALIUM_SQUID.get();
        EntityRendererProvider<CoraliumSquid> squidRenderer = CoraliumSquidRenderer::new;
        renderers.register(squid, squidRenderer);
        handled.add(squid);

        dread(renderers, handled, LegacyEntities.DREADLING.get(),
            ctx -> new LegacyDreadGeoRenderer(ctx, 1.0F, 0.0F, 3.0F, 0.0F, true));
        dread(renderers, handled, LegacyEntities.DREAD_SPAWN.get(),
            ctx -> new LegacyDreadGeoRenderer(ctx, 1.0F, 0.0F, 22.0F, 0.0F, false));
        dread(renderers, handled, LegacyEntities.GREATER_DREAD_SPAWN.get(),
            ctx -> new LegacyDreadGeoRenderer(ctx, 2.0F, 0.0F, 22.0F, 0.0F, false));
        dread(renderers, handled, LegacyEntities.LESSER_DREADBEAST.get(),
            ctx -> new LegacyDreadGeoRenderer(ctx, 3.0F, 0.0F, 22.0F, 0.0F, false));

        shadow(renderers, handled, LegacyEntities.SHADOW_CREATURE.get(), ctx -> new LegacyShadowGeoRenderer(ctx,
            ACRef.id("textures/model/shadowcreature_eyes.png"), "Head1"));
        shadow(renderers, handled, LegacyEntities.SHADOW_MONSTER.get(), ctx -> new LegacyShadowGeoRenderer(ctx,
            ACRef.id("textures/model/shadowmonster_eyes.png"), "Head"));
        shadow(renderers, handled, LegacyEntities.SHADOW_BEAST.get(), ctx -> new LegacyShadowGeoRenderer(ctx,
            ACRef.id("textures/model/elite/shadowbeast_eyes.png"), "head"));
    }

    private static void dread(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                              EntityType<?> type, EntityRendererProvider<LegacyHostileMob> provider) {
        renderers.register(type, provider);
        handled.add(type);
    }

    private static void shadow(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                               EntityType<?> type, EntityRendererProvider<LegacyHostileMob> provider) {
        renderers.register(type, provider);
        handled.add(type);
    }
}