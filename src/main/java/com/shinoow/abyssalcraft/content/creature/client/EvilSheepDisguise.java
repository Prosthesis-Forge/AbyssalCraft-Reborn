package com.shinoow.abyssalcraft.content.creature.client;

import java.util.UUID;

import com.shinoow.abyssalcraft.content.creature.demon.AnimalKind;
import com.shinoow.abyssalcraft.content.creature.demon.EvilAnimal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** Tells an evil sheep on the client whose looks it has taken. */
public final class EvilSheepDisguise {

    private EvilSheepDisguise() {}

    public static void apply(UUID playerId, String playerName, int entityId) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || playerName.length() > 64) return;
        Entity entity = level.getEntity(entityId);
        if (entity instanceof EvilAnimal animal && animal.kind() == AnimalKind.SHEEP) {
            animal.setKilledPlayer(playerId, playerName);
        }
    }
}
