package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.content.machine.materializer.MaterializerMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Screen of the materializer. */
public class MaterializerScreen extends MenuScreenCompat<MaterializerMenu> {

    private Button previous;
    private Button next;

    public MaterializerScreen(MaterializerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/materializer");
    }

    @Override
    protected void init() {
        super.init();
        previous = addRenderableWidget(pageButton("<", 0, 104));
        next = addRenderableWidget(pageButton(">", 1, 158));
        updateButtons();
    }

    private Button pageButton(String label, int direction, int x) {
        return Button.builder(Component.literal(label), button -> press(direction))
            .bounds(leftPos + x, topPos + 4, 10, 11).build();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    private void updateButtons() {
        ScreenCompat.show(previous, menu.maxPage() > 0);
        ScreenCompat.show(next, menu.maxPage() > 0);
        previous.active = menu.page() > 0;
        next.active = menu.page() < menu.maxPage();
    }

    @Override
    protected void drawLabels(Canvas canvas) {
        super.drawLabels(canvas);
        if (menu.maxPage() == 0) return;
        String page = (menu.page() + 1) + "/" + (menu.maxPage() + 1);
        canvas.text(page, 136 - font.width(page) / 2, 6, TEXT);
    }
}
