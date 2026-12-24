package com.shinoow.abyssalcraft.client.render;

import com.shinoow.abyssalcraft.content.ritual.client.RitualRenderers;
import com.shinoow.abyssalcraft.core.ModInfo;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.SheepFurModel;
import com.shinoow.abyssalcraft.client.render.block.ACBlockEntityRenderers;
import com.shinoow.abyssalcraft.content.creature.client.AntiDemonRenderers;
import com.shinoow.abyssalcraft.content.creature.client.MiscRenderers;
import com.shinoow.abyssalcraft.content.creature.client.ProjectileRenderers;
import com.shinoow.abyssalcraft.content.creature.client.layers.StarSpawnTentacleLayer;
import com.shinoow.abyssalcraft.content.creature.client.layers.DepthsArmorOuterLayer;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.core.client.ModModelLayers;

import com.shinoow.abyssalcraft.content.creature.client.look.CreatureLooks;
import com.shinoow.abyssalcraft.content.creature.client.mob.AbyssalZombieRenderer;
import com.shinoow.abyssalcraft.content.creature.client.mob.CoraliumSquidRenderer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Registers every entity renderer and model layer. The client refuses to start when an entity has no renderer. */
public final class ACEntityRenderers {

    private ACEntityRenderers() {}

    public static void registerRenderers(EntityRendererCompat.Renderers renderers) {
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
            public <T extends BlockEntity> void registerBlockEntity(BlockEntityType<T> type,
                                                                    BlockEntityRendererProvider<T> provider) {
                renderers.registerBlockEntity(type, provider);
            }
        };
        CreatureLooks.register(checked);
        AntiDemonRenderers.register(checked);
        checked.register(CommonEntities.ABYSSAL_ZOMBIE.get(), AbyssalZombieRenderer::new);
        checked.register(CommonEntities.CORALIUM_SQUID.get(), CoraliumSquidRenderer::new);
        MiscRenderers.register(checked);
        ProjectileRenderers.register(checked);
        RitualRenderers.register(checked);
        ACBlockEntityRenderers.register(checked);

        List<ResourceLocation> missing = BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> !registered.contains(type)).map(EntityType::getKey)
            .filter(id -> id.getNamespace().equals(ModInfo.MOD_ID)).toList();
        if (!missing.isEmpty()) throw new IllegalStateException("Entities without a renderer: " + missing);
    }

    public static void registerLayers(EntityRendererCompat.Layers layers) {
        layers.register(ModModelLayers.BILLBOARD, ModModelLayers::billboard);
        layers.register(ModModelLayers.ODB_CUBE, ModModelLayers::odbCube);
        layers.register(ModModelLayers.DEMON_SHEEP, SheepModel::createBodyLayer);
        layers.register(ModModelLayers.DEMON_SHEEP_FUR, SheepFurModel::createFurLayer);
        layers.register(ModModelLayers.DEPTHS_INNER, () -> ModModelLayers.humanoidArmor(0.75F));
        layers.register(ModModelLayers.DEPTHS_OUTER, () -> ModModelLayers.humanoidArmor(1.25F));
        layers.register(ModModelLayers.DEPTHS_SKELETON_INNER, () -> ModModelLayers.skeletonArmor(0.75F));
        layers.register(ModModelLayers.DEPTHS_SKELETON_OUTER, () -> ModModelLayers.skeletonArmor(1.25F));
        layers.register(ModModelLayers.DEPTHS_ARMOR_STAND_INNER, () -> ModModelLayers.armorStandArmor(0.75F));
        layers.register(ModModelLayers.DEPTHS_ARMOR_STAND_OUTER, () -> ModModelLayers.armorStandArmor(1.25F));
        layers.register(ModModelLayers.ABYSSAL_ZOMBIE, () -> ModModelLayers.classicHumanoid(0.0F));
        layers.register(ModModelLayers.ABYSSAL_ZOMBIE_INNER, () -> ModModelLayers.classicHumanoid(0.5F));
        layers.register(ModModelLayers.ABYSSAL_ZOMBIE_OUTER, () -> ModModelLayers.classicHumanoid(1.0F));
    }

    /** Dynamic layers attached after vanilla player renderers exist. */
    public static void registerPlayerLayers(EntityRendererCompat.LayerTargets targets) {
        targets.forEachPlayer((renderer, models) -> {
            renderer.addLayer(new StarSpawnTentacleLayer(renderer));
            renderer.addLayer(new DepthsArmorOuterLayer(renderer, models));
        });
        targets.forHumanoid(EntityType.ARMOR_STAND, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(EntityType.ZOMBIE, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(EntityType.HUSK, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(EntityType.DROWNED, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(EntityType.SKELETON, DepthsArmorOuterLayer::attachSkeleton);
        targets.forHumanoid(EntityType.STRAY, DepthsArmorOuterLayer::attachSkeleton);
        targets.forHumanoid(EntityType.WITHER_SKELETON, DepthsArmorOuterLayer::attachSkeleton);
        targets.forHumanoid(EntityType.PIGLIN, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(EntityType.PIGLIN_BRUTE, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(EntityType.ZOMBIFIED_PIGLIN, DepthsArmorOuterLayer::attach);
        targets.forHumanoid(CommonEntities.ABYSSAL_ZOMBIE.get(), DepthsArmorOuterLayer::attach);
        targets.forHumanoid(AntiEntities.ANTI_ZOMBIE.get(), DepthsArmorOuterLayer::attach);
        targets.forHumanoid(AntiEntities.ANTI_ABYSSAL_ZOMBIE.get(), DepthsArmorOuterLayer::attach);
        targets.forHumanoid(AntiEntities.ANTI_SKELETON.get(), DepthsArmorOuterLayer::attachSkeleton);
        targets.forHumanoid(AntiEntities.ANTI_PLAYER.get(), DepthsArmorOuterLayer::attach);
    }
}
