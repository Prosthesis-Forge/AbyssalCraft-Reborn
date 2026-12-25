package com.shinoow.abyssalcraft.content.equipment.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.equipment.ArmorCompat;

/** Depths armor has a second layer around it. */
public final class DepthsArmorShell {

    private DepthsArmorShell() {}

    public static void register() {
        EntityRendererCompat.queueArmorShell(
            stack -> stack.getItem() instanceof ArmorCompat.Piece piece && piece.visual() == ArmorCompat.Visual.DEPTHS,
            ACRef.id("textures/models/armor/depths_layer_2_outer.png"),
            ACRef.id("textures/models/armor/depths_layer_1_outer.png"));
    }
}
