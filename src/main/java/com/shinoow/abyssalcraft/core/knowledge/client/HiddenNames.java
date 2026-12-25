package com.shinoow.abyssalcraft.core.knowledge.client;

import com.shinoow.abyssalcraft.core.client.font.AkloFont;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.ResearchItemTags;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.platform.client.ClientHooksCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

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
        if (tooltip.isEmpty() || stack.getItem().builtInRegistryHolder().tags().map(TagKey::location).map(ResearchItemTags::research)
            .allMatch(HiddenNames::isKnown)) return;
        Component name = tooltip.get(0);
        tooltip.set(0, AkloFont.write(BuiltInRegistries.ITEM.getKey(stack.getItem()))
            .withStyle(style -> style.applyTo(name.getStyle())));
    }

    private static boolean isKnown(ResourceLocation id) {
        Research research = Researches.get(id);
        Player player = Minecraft.getInstance().player;
        return research == null || player == null || KnowledgeGate.isUnlocked(player, research);
    }
}
