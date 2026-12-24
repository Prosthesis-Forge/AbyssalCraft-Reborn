package com.shinoow.abyssalcraft.content.creature.client;

import java.util.Set;

import com.shinoow.abyssalcraft.content.creature.client.effect.BillboardRenderer;
import com.shinoow.abyssalcraft.content.creature.client.effect.FixedItemRenderer;
import com.shinoow.abyssalcraft.content.creature.projectile.CoraliumArrow;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

/** Renderers of the projectiles. */
public final class ProjectileRenderers {

    private ProjectileRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled) {
        EntityType<?> arrow = ProjectileEntities.CORALIUM_ARROW.get();
        EntityRendererProvider<CoraliumArrow> arrowProvider = CoraliumArrowRenderer::new;
        renderers.register(arrow, arrowProvider);
        handled.add(arrow);

        // Sprite/item equivalents of projectile renderers.
        billboard(renderers, handled, ProjectileEntities.ACID_PROJECTILE.get(),
            ACRef.id("textures/model/coralium_fireball.png"), 0.75F);
        fixedItem(renderers, handled, ProjectileEntities.DREAD_SLUG.get(),
            new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id("dread_fragment"))), 0.5F);
        fixedItem(renderers, handled, ProjectileEntities.INK_PROJECTILE.get(), new ItemStack(Items.INK_SAC), 0.5F);
        billboard(renderers, handled, ProjectileEntities.DREADED_CHARGE.get(),
            ACRef.id("textures/model/dreaded_fireball.png"), 2.0F);
    }

    private static void billboard(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                                  EntityType<?> type, ResourceLocation texture, float scale) {
        EntityRendererProvider<Entity> provider = ctx -> new BillboardRenderer<>(ctx, texture, scale,
            1.0F, 0.0F, false);
        renderers.register(type, provider);
        handled.add(type);
    }

    private static void fixedItem(EntityRendererCompat.Renderers renderers, Set<EntityType<?>> handled,
                                  EntityType<?> type, ItemStack item, float scale) {
        EntityRendererProvider<Entity> provider = ctx -> new FixedItemRenderer<>(ctx, item, scale, true);
        renderers.register(type, provider);
        handled.add(type);
    }
}
