package com.shinoow.abyssalcraft.content.knowledge;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;

/** A page that holds one research. */
public final class LostPageItem extends WritingItem {

    private static final String KNOWLEDGE = "Knowledge";

    public static ItemStack of(IResearchItem research) {
        ItemStack stack = new ItemStack(BookItems.LOST_PAGE.get());
        ItemDataCompat.putString(stack, KNOWLEDGE, research.getID().toString());
        return stack;
    }

    /** What the page teaches, or null for an empty one and for research that has to be earned. */
    private static IResearchItem research(ItemStack stack) {
        ResourceLocation id = ResourceLocation.tryParse(ItemDataCompat.getString(stack, KNOWLEDGE));
        IResearchItem research = id == null ? null : ResearchRegistry.instance().getResearchItemById(id);
        return research == null || KnowledgeGate.mustBeEarned(research) ? null : research;
    }

    @Override
    protected boolean teach(ServerPlayer reader, ItemStack stack) {
        IResearchItem research = research(stack);
        return research != null && ResearchAdvancements.complete(reader, research);
    }

    @Override
    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        IResearchItem research = research(stack);
        if (research != null) {
            tooltip.add(Component.translatable("tooltip.abyssalcraft.lost_page", Component.translatable(research.getName())));
        }
    }
}
