package com.shinoow.abyssalcraft.content.creature.client;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Draws a creature that has the body of a vanilla animal but is none. */
final class AnimalRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {

    private final ResourceLocation texture;

    AnimalRenderer(EntityRendererProvider.Context context, EntityModel<T> model, float shadowRadius,
                   ResourceLocation texture) {
        super(context, model, shadowRadius);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T animal) {
        return texture;
    }

    /** The model of a chicken takes this as the angle of its wings, which flap only in the air. */
    @Override
    protected float getBob(T animal, float partialTick) {
        float age = super.getBob(animal, partialTick);
        if (!(model instanceof ChickenModel)) return age;
        return animal.onGround() ? 0.0F : Mth.sin(age) + 1.0F;
    }
}
