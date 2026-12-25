package com.shinoow.abyssalcraft.content.creature.client;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import com.shinoow.abyssalcraft.platform.client.geo.PosedModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

import java.util.Set;
import java.util.UUID;

/** The tentacles on the faces of the two star spawn, the creators of the mod. */
public final class StarSpawnTentacles {

    private static final Set<UUID> STAR_SPAWN = Set.of(
        UUID.fromString("a5d8abca-0979-4bb0-825a-f1ccda0b350b"),
        UUID.fromString("08f3211c-d425-47fd-afd8-f0e7f94152c4"));

    private static final PosedModel<AbstractClientPlayer> TENTACLES = new PosedModel<>("player/star_spawn_tentacles",
        ACRef.id("textures/model/tentacles.png"), (bones, player, partialTick) -> {
            for (int limb = 1; limb <= 4; limb++) {
                float speed = limb == 1 || limb == 4 ? 0.0299F : 0.0301F;
                float angle = Mth.sin((player.tickCount + partialTick) * speed) * 4.5F * Mth.DEG_TO_RAD;
                bones.turnX("limb" + limb, angle);
                for (int segment = 2; segment <= 4; segment++) bones.turnX("limb" + limb + "_" + segment, angle);
            }
        });

    private StarSpawnTentacles() {}

    /** Draws them on the head of a player, if the player has any. */
    public static void draw(AbstractClientPlayer player, float partialTick, WorldCanvas canvas) {
        if (!STAR_SPAWN.contains(player.getUUID())) return;
        canvas.pose().translate(0.0F, -0.22F, 0.0F);
        TENTACLES.drawOnPart(canvas, player, partialTick);
    }
}
