package com.shinoow.abyssalcraft.content.guide.network;

import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeHooks;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconItem;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Client request to consume a displayed Necronomicon leaf page; the server checks that the player may read the page. */
public final class NecronomiconPageActionMessage implements NetworkChannel.ACPacket {

    private final ResourceLocation pageId;

    public NecronomiconPageActionMessage(ResourceLocation pageId) {
        this.pageId = pageId;
    }

    public NecronomiconPageActionMessage(FriendlyByteBuf buffer) {
        this.pageId = buffer.readResourceLocation();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(pageId);
    }

    @Override
    public void handle(NetworkChannel.Context context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        int bookType = heldBookType(player);
        NecronomiconPages.find(pageId).filter(page -> canRead(player, page, bookType))
            .ifPresent(page -> KnowledgeHooks.onPageStudied(player, page.id().toString()));
    }

    private static int heldBookType(ServerPlayer player) {
        int main = bookType(player.getMainHandItem());
        int offhand = bookType(player.getOffhandItem());
        return Math.max(main, offhand);
    }

    private static int bookType(ItemStack stack) {
        return stack.getItem() instanceof NecronomiconItem book ? book.bookType() : -1;
    }

    private static boolean canRead(ServerPlayer player, NecronomiconPage page, int bookType) {
        if (!page.isIn(bookType)) {
            return false;
        }
        if (DimensionDataRegistry.instance().requiredBookType(player.level().dimension()).stream()
                .noneMatch(required -> bookType >= required)) {
            return false;
        }
        IResearchItem research = page.research() == null ? null
            : ResearchRegistry.instance().getResearchItemById(page.research());
        return research == null || KnowledgeGate.isKnown(NecroData.of(player), research);
    }
}