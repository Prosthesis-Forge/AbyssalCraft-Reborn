package com.shinoow.abyssalcraft.platform.dev;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Entities for the developer tools. */
public final class EntityDevCompat {

    private EntityDevCompat() {}

    /** Moves the legs of a creature as if it had walked for a tick. */
    public static void walk(LivingEntity creature) {
        creature.walkAnimation.update(1.0F, 1.0F/*? if >=26.1 {*//*, 1.0F*//*?}*/);
    }

    /** Gives an entity data written as in a command. */
    public static void load(Entity entity, String data) {
        try {
            EntityDataCompat.load(entity, TagParser.parseTag(data));
        } catch (CommandSyntaxException exception) {
            throw new IllegalArgumentException(data, exception);
        }
    }
}
