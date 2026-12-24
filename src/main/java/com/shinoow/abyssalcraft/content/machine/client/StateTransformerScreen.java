package com.shinoow.abyssalcraft.content.machine.client;

import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformerBlockEntity;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformerMenu;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class StateTransformerScreen extends MenuScreenCompat<StateTransformerMenu> {

    private Button modeButton;

    public StateTransformerScreen(StateTransformerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/state_transformer", 238);
    }

    @Override
    protected void init() {
        super.init();
        modeButton = addRenderableWidget(Button.builder(modeLabel(), button -> switchMode())
            .bounds(leftPos + 2, topPos + 95, 40, 20).build());
    }

    private void switchMode() {
        if (!menu.processing()) {
            int nextMode = menu.mode() == StateTransformerBlockEntity.MODE_INSERT
                ? StateTransformerBlockEntity.MODE_EXTRACT : StateTransformerBlockEntity.MODE_INSERT;
            press(nextMode);
        }
    }

    private Component modeLabel() {
        return Component.translatable("gui.abyssalcraft.state_transformer."
            + (menu.mode() == StateTransformerBlockEntity.MODE_INSERT ? "insert" : "extract"));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (modeButton != null) {
            modeButton.active = !menu.processing();
            modeButton.setMessage(modeLabel());
        }
    }

    @Override
    protected void drawBackground(Canvas canvas) {
        super.drawBackground(canvas);
        int progress = Math.round(menu.progress() * 24.0F);
        if (progress > 0) picture(canvas, 6, 43, 176, 14, progress + 1, 16);
    }

    @Override
    protected boolean isTitleCentered() {
        return true;
    }
}
