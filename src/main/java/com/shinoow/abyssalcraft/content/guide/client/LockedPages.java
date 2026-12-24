package com.shinoow.abyssalcraft.content.guide.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.core.client.font.AkloFont;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;

/** Writes the titles of locked pages in the runes of Aklo, with a hint about the research that they need. */
public final class LockedPages {

    /** The name in the list of entries, and the tooltip that tells how to unlock the page. */
    public record Look(MutableComponent name, List<Component> hint) {}

    private static final String NEVER = "gui.abyssalcraft.necronomicon.patchouli.locked.description";
    private static Map<ResourceLocation, Look> looks;

    private LockedPages() {}

    /** How to show an entry of a book, or {@code null} if it needs no research. */
    public static Look look(ResourceLocation entry) {
        if (looks == null) {
            looks = new HashMap<>();
            for (NecronomiconPage page : NecronomiconPages.all()) {
                if (page.research() != null) {
                    looks.put(page.entry(), new Look(AkloFont.write(page.id()), List.of(hint(page.research()))));
                }
            }
        }
        return looks.get(entry);
    }

    private static Component hint(ResourceLocation id) {
        IResearchItem research = ResearchRegistry.instance().getResearchItemById(id);
        if (research == null) return Component.translatable(NEVER);
        MutableComponent names = Component.empty();
        for (String target : ResearchAdvancements.conditionTargets(research)) {
            if (!names.getSiblings().isEmpty()) names.append(", ");
            names.append(Component.translatable(target));
        }
        return Component.translatable(ResearchAdvancements.conditionKey(research), names);
    }
}
