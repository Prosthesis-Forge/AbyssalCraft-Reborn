package com.shinoow.abyssalcraft.content.machine.researchtable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;

/** Opens the menu of the research table. */
public class ResearchTableBlockEntity extends ACBlockEntity implements MenuProvider {

    public ResearchTableBlockEntity(BlockPos pos, BlockState state) {
        super(ResearchTables.RESEARCH_TABLE_BE.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.abyssalcraft.research_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInv, Player player) {
        return new ResearchTableMenu(ResearchTables.RESEARCH_TABLE_MENU.get(), windowId, playerInv);
    }

    @Override
    protected void saveData(DataWriter out) {
        // No persistent state yet.
    }

    @Override
    protected void loadData(DataReader in) {
        // No persistent state yet.
    }
}
