package com.shinoow.abyssalcraft.content.spell;

import com.shinoow.abyssalcraft.content.knowledge.NecronomiconItem;
import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.IntStream;

/** Where a Necronomicon writes a spell on a scroll. */
public final class SpellbookMenu extends ContainerMenuBase {

    public static final int INPUT_SLOTS = 6;
    private static final int RESULT_SLOT = 6;

    private final SimpleContainer inputs = new SimpleContainer(INPUT_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            refreshResult();
        }
    };
    private final SimpleContainer result = new SimpleContainer(1);
    private final InteractionHand hand;
    private final ItemStack book;
    private final Player user;
    private Spell currentSpell;

    public SpellbookMenu(int windowId, Inventory inventory, InteractionHand hand, ItemStack book) {
        super(Spells.SPELLBOOK_MENU.get(), windowId, RESULT_SLOT + 1);
        this.hand = hand;
        this.book = book;
        this.user = inventory.player;

        addSlot(new MenuSlot(SlotUse.INPUT, inputs, 0, 51, 73) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof ScrollItem; }
            @Override public int getMaxStackSize() { return 1; }
        });
        addSlot(new ReagentSlot(inputs, 1, 51, 48));
        addSlot(new ReagentSlot(inputs, 2, 76, 69));
        addSlot(new ReagentSlot(inputs, 3, 65, 98));
        addSlot(new ReagentSlot(inputs, 4, 37, 98));
        addSlot(new ReagentSlot(inputs, 5, 26, 69));
        addSlot(new ResultSlot(result, 0, 134, 73));

        addPlayerInventory(inventory, 156, hand);
        refreshResult();
    }

    public SpellbookMenu(int windowId, Inventory inventory, FriendlyByteBuf data) {
        this(windowId, inventory, readHand(data));
    }

    private SpellbookMenu(int windowId, Inventory inventory, InteractionHand hand) {
        this(windowId, inventory, hand, inventory.player.getItemInHand(hand));
    }

    private static InteractionHand readHand(FriendlyByteBuf data) {
        return data.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    private void refreshResult() {
        currentSpell = resolveSpell();
        ItemStack scroll = inputs.getItem(0);
        ItemStack output = currentSpell == null ? ItemStack.EMPTY : ScrollItem.inscribe(scroll, currentSpell);
        result.setItem(0, output);
        broadcastChanges();
    }

    /** The spell that the reagents write on the empty scroll, or null. */
    private Spell resolveSpell() {
        if (!(book.getItem() instanceof NecronomiconItem necronomicon) || !(inputs.getItem(0).getItem() instanceof ScrollItem scroll)
            || ScrollItem.spell(inputs.getItem(0)) != null) return null;
        List<ItemStack> reagents = reagents();
        return Spells.ALL.stream().filter(spell -> spell.isEnabled() && spell.book() <= necronomicon.bookType()
            && scroll.type().carries(spell.scroll()) && Requirement.assign(spell.reagents(), reagents) != null).findFirst().orElse(null);
    }

    private List<ItemStack> reagents() {
        return IntStream.range(1, INPUT_SLOTS).mapToObj(inputs::getItem).toList();
    }

    private boolean canCommit(Player player) {
        return currentSpell != null && currentSpell == resolveSpell() && stillValid(player);
    }

    private ItemStack commit(Player player) {
        if (!canCommit(player)) return ItemStack.EMPTY;
        Spell spell = currentSpell;
        List<Integer> used = Requirement.assign(spell.reagents(), reagents());
        ItemStack output = ScrollItem.inscribe(inputs.getItem(0), spell);
        inputs.removeItem(0, 1);
        for (int index = 0; index < used.size(); index++) {
            inputs.removeItem(used.get(index) + 1, spell.reagents().get(index).count());
        }
        refreshResult();
        return output;
    }

    @Override
    public boolean stillValid(Player player) {
        return !book.isEmpty() && player.getItemInHand(hand) == book
            && book.getItem() instanceof NecronomiconItem;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return index == RESULT_SLOT ? quickTakeResult(player) : super.quickMoveStack(player, index);
    }

    private ItemStack quickTakeResult(Player player) {
        ItemStack output = result.getItem(0).copy();
        if (output.isEmpty() || !fits(output)) return ItemStack.EMPTY;
        ItemStack crafted = commit(player);
        if (crafted.isEmpty()) return ItemStack.EMPTY;
        ItemStack transfer = crafted.copy();
        if (!moveItemStackTo(transfer, contentSlots, slots.size(), true) || !transfer.isEmpty()) {
            InventoryCompat.drop(player, transfer);
        }
        return crafted;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, inputs);
    }

    /** A slot for anything but scrolls, which belong into their own. */
    private static final class ReagentSlot extends MenuSlot {
        private ReagentSlot(Container container, int index, int x, int y) { super(SlotUse.INPUT, container, index, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return !(stack.getItem() instanceof ScrollItem); }
    }

    private final class ResultSlot extends MenuSlot {
        private ResultSlot(Container container, int index, int x, int y) { super(SlotUse.RESULT, container, index, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return false; }
        @Override public boolean mayPickup(Player player) { return canCommit(player); }
        @Override public ItemStack remove(int amount) { return amount > 0 ? commit(user) : ItemStack.EMPTY; }
    }
}
