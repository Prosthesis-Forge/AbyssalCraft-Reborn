package com.shinoow.abyssalcraft.platform.client;

import com.shinoow.abyssalcraft.platform.client.geo.Measure;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?}

//? if >=26.4 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

//? if >=26.1 {
/*import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
*///?} else {
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
//?}

/** Registers the renderers of entities and block entities, and what is drawn on players and other wearers of armor. */
public final class EntityRendererCompat {

    /** Takes the renderers. */
    public interface Renderers {

        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);

        <T extends BlockEntity> void blockPicture(BlockEntityType<T> type, Picture<? super T> picture);

        default <T extends Entity> void picture(EntityType<T> type, float shadow, Picture<? super T> picture) {
            register(type, Picture.<T>ofEntity(shadow, picture));
        }
    }

    private static final List<Picture<AbstractClientPlayer>> ON_PLAYER_HEADS = new ArrayList<>();
    private static final List<HumanoidLayers.ArmorShell> ARMOR_SHELLS = new ArrayList<>();
    private static final List<Veil<?>> VEILS = new ArrayList<>();

    private EntityRendererCompat() {}

    /** Queues something that players have on their heads, in the space of the vanilla model. */
    public static void queueOnPlayerHeads(Picture<AbstractClientPlayer> picture) {
        ON_PLAYER_HEADS.add(picture);
    }

    /**
     * Queues a second, thicker layer that some armor has on everyone who can wear it.
     *
     * @param legs the texture of the leggings
     * @param rest the texture of the other pieces
     */
    public static void queueArmorShell(Predicate<ItemStack> worn, ResourceLocation legs, ResourceLocation rest) {
        ARMOR_SHELLS.add(new HumanoidLayers.ArmorShell(worn, legs, rest));
    }

    /**
     * Queues a shader that draws the body of a creature again, over its skin. For creatures with a vanilla body.
     *
     * @param program  one of the programs for skins of {@link ShaderCompat}
     * @param strength handed to the program, from 0 to 1
     */
    public static <T extends LivingEntity> void queueVeil(Supplier<? extends EntityType<? extends T>> type, String program,
                                                          Measure<? super T> strength) {
        VEILS.add(new Veil<T>(type, program, strength));
    }

    public static void attach(IEventBus modBus, Consumer<Renderers> renderers) {
        //? if >=26.4 {
        /*modBus.addListener((RegisterEvent event) -> {
            event.register(ClientRegistries.ENTITY_RENDERER, registry -> renderers.accept(new Renderers() {
                @Override
                public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                    // A registry takes no object twice, but several creatures may share a renderer.
                    registry.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), (EntityRendererProvider<T>) provider::create);
                }

                @Override
                public <T extends BlockEntity> void blockPicture(BlockEntityType<T> type, Picture<? super T> picture) {}
            }));
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, registry -> renderers.accept(new Renderers() {
                @Override
                public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {}

                @Override
                public <T extends BlockEntity> void blockPicture(BlockEntityType<T> type, Picture<? super T> picture) {
                    registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), Picture.<T>ofBlock(picture));
                }
            }));
        });
        *///?} else {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> renderers.accept(new Renderers() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }

            @Override
            public <T extends BlockEntity> void blockPicture(BlockEntityType<T> type, Picture<? super T> picture) {
                event.registerBlockEntityRenderer(type, Picture.<T>ofBlock(picture));
            }
        }));
        //?}
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) addArmorShells(renderer(event, type));
            VEILS.forEach(veil -> addVeil(renderer(event, veil.type().get()), veil));
            for (var skin : event.getSkins()) {
                //? if >=26.1 {
                /*var renderer = event.getPlayerRenderer(skin);
                if (renderer == null) continue;
                addArmorShells(renderer);
                renderer.addLayer(new HumanoidLayers.OnHead(renderer));
                *///?} else {
                if (!(event.getSkin(skin) instanceof PlayerRenderer renderer)) continue;
                addArmorShells(renderer);
                ON_PLAYER_HEADS.forEach(picture -> renderer.addLayer(new HumanoidLayers.OnHead(renderer, picture)));
                //?}
            }
        });
        //? if >=26.1 {
        /*modBus.addListener((RegisterRenderStateModifiersEvent event) -> ON_PLAYER_HEADS.forEach(picture ->
            event.registerAvatarEntityModifier(HumanoidLayers.drawOnHead(picture))));
        modBus.addListener((RegisterRenderStateModifiersEvent event) -> noteVeils(event));
        *///?}
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object renderer(EntityRenderersEvent.AddLayers event, EntityType type) {
        return event.getRenderer(type);
    }

    //? if >=26.1 {
    /*@SuppressWarnings({"rawtypes", "unchecked"})
    private static void noteVeils(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) LivingEntityRenderer.class,
            (Entity entity, EntityRenderState state) -> Veil.note(VEILS, entity, state));
    }
    *///?}

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addVeil(Object renderer, Veil veil) {
        if (renderer instanceof LivingEntityRenderer living) living.addLayer(new Veil.Layer(living, veil));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addArmorShells(Object renderer) {
        if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel) {
            ARMOR_SHELLS.forEach(shell -> living.addLayer(new HumanoidLayers.Shell(living, shell)));
        }
    }
}
