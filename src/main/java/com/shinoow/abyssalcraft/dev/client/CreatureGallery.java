package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.dev.EntityDevCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Every entity of the mod from several sides and in several moods. */
final class CreatureGallery {

    /** In the ground of a flat world, where creatures of the shadow are solid. */
    private static final double DARK = -63.0D;
    private static final double BRIGHT = 100.0D;

    private CreatureGallery() {}

    static List<Gallery.Picture> pictures() {
        return CreatureSheet.pictures(exhibits(), 25);
    }

    private static List<Exhibit> exhibits() {
        List<Exhibit> exhibits = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID))
            .forEach(type -> exhibits.add(new Exhibit(type, "", "", creature -> {})));
        for (int type = 1; type <= 3; type++) add(exhibits, "depths_ghoul", "{GhoulType:" + type + "}", "");
        add(exhibits, "depths_ghoul", "{IsBaby:1b}", "iron");
        for (int type = 1; type <= 4; type++) add(exhibits, "shoggoth", "{ShoggothType:" + type + "}", "");
        for (int job = 1; job <= 6; job++) add(exhibits, "remnant", "{Profession:" + job + "}", "");
        add(exhibits, "evil_sheep", "{PlayerUUID:[I;1,2,3,4],PlayerName:\"Steve\"}", "");
        for (String boss : List.of("chagaroth", "jzahar", "shadowboss", "dragonboss")) {
            add(exhibits, boss, "{ACDeathTime:120}", "");
        }
        add(exhibits, "jzahar", "{ACDeathTime:300}", "");
        for (int phase = 2; phase <= 3; phase++) add(exhibits, "jzahar", "{Phase:" + phase + "}", "");
        for (String armored : List.of("ghoul", "omothol_ghoul", "abyssalzombie", "gskeleton", "antiskeleton", "antizombie", "antiplayer")) {
            for (String armor : List.of("iron", "leather", "abyssalcraft:depths")) {
                add(exhibits, armored, "", armor);
            }
        }
        for (String hatted : List.of("ghoul", "gskeleton", "remnant", "jzaharminion", "dreadling", "shadowcreature",
                "shadowmonster", "shadowbeast")) {
            add(exhibits, hatted, "", "pumpkin");
        }
        for (String shadow : List.of("shadowcreature", "shadow_ghoul", "shadowboss")) {
            exhibits.add(new Exhibit(type(shadow), "", "in daylight",
                creature -> creature.setPos(0.5D, BRIGHT, 0.5D)));
        }
        return exhibits;
    }

    private static void add(List<Exhibit> exhibits, String id, String data, String equipment) {
        exhibits.add(new Exhibit(type(id), data, equipment, creature -> {
            if (creature instanceof LivingEntity living && !equipment.isEmpty()) equip(living, equipment);
        }));
    }

    private static void equip(LivingEntity creature, String equipment) {
        creature.setItemSlot(EquipmentSlot.MAINHAND, Items.IRON_SWORD.getDefaultInstance());
        creature.setItemSlot(EquipmentSlot.OFFHAND, Items.TORCH.getDefaultInstance());
        if (equipment.equals("pumpkin")) {
            creature.setItemSlot(EquipmentSlot.HEAD, Items.CARVED_PUMPKIN.getDefaultInstance());
            return;
        }
        creature.setItemSlot(EquipmentSlot.HEAD, item(equipment + "_helmet").getDefaultInstance());
        creature.setItemSlot(EquipmentSlot.CHEST, item(equipment + "_chestplate").getDefaultInstance());
        creature.setItemSlot(EquipmentSlot.LEGS, item(equipment + "_leggings").getDefaultInstance());
        creature.setItemSlot(EquipmentSlot.FEET, item(equipment + "_boots").getDefaultInstance());
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ACRef.parse(id));
    }

    private static EntityType<?> type(String id) {
        return BuiltInRegistries.ENTITY_TYPE.get(ACRef.id(id));
    }

    /** One entity from the front, while walking, from the back, and while striking. */
    private static final class Exhibit implements CreatureSheet.Exhibit {

        private static final float[] ANGLES = {25.0F, 90.0F, 205.0F, -30.0F};
        private static final int WALKING = 1;
        private static final int STRIKING = 3;

        private final String label;
        private final List<Entity> views = new ArrayList<>();

        Exhibit(EntityType<?> type, String data, String note, Consumer<Entity> setup) {
            label = EntityType.getKey(type).getPath() + " " + data + " " + note;
            for (float angle : ANGLES) {
                Entity entity = CreatureSheet.create(type, DARK, angle);
                if (entity == null) continue;
                if (!data.isEmpty()) {
                    EntityDevCompat.load(entity, data);
                    entity.setPos(0.5D, DARK - entity.getEyeHeight(), 0.5D);
                    CreatureSheet.turn(entity, angle);
                }
                setup.accept(entity);
                views.add(entity);
            }
        }

        @Override
        public String label() {
            return label;
        }

        @Override
        public List<Entity> views() {
            return views;
        }

        @Override
        public void tick() {
            for (int view = 0; view < views.size(); view++) {
                Entity entity = views.get(view);
                entity.tickCount++;
                if (!(entity instanceof LivingEntity creature)) continue;
                if (view == WALKING) EntityDevCompat.walk(creature);
                if (view == STRIKING) {
                    EntityDevCompat.strike(creature);
                    creature.yHeadRot = creature.yHeadRotO = creature.yBodyRot + 40.0F;
                    creature.setXRot(20.0F);
                    creature.xRotO = 20.0F;
                }
            }
        }
    }
}
