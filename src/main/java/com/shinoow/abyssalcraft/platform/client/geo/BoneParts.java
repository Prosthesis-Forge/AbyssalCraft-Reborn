package com.shinoow.abyssalcraft.platform.client.geo;

import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.platform.client.ArmorRenderCompat;
import com.shinoow.abyssalcraft.platform.client.DeathRays;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.GeoBone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Everything that hangs on single bones of a creature and moves with them. */
final class BoneParts<T extends LivingEntity & GeoEntity> {

    /** From the middle of the palm to the point where vanilla hangs an item. */
    private static final float GRIP = 2.0F;
    private static final float ITEM_ON_HEAD = 0.625F;
    private static final float SKULL_ON_HEAD = 1.1875F;

    /** Something at a bone. The canvas starts at the origin of the model, turned with the bone. */
    @FunctionalInterface
    private interface Part<T> {
        void draw(T creature, GeoBone bone, WorldCanvas canvas, float partialTick);
    }

    private final Map<String, List<Part<T>>> parts = new HashMap<>();

    BoneParts(CreatureLook<T> look) {
        if (look.armor != null) {
            look.armor.bones().forEach((slot, bones) -> {
                for (String name : bones) {
                    add(name, (creature, bone, canvas, partialTick) -> armor(look.armor, slot, name, creature, canvas));
                }
            });
        }
        if (look.headItem != null) {
            add(look.headItem.bone(), (creature, bone, canvas, partialTick) -> onHead(look.headItem, creature, canvas));
        }
        for (CreatureLook.Held<T> held : look.held) {
            add(held.bone(), (creature, bone, canvas, partialTick) -> inHand(held, creature, canvas));
        }
        for (CreatureLook.Growth<T> growth : look.growths) {
            add(growth.bone(), (creature, bone, canvas, partialTick) -> {
                if (!growth.shown().test(creature)) return;
                move(canvas, growth.x(), growth.y(), growth.z());
                growth.model().draw(canvas, creature, partialTick);
            });
        }
        for (CreatureLook.Rays<T> rays : look.rays) {
            add(rays.bone(), (creature, bone, canvas, partialTick) -> {
                float progress = rays.progress().of(creature, partialTick);
                if (progress <= 0.0F) return;
                GeoBones.toPivot(canvas.pose(), bone);
                canvas.pose().scale(rays.scale(), rays.scale(), rays.scale());
                DeathRays.draw(canvas, progress, rays.count(), rays.color().getAsInt(), rays.lengthFade(),
                    rays.radiusFade(), rays.clampFade());
            });
        }
    }

    private void add(String bone, Part<T> part) {
        parts.computeIfAbsent(bone, name -> new ArrayList<>()).add(part);
    }

    /** The names of the bones that carry something. */
    Set<String> bones() {
        return parts.keySet();
    }

    void draw(T creature, GeoBone bone, WorldCanvas canvas, float partialTick) {
        for (Part<T> part : parts.get(GeoBones.name(bone))) {
            canvas.pose().pushPose();
            part.draw(creature, bone, canvas, partialTick);
            canvas.pose().popPose();
        }
    }

    private static void armor(CreatureLook.Armor armor, EquipmentSlot slot, String bone, LivingEntity creature,
                              WorldCanvas canvas) {
        ItemStack stack = creature.getItemBySlot(slot);
        if (stack.isEmpty()) return;
        CreatureLook.ArmorSkin skin = armor.skins().apply(stack, slot);
        if (skin == null) return;
        GeoBone shell = PosedGeoModel.bone(slot == EquipmentSlot.LEGS ? armor.inner() : armor.outer(), bone);
        if (shell == null) return;
        canvas.armor(skin.texture(), stack.hasFoil(), GeoBones.cubes(shell, canvas.light(), 0xFF000000 | skin.color()));
        if (skin.overlay() != null) {
            canvas.armor(skin.overlay(), false, GeoBones.cubes(shell, canvas.light(), WorldCanvas.WHITE));
        }
    }

    private static void onHead(CreatureLook.HeadItem head, LivingEntity creature, WorldCanvas canvas) {
        ItemStack stack = creature.getItemBySlot(EquipmentSlot.HEAD);
        if (stack.isEmpty() || ArmorRenderCompat.isArmor(stack, EquipmentSlot.HEAD)) return;
        boolean skull = stack.getItem() instanceof BlockItem item && item.getBlock() instanceof AbstractSkullBlock;
        float scale = head.size() * (skull ? SKULL_ON_HEAD : ITEM_ON_HEAD);
        move(canvas, head.x(), head.y(), head.z());
        canvas.pose().scale(scale, scale, scale);
        if (skull) canvas.pose().translate(0.0F, 0.25F, 0.0F);
        item(canvas, creature, stack, ItemDisplayContext.HEAD);
    }

    private static <T extends LivingEntity> void inHand(CreatureLook.Held<T> held, T creature, WorldCanvas canvas) {
        ItemStack stack = held.item().apply(creature);
        if (stack.isEmpty()) return;
        move(canvas, held.x(), held.y(), held.z() - GRIP);
        canvas.pose().scale(held.scale(), held.scale(), held.scale());
        canvas.pose().mulPose(Axis.XP.rotationDegrees(-90.0F));
        item(canvas, creature, stack, held.leftHand() ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND
            : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
    }

    private static void item(WorldCanvas canvas, LivingEntity creature, ItemStack stack, ItemDisplayContext context) {
        canvas.item(stack, context, canvas.light(), creature, creature.level(), creature.getId());
    }

    /** Moves to a point of the model file, whose x axis runs the other way than that of the drawn model. */
    private static void move(WorldCanvas canvas, float x, float y, float z) {
        canvas.pose().translate(-x / 16.0F, y / 16.0F, z / 16.0F);
    }
}
