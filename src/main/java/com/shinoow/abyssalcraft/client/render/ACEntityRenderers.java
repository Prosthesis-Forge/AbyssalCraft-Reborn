package com.shinoow.abyssalcraft.client.render;

import com.shinoow.abyssalcraft.content.creature.client.EffectPictures;
import com.shinoow.abyssalcraft.content.creature.client.VanillaLooks;
import com.shinoow.abyssalcraft.content.creature.client.look.CreatureLooks;
import com.shinoow.abyssalcraft.content.ritual.client.RitualRenderers;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.Picture;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Registers the renderer of every entity. The client refuses to start when one is missing. */
public final class ACEntityRenderers {

    private ACEntityRenderers() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        Set<EntityType<?>> registered = new HashSet<>();
        EntityRendererCompat.Renderers checked = new EntityRendererCompat.Renderers() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                if (!registered.add(type)) {
                    throw new IllegalStateException("Two renderers for the entity " + EntityType.getKey(type));
                }
                renderers.register(type, provider);
            }

            @Override
            public <T extends BlockEntity> void blockPicture(BlockEntityType<T> type, Picture<? super T> picture) {
                renderers.blockPicture(type, picture);
            }
        };
        CreatureLooks.register(checked);
        VanillaLooks.register(checked);
        EffectPictures.register(checked);
        RitualRenderers.register(checked);
        ACBlockEntityRenderers.register(checked);

        List<ResourceLocation> missing = BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> !registered.contains(type)).map(EntityType::getKey)
            .filter(id -> id.getNamespace().equals(ModInfo.MOD_ID)).toList();
        if (!missing.isEmpty()) throw new IllegalStateException("Entities without a renderer: " + missing);
    }
}
