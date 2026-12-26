package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;

import java.util.function.Supplier;

/** The creatures by their families, each of which has a class for its looks. The animals are in {@code VanillaLooks}. */
public final class CreatureLooks {

    private final EntityRendererCompat.Renderers renderers;

    private CreatureLooks(EntityRendererCompat.Renderers renderers) {
        this.renderers = renderers;
    }

    public static void register(EntityRendererCompat.Renderers renderers) {
        CreatureLooks looks = new CreatureLooks(renderers);
        GhoulLooks.register(looks);
        CoralLooks.register(looks);
        DreadLooks.register(looks);
        DemonLooks.register(looks);
        ShadowLooks.register(looks);
        GolemLooks.register(looks);
        OmotholLooks.register(looks);
        ShoggothLooks.register(looks);
        OffspringLooks.register(looks);
        DragonLooks.register(looks);
        ChagarothLook.register(looks);
        JzaharLook.register(looks);
        SacthothLook.register(looks);
    }

    <T extends LivingEntity & GeoEntity> void add(Supplier<? extends EntityType<? extends T>> type, CreatureLook<T> look) {
        renderers.register(type.get(), CreatureRenderer.of(look));
    }

    /** Adds a creature that is drawn in another way. */
    <T extends Entity> void add(Supplier<? extends EntityType<? extends T>> type, EntityRendererProvider<T> renderer) {
        renderers.register(type.get(), renderer);
    }
}
