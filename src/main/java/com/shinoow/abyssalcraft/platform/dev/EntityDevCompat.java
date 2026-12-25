package com.shinoow.abyssalcraft.platform.dev;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;

/** Entities for the developer tools. */
public final class EntityDevCompat {

    private EntityDevCompat() {}

    /** Gives an entity data written as in a command. */
    public static void load(Entity entity, String data) {
        try {
            EntityDataCompat.load(entity, TagParser.parseTag(data));
        } catch (CommandSyntaxException exception) {
            throw new IllegalArgumentException(data, exception);
        }
    }
}
