package com.shinoow.abyssalcraft.platform.dev;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

//? if >=26.4 {
/*import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.world.InteractionHand;
*///?}

/** Entities for the developer tools. */
public final class EntityDevCompat {

    private EntityDevCompat() {}

    /** Moves the legs of a creature as if it had walked for a tick. */
    public static void walk(LivingEntity creature) {
        creature.walkAnimation.update(1.0F, 1.0F/*? if >=26.1 {*//*, 1.0F*//*?}*/);
    }

    /** Holds an arm of a creature in the middle of a blow. */
    public static void strike(LivingEntity creature) {
        //? if >=26.4 {
        /*if (creature.getSwingAnimation(1.0F) >= 0.4F) return;
        EntityCompat.swing(creature, InteractionHand.MAIN_HAND);
        creature.baseTick();
        *///?} else {
        creature.swinging = true;
        creature.attackAnim = creature.oAttackAnim = 0.4F;
        //?}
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
