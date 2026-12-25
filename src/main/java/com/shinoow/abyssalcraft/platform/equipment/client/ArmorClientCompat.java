package com.shinoow.abyssalcraft.platform.equipment.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

//? if forge {
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
//?} else {
/*import software.bernie.geckolib.animatable.client.GeoRenderProvider;
*///?}

//? if >=26.1 {
/*import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import java.util.List;
*///?} else {
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
//?}

/** Draws the samurai armor, which has a model of its own. */
public final class ArmorClientCompat {

    //? if >=26.1 {
    /*private static final ResourceLocation LEGGINGS_SKIN = ACRef.id("textures/entity/equipment/humanoid_leggings/dreadium_samurai.png");
    private static final ResourceLocation SKIN = ACRef.id("textures/entity/equipment/humanoid/dreadium_samurai.png");
    *///?} else {
    private static final ResourceLocation LEGGINGS_SKIN = ACRef.id("textures/models/armor/dreadium_samurai_layer_2.png");
    private static final ResourceLocation SKIN = ACRef.id("textures/models/armor/dreadium_samurai_layer_1.png");
    //?}

    private static SamuraiRenderer/*? if >=26.1 {*//*<?>*//*?}*/ renderer;

    private ArmorClientCompat() {}

    private static ResourceLocation model(EquipmentSlot slot) {
        String name = slot == EquipmentSlot.HEAD || slot == EquipmentSlot.LEGS ? "inner" : "outer";
        //? if >=26.1 {
        /*return ACRef.id("armor/dreadium_samurai_" + name);
        *///?} else {
        return ACRef.id("geo/armor/dreadium_samurai_" + name + ".geo.json");
        //?}
    }

    private static ResourceLocation skin(EquipmentSlot slot) {
        return slot == EquipmentSlot.LEGS ? LEGGINGS_SKIN : SKIN;
    }

    //? if >=26.1 {
    /*public static GeoRenderProvider samurai() {
        return new GeoRenderProvider() {
            @Override
            public GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack stack, EquipmentSlot slot) {
                if (renderer == null) renderer = new SamuraiRenderer<>();
                return renderer;
            }
        };
    }

    private static final class SamuraiModel extends GeoModel<ArmorCompat.SamuraiPiece> {

        @Override
        public ResourceLocation getModelResource(GeoRenderState state) {
            return model(state.getGeckolibData(GeoArmorRenderer.CURRENT_SLOT));
        }

        @Override
        public ResourceLocation getTextureResource(GeoRenderState state) {
            return skin(state.getGeckolibData(GeoArmorRenderer.CURRENT_SLOT));
        }

        @Override
        public ResourceLocation getAnimationResource(ArmorCompat.SamuraiPiece piece) {
            return ACRef.id("entity/empty");
        }
    }

    private static final class SamuraiRenderer<S extends HumanoidRenderState & GeoRenderState>
        extends GeoArmorRenderer<ArmorCompat.SamuraiPiece, S> {

        private SamuraiRenderer() {
            super(new SamuraiModel());
        }

        /^* The leggings have a belt, and the model of the boots hangs on the bones of the legs. ^/
        @Override
        public List<ArmorSegment> getSegmentsForSlot(S wearer, EquipmentSlot slot) {
            return switch (slot) {
                case LEGS -> List.of(ArmorSegment.CHEST, ArmorSegment.LEFT_LEG, ArmorSegment.RIGHT_LEG);
                case FEET -> List.of(ArmorSegment.LEFT_LEG, ArmorSegment.RIGHT_LEG);
                default -> super.getSegmentsForSlot(wearer, slot);
            };
        }
    }
    *///?} else {
    //? if forge {
    public static IClientItemExtensions samurai() {
        return new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot,
                                                          HumanoidModel<?> usual) {
                renderer().prepForRender(wearer, stack, slot, usual);
                return renderer();
            }
        };
    }
    //?} else {
    /*public static GeoRenderProvider samurai() {
        return new GeoRenderProvider() {
            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(T wearer, ItemStack stack,
                                                                                 EquipmentSlot slot,
                                                                                 HumanoidModel<T> usual) {
                return renderer();
            }
        };
    }
    *///?}

    private static SamuraiRenderer renderer() {
        if (renderer == null) renderer = new SamuraiRenderer();
        return renderer;
    }

    private static final class SamuraiModel extends GeoModel<ArmorCompat.SamuraiPiece> {

        @Override
        public ResourceLocation getModelResource(ArmorCompat.SamuraiPiece piece) {
            return model(piece.getEquipmentSlot());
        }

        @Override
        public ResourceLocation getTextureResource(ArmorCompat.SamuraiPiece piece) {
            return skin(piece.getEquipmentSlot());
        }

        @Override
        public ResourceLocation getAnimationResource(ArmorCompat.SamuraiPiece piece) {
            return ACRef.id("animations/entity/empty.animation.json");
        }
    }

    private static final class SamuraiRenderer extends GeoArmorRenderer<ArmorCompat.SamuraiPiece> {

        private SamuraiRenderer() {
            super(new SamuraiModel());
        }

        /** The leggings have a belt, and the model of the boots hangs on the bones of the legs. */
        @Override
        protected void applyBoneVisibilityBySlot(EquipmentSlot slot) {
            if (slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET) {
                super.applyBoneVisibilityBySlot(slot);
                return;
            }
            setAllBonesVisible(false);
            setBoneVisible(body, slot == EquipmentSlot.LEGS);
            setBoneVisible(rightLeg, true);
            setBoneVisible(leftLeg, true);
        }
    }
    //?}
}
