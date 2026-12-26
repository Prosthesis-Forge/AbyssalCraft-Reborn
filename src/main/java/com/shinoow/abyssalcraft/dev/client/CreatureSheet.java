package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.content.creature.boss.Dragon;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import com.shinoow.abyssalcraft.platform.dev.client.ClientDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/** A page with creatures, each shown several times next to each other before its hit box. */
final class CreatureSheet extends ScreenCompat {

    /** The same creature several times. */
    interface Exhibit {

        String label();

        List<? extends Entity> views();

        /** Runs once a tick. */
        void tick();
    }

    private static final int COLUMNS = 2;
    private static final int ROWS = 3;
    private static final int PAGE = COLUMNS * ROWS;
    private static int lastId;

    private final List<? extends Exhibit> exhibits;

    private CreatureSheet(List<? extends Exhibit> exhibits) {
        super(Component.empty());
        this.exhibits = exhibits;
    }

    /** @param pause how many ticks after a page opens its picture is taken */
    static List<Gallery.Picture> pictures(List<? extends Exhibit> exhibits, int pause) {
        List<Gallery.Picture> pictures = new ArrayList<>();
        for (int start = 0; start < exhibits.size(); start += PAGE) {
            List<? extends Exhibit> page = exhibits.subList(start, Math.min(start + PAGE, exhibits.size()));
            pictures.add(new Gallery.Picture("page", pause, List.of(() -> ScreenCompat.open(new CreatureSheet(page)))));
        }
        return pictures;
    }

    /** A creature outside of the world, or null. Its eyes are at a height, and it is turned to one side. */
    static Entity create(EntityType<?> type, double eyes, float angle) {
        Entity entity = MobSpawnCompat.create(type, Minecraft.getInstance().level);
        if (entity == null) return null;
        // From 26.4 on a creature gets its id when it enters a world, which these never do.
        entity.setId(--lastId);
        entity.setPos(0.5D, eyes - entity.getEyeHeight(), 0.5D);
        turn(entity, angle);
        return entity;
    }

    static void turn(Entity entity, float angle) {
        float yaw = entity instanceof Dragon ? angle : angle + 180.0F;
        entity.setYRot(yaw);
        entity.yRotO = yaw;
        if (!(entity instanceof LivingEntity creature)) return;
        creature.yBodyRot = creature.yBodyRotO = yaw;
        creature.yHeadRot = creature.yHeadRotO = yaw;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        exhibits.forEach(Exhibit::tick);
    }

    @Override
    protected void drawContents(Canvas canvas) {
        canvas.fill(0, 0, width, height, 0xFF8090A0);
        int cellWidth = width / COLUMNS;
        int cellHeight = height / ROWS;
        for (int index = 0; index < exhibits.size(); index++) {
            Exhibit exhibit = exhibits.get(index);
            int x = index % COLUMNS * cellWidth;
            int y = index / COLUMNS * cellHeight;
            canvas.outline(x, y, cellWidth, cellHeight, 0xFF405060);
            canvas.within(x + 1, y + 1, x + cellWidth - 1, y + cellHeight - 1,
                () -> draw(canvas, exhibit.views(), x, y, cellWidth, cellHeight));
            canvas.shadowed(Component.literal(exhibit.label()), x + 4, y + 4, 0xFFFFFFFF);
        }
    }

    private static void draw(Canvas canvas, List<? extends Entity> views, int x, int y, int width, int height) {
        for (int view = 0; view < views.size(); view++) {
            Entity entity = views.get(view);
            float size = Math.max(entity.getBbHeight() * 1.25F, entity.getBbWidth() * 1.5F);
            float scale = Math.min(height * 0.8F, (float) width / views.size()) / Math.max(size, 0.5F);
            int middle = x + width * (view * 2 + 1) / (views.size() * 2);
            int feet = y + height * 9 / 10;
            int boxWidth = Math.round(entity.getBbWidth() * scale);
            int boxHeight = Math.round(entity.getBbHeight() * scale);
            canvas.outline(middle - boxWidth / 2, feet - boxHeight, boxWidth, boxHeight, 0xFFFFE060);
            ClientDevCompat.draw(canvas, entity, middle, feet, scale, 10.0F);
        }
    }
}
