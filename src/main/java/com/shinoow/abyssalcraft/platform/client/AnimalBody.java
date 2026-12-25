package com.shinoow.abyssalcraft.platform.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

//? if >=26.1 {
/*import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
*///?} else {
import net.minecraft.client.model.ChickenModel;
//?}

/** The bodies of vanilla animals that creatures of this mod have. */
public enum AnimalBody {

    CHICKEN(0.3F, 5.0F, 2.0F, "chicken/chicken_temperate", "chicken"),
    COW(0.7F, 8.0F, 6.0F, "cow/cow_temperate", "cow/cow"),
    PIG(0.7F, 4.0F, 4.0F, "pig/pig_temperate", "pig/pig"),
    SHEEP(0.7F, 8.0F, 4.0F, "sheep/sheep", "sheep/sheep");

    final float shadow;
    /** How far the head of a young animal moves down and back, in pixels. */
    final float youngHeadY;
    final float youngHeadZ;
    private final ResourceLocation vanillaSkin;

    /** @param oldSkin the name of the vanilla skin before 26.1 */
    AnimalBody(float shadow, float youngHeadY, float youngHeadZ, String newSkin, String oldSkin) {
        this.shadow = shadow;
        this.youngHeadY = youngHeadY;
        this.youngHeadZ = youngHeadZ;
        this.vanillaSkin = vanilla(/*? if >=26.1 {*//*newSkin*//*?} else {*/oldSkin/*?}*/);
    }

    private static ResourceLocation vanilla(String skin) {
        return ACRef.vanilla("textures/entity/" + skin + ".png");
    }

    ResourceLocation vanillaSkin() {
        return vanillaSkin;
    }

    static ResourceLocation vanillaWool() {
        return vanilla(/*? if >=26.1 {*//*"sheep/sheep_wool"*//*?} else {*/"sheep/sheep_fur"/*?}*/);
    }

    /** A sheep's wool, laid out for the skin of a player. */
    static LayerDefinition playerSkinShape() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(2, 2)
            .addBox(-3.0F, -4.0F, -4.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.6F)), PartPose.offset(0.0F, 6.0F, -8.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(8, 10)
                .addBox(-4.0F, -10.0F, -7.0F, 8.0F, 16.0F, 6.0F, new CubeDeformation(1.75F)),
            PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, (float) Math.PI / 2.0F, 0.0F, 0.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(40, 16)
            .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.5F));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(3.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.0F, 12.0F, -5.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(3.0F, 12.0F, -5.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** The shape that fits the vanilla skin. */
    LayerDefinition vanillaShape() {
        return switch (this) {
            case CHICKEN -> /*? if >=26.1 {*//*AdultChickenModel*//*?} else {*/ChickenModel/*?}*/.createBodyLayer();
            case COW -> CowModel.createBodyLayer();
            case PIG -> PigModel.createBodyLayer(CubeDeformation.NONE);
            case SHEEP -> SheepModel.createBodyLayer();
        };
    }

    /** The shape that fits the skins of this mod. The skins of vanilla cows and pigs have a new layout on 26.1. */
    LayerDefinition shape() {
        //? if >=26.1 {
        /*return switch (this) {
            case COW -> cow();
            case PIG -> pig();
            default -> vanillaShape();
        };
        *///?} else {
        return vanillaShape();
        //?}
    }

    //? if >=26.1 {
    /*private static LayerDefinition cow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F)
            .texOffs(22, 0).addBox("right_horn", -5.0F, -5.0F, -4.0F, 1.0F, 3.0F, 1.0F)
            .texOffs(22, 0).addBox("left_horn", 4.0F, -5.0F, -4.0F, 1.0F, 3.0F, 1.0F),
            PartPose.offset(0.0F, 4.0F, -8.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(18, 4).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F)
            .texOffs(52, 0).addBox(-2.0F, 2.0F, -8.0F, 4.0F, 6.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, (float) Math.PI / 2.0F, 0.0F, 0.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-4.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(4.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-4.0F, 12.0F, -6.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(4.0F, 12.0F, -6.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static LayerDefinition pig() {
        MeshDefinition mesh = QuadrupedModel.createBodyMesh(6, false, false, CubeDeformation.NONE);
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F)
            .texOffs(16, 16).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 1.0F),
            PartPose.offset(0.0F, 12.0F, -6.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
    *///?}
}
