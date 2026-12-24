package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.content.creature.boss.Dragon;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import com.shinoow.abyssalcraft.platform.dev.ClientDevCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Shows every entity of the mod from several sides and in several moods, saves the pages as screenshots and closes the
 * game. It runs when the game starts with {@code -Dabyssalcraft.gallery=true}.
 */
public final class CreatureGallery extends Screen {

    private static final int COLUMNS = 2;
    private static final int ROWS = 3;
    private static final int PAGE = COLUMNS * ROWS;
    private static final int TICKS_PER_PAGE = 25;
    /** In the ground of a flat world, where creatures of the shadow are solid. */
    private static final double DARK = -63.0D;
    private static final double BRIGHT = 100.0D;

    private static boolean started;
    private static int ticksInWorld;

    private final List<Exhibit> exhibits;
    private int page;
    private int age;

    private CreatureGallery(List<Exhibit> exhibits) {
        super(Component.empty());
        this.exhibits = exhibits;
    }

    public static void register() {
        if (Boolean.getBoolean("abyssalcraft.gallery")) ClientHooksCompat.queueClientTick(CreatureGallery::open);
    }

    private static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!started && minecraft.screen instanceof TitleScreen) {
            started = true;
            minecraft.getWindow().setWindowed(1600, 960);
            ClientDevCompat.createFlatWorld("gallery");
        } else if (minecraft.player != null && ++ticksInWorld == 60) {
            minecraft.setScreen(new CreatureGallery(exhibits(minecraft)));
        }
    }

    private static List<Exhibit> exhibits(Minecraft minecraft) {
        List<Exhibit> exhibits = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID))
            .forEach(type -> exhibits.add(new Exhibit(minecraft, type, "", "", creature -> {})));
        for (int type = 1; type <= 3; type++) add(exhibits, minecraft, "depths_ghoul", "{GhoulType:" + type + "}", "");
        add(exhibits, minecraft, "depths_ghoul", "{IsBaby:1b}", "iron");
        for (int type = 1; type <= 4; type++) add(exhibits, minecraft, "shoggoth", "{ShoggothType:" + type + "}", "");
        for (int job = 1; job <= 6; job++) add(exhibits, minecraft, "remnant", "{Profession:" + job + "}", "");
        for (String boss : List.of("chagaroth", "jzahar", "shadowboss", "dragonboss")) {
            add(exhibits, minecraft, boss, "{ACDeathTime:120}", "");
        }
        add(exhibits, minecraft, "jzahar", "{ACDeathTime:600}", "");
        for (String armored : List.of("ghoul", "omothol_ghoul", "gskeleton", "antiskeleton", "antizombie", "antiplayer")) {
            for (String armor : List.of("iron", "leather", "abyssalcraft:depths")) {
                add(exhibits, minecraft, armored, "", armor);
            }
        }
        for (String hatted : List.of("ghoul", "gskeleton", "remnant", "jzaharminion", "dreadling", "shadowcreature",
                "shadowmonster", "shadowbeast")) {
            add(exhibits, minecraft, hatted, "", "pumpkin");
        }
        for (String shadow : List.of("shadowcreature", "shadow_ghoul", "shadowboss")) {
            exhibits.add(new Exhibit(minecraft, type(shadow), "", "in daylight",
                creature -> creature.setPos(0.5D, BRIGHT, 0.5D)));
        }
        return exhibits;
    }

    private static void add(List<Exhibit> exhibits, Minecraft minecraft, String id, String data, String equipment) {
        exhibits.add(new Exhibit(minecraft, type(id), data, equipment, creature -> {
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

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        List<Exhibit> shown = exhibits.subList(page * PAGE, Math.min((page + 1) * PAGE, exhibits.size()));
        shown.forEach(Exhibit::tick);
        if (++age < TICKS_PER_PAGE) return;
        age = 0;
        Screenshot.grab(minecraft.gameDirectory, "gallery_%02d.png".formatted(page), minecraft.getMainRenderTarget(),
            message -> {});
        if (++page * PAGE >= exhibits.size()) {
            ModInfo.LOGGER.info("Saved {} pages of the gallery", page);
            minecraft.stop();
            page = 0;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xFF8090A0);
        int cellWidth = width / COLUMNS;
        int cellHeight = height / ROWS;
        for (int index = 0; index < PAGE && page * PAGE + index < exhibits.size(); index++) {
            Exhibit exhibit = exhibits.get(page * PAGE + index);
            int x = index % COLUMNS * cellWidth;
            int y = index / COLUMNS * cellHeight;
            graphics.renderOutline(x, y, cellWidth, cellHeight, 0xFF405060);
            graphics.enableScissor(x + 1, y + 1, x + cellWidth - 1, y + cellHeight - 1);
            exhibit.draw(graphics, x, y, cellWidth, cellHeight, partialTick);
            graphics.disableScissor();
            graphics.drawString(font, exhibit.label, x + 4, y + 4, 0xFFFFFFFF);
        }
    }

    /** One entity from the front, while walking, from the back, and while striking, each before its hit box. */
    private static final class Exhibit {

        private static final float[] ANGLES = {25.0F, 90.0F, 205.0F, -30.0F};
        private static final int WALKING = 1;
        private static final int STRIKING = 3;

        private final String label;
        private final List<Entity> views = new ArrayList<>();

        Exhibit(Minecraft minecraft, EntityType<?> type, String data, String note, Consumer<Entity> setup) {
            label = EntityType.getKey(type).getPath() + " " + data + " " + note;
            for (float angle : ANGLES) {
                Entity entity = type.create(minecraft.level);
                if (entity == null) continue;
                if (!data.isEmpty()) entity.load(parse(data));
                entity.setPos(0.5D, DARK - entity.getEyeHeight(), 0.5D);
                setup.accept(entity);
                turn(entity, angle);
                views.add(entity);
            }
        }

        private static CompoundTag parse(String data) {
            try {
                return TagParser.parseTag(data);
            } catch (CommandSyntaxException e) {
                throw new IllegalArgumentException(data, e);
            }
        }

        private static void turn(Entity entity, float angle) {
            float yaw = entity instanceof Dragon ? angle : angle + 180.0F;
            entity.setYRot(yaw);
            entity.yRotO = yaw;
            if (!(entity instanceof LivingEntity creature)) return;
            creature.yBodyRot = creature.yBodyRotO = yaw;
            creature.yHeadRot = creature.yHeadRotO = yaw;
        }

        void tick() {
            for (int view = 0; view < views.size(); view++) {
                Entity entity = views.get(view);
                entity.tickCount++;
                if (!(entity instanceof LivingEntity creature)) continue;
                if (view == WALKING) creature.walkAnimation.update(1.0F, 1.0F);
                if (view == STRIKING) {
                    creature.swinging = true;
                    creature.attackAnim = creature.oAttackAnim = 0.4F;
                    creature.yHeadRot = creature.yHeadRotO = creature.yBodyRot + 40.0F;
                    creature.setXRot(20.0F);
                    creature.xRotO = 20.0F;
                }
            }
        }

        void draw(GuiGraphics graphics, int x, int y, int width, int height, float partialTick) {
            for (int view = 0; view < views.size(); view++) {
                Entity entity = views.get(view);
                float size = Math.max(entity.getBbHeight() * 1.25F, entity.getBbWidth() * 1.5F);
                float scale = Math.min(height * 0.8F, (float) width / ANGLES.length) / Math.max(size, 0.5F);
                int middle = x + width * (view * 2 + 1) / (ANGLES.length * 2);
                int feet = y + height * 9 / 10;
                int boxWidth = Math.round(entity.getBbWidth() * scale);
                int boxHeight = Math.round(entity.getBbHeight() * scale);
                graphics.renderOutline(middle - boxWidth / 2, feet - boxHeight, boxWidth, boxHeight, 0xFFFFE060);
                ClientDevCompat.draw(graphics, entity, middle, feet, scale, 10.0F, partialTick);
            }
        }
    }
}
