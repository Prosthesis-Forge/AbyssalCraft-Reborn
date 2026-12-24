package com.shinoow.abyssalcraft.content.creature.client;


import com.shinoow.abyssalcraft.content.creature.client.effect.BillboardRenderer;
import com.shinoow.abyssalcraft.content.creature.client.effect.FixedItemRenderer;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

/** Renderers of the projectiles. */
public final class ProjectileRenderers {

    private ProjectileRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.register(ProjectileEntities.CORALIUM_ARROW.get(), CoraliumArrowRenderer::new);
        billboard(renderers, ProjectileEntities.ACID_PROJECTILE.get(), "coralium_fireball", 0.75F);
        billboard(renderers, ProjectileEntities.DREADED_CHARGE.get(), "dreaded_fireball", 2.0F);
        item(renderers, ProjectileEntities.DREAD_SLUG.get(), BuiltInRegistries.ITEM.get(ACRef.id("dread_fragment")));
        item(renderers, ProjectileEntities.INK_PROJECTILE.get(), Items.INK_SAC);
    }

    private static void billboard(EntityRendererCompat.Renderers renderers, EntityType<?> type, String texture,
                                  float scale) {
        renderers.register(type, ctx -> new BillboardRenderer<>(ctx, ACRef.id("textures/model/" + texture + ".png"),
            scale, 1.0F, 0.0F, false));
    }

    private static void item(EntityRendererCompat.Renderers renderers, EntityType<?> type, Item item) {
        renderers.register(type, ctx -> new FixedItemRenderer<>(ctx, item.getDefaultInstance(), 0.5F, true));
    }
}
