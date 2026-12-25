package com.shinoow.abyssalcraft.content.machine.materializer;

import com.shinoow.abyssalcraft.content.knowledge.NecronomiconItem;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagStorage;
import com.shinoow.abyssalcraft.core.menu.ContainerMenuBase;
import com.shinoow.abyssalcraft.core.recipe.MaterializationRecipe;
import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuSlot;
import com.shinoow.abyssalcraft.platform.menu.SlotUse;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** What a crystal bag and a Necronomicon can become together, in pages. */
public final class MaterializerMenu extends ContainerMenuBase {

    public static final int RESULT_COUNT = 18;
    private final Container machine;
    private final SimpleContainer results = new SimpleContainer(RESULT_COUNT);
    /** The page that is shown, and the last one. */
    private final ContainerData pages = new SimpleContainerData(2);
    private List<RecipeKind.Entry<MaterializationRecipe>> visible = List.of();
    private int lastContents;
    private Object lastRecipes;

    public MaterializerMenu(int windowId, Inventory inventory, MaterializerBlockEntity machine) {
        this(windowId, inventory, (Container) machine);
    }

    private MaterializerMenu(int windowId, Inventory inventory, Container machine) {
        super(Materializers.MATERIALIZER_MENU.get(), windowId, MaterializerBlockEntity.SLOT_COUNT + RESULT_COUNT);
        checkContainerSize(machine, MaterializerBlockEntity.SLOT_COUNT);
        this.machine = machine;
        addSlot(new MenuSlot(SlotUse.INPUT, machine, MaterializerBlockEntity.SLOT_BAG, 14, 17) {
            @Override public boolean mayPlace(ItemStack stack) { return CrystalBagStorage.isBag(stack); }
            @Override public int getMaxStackSize() { return 1; }
        });
        addSlot(new MenuSlot(SlotUse.INPUT, machine, MaterializerBlockEntity.SLOT_BOOK, 14, 53) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof NecronomiconItem; }
            @Override public int getMaxStackSize() { return 1; }
        });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 6; col++) {
            int index = col + row * 6;
            addSlot(new MaterializerResultSlot(this, results, index, 44 + col * 18, 17 + row * 18));
        }
        addPlayerInventory(inventory, 84);
        addDataSlots(pages);
        refreshResults();
    }

    public MaterializerMenu(int windowId, Inventory inventory, FriendlyByteBuf ignored) {
        this(windowId, inventory, new SimpleContainer(MaterializerBlockEntity.SLOT_COUNT));
    }

    @Override public boolean stillValid(Player player) { return machine.stillValid(player); }
    public int page() { return pages.get(0); }
    public int maxPage() { return pages.get(1); }

    ItemStack displayedResult(int index) {
        return index >= 0 && index < RESULT_COUNT ? results.getItem(index) : ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && page() > 0) pages.set(0, page() - 1);
        else if (id == 1 && page() < maxPage()) pages.set(0, page() + 1);
        else return false;
        refreshResults();
        return true;
    }

    @Override
    public void broadcastChanges() {
        if (machine instanceof MaterializerBlockEntity blockEntity) {
            if (contents(blockEntity) != lastContents || RecipeKind.source(blockEntity.getLevel()) != lastRecipes) {
                refreshResults();
            }
        }
        super.broadcastChanges();
    }

    private void refreshResults() {
        if (!(machine instanceof MaterializerBlockEntity blockEntity) || blockEntity.getLevel() == null) return;
        if (blockEntity.getLevel().isClientSide()) return;
        List<RecipeKind.Entry<MaterializationRecipe>> available = blockEntity.availableRecipes();
        int maxPage = Math.max(0, (available.size() - 1) / RESULT_COUNT);
        pages.set(1, maxPage);
        if (page() > maxPage) pages.set(0, maxPage);
        int start = page() * RESULT_COUNT;
        int end = Math.min(start + RESULT_COUNT, available.size());
        visible = new ArrayList<>(available.subList(start, end));
        for (int index = 0; index < RESULT_COUNT; index++) {
            ItemStack display = index < visible.size() ? visible.get(index).recipe().result().copy() : ItemStack.EMPTY;
            if (!ItemStack.matches(results.getItem(index), display)) results.setItem(index, display);
        }
        lastContents = contents(blockEntity);
        lastRecipes = RecipeKind.source(blockEntity.getLevel());
    }

    private static int contents(MaterializerBlockEntity blockEntity) {
        ItemStack bag = blockEntity.getItem(MaterializerBlockEntity.SLOT_BAG);
        ItemStack book = blockEntity.getItem(MaterializerBlockEntity.SLOT_BOOK);
        int hash = 31 * BuiltInRegistries.ITEM.getId(bag.getItem()) + ItemDataCompat.hash(bag);
        return 31 * hash + BuiltInRegistries.ITEM.getId(book.getItem());
    }

    boolean canCraftVisible(int index, Player player) {
        ItemStack carried = getCarried();
        ItemStack result = displayedResult(index);
        boolean cursorRoom = carried.isEmpty() || ItemDataCompat.isSame(carried, result)
            && carried.getCount() + result.getCount() <= carried.getMaxStackSize();
        return index >= 0 && index < RESULT_COUNT && !results.getItem(index).isEmpty()
            && cursorRoom && (!(machine instanceof MaterializerBlockEntity) || index < visible.size());
    }

    boolean commitVisible(int index) {
        if (!(machine instanceof MaterializerBlockEntity blockEntity) || index < 0 || index >= visible.size()) {
            return false;
        }
        boolean crafted = !blockEntity.craft(visible.get(index).id()).isEmpty();
        refreshResults();
        return crafted;
    }

    ItemStack takeVisible(int index) {
        ItemStack display = displayedResult(index).copy();
        if (display.isEmpty()) return ItemStack.EMPTY;
        if (machine instanceof MaterializerBlockEntity) {
            return commitVisible(index) ? display : ItemStack.EMPTY;
        }
        return display;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= MaterializerBlockEntity.SLOT_COUNT && index < contentSlots) {
            return quickCraftResult(player, index - MaterializerBlockEntity.SLOT_COUNT);
        }
        ItemStack moved = super.quickMoveStack(player, index);
        refreshResults();
        return moved;
    }

    private ItemStack quickCraftResult(Player player, int visibleIndex) {
        if (!(machine instanceof MaterializerBlockEntity blockEntity) || visibleIndex >= visible.size()) return ItemStack.EMPTY;
        ResourceLocation recipeId = visible.get(visibleIndex).id();
        ItemStack result = visible.get(visibleIndex).recipe().result();
        ItemStack moved = ItemStack.EMPTY;
        int maxExecutions = Math.max(1, result.getMaxStackSize() / Math.max(1, result.getCount()));
        for (int execution = 0; execution < maxExecutions && fits(result); execution++) {
            ItemStack crafted = blockEntity.craft(recipeId);
            if (crafted.isEmpty()) break;
            ItemStack transfer = crafted.copy();
            if (!moveItemStackTo(transfer, contentSlots, slots.size(), false) || !transfer.isEmpty()) {
                InventoryCompat.drop(player, transfer);
                break;
            }
            if (moved.isEmpty()) moved = crafted.copy(); else moved.grow(crafted.getCount());
        }
        refreshResults();
        return moved;
    }
}
