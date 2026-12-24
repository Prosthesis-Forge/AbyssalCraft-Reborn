package com.shinoow.abyssalcraft.core.knowledge.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.core.client.font.AkloFont;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.ResearchItemTags;
import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;

/** Shows names in the runes of Aklo until the local player has done the research that explains them. */
public final class HiddenNames {

    private HiddenNames() {}

    public static void register() {
        ClientHooksCompat.queueTooltip(HiddenNames::hide);
    }

    /** {@code name}, or the runes of {@code id} while the research is missing. {@code research} may be null. */
    public static Component of(Component name, ResourceLocation id, ResourceLocation research) {
        return isKnown(research) ? name : AkloFont.write(id);
    }

    private static void hide(ItemStack stack, List<Component> tooltip) {
        if (tooltip.isEmpty() || stack.getTags().map(TagKey::location).map(ResearchItemTags::research)
            .allMatch(HiddenNames::isKnown)) return;
        Component name = tooltip.get(0);
        tooltip.set(0, AkloFont.write(BuiltInRegistries.ITEM.getKey(stack.getItem()))
            .withStyle(style -> style.applyTo(name.getStyle())));
    }

    private static boolean isKnown(ResourceLocation id) {
        IResearchItem research = id == null ? null : ResearchRegistry.instance().getResearchItemById(id);
        Player player = Minecraft.getInstance().player;
        return research == null || player == null || KnowledgeGate.isUnlocked(NecroData.of(player), research, player);
    }
}
