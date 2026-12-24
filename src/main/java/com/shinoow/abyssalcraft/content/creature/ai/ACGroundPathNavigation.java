package com.shinoow.abyssalcraft.content.creature.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;

/** Ground navigation shared by the mod's walking mobs. */
public class ACGroundPathNavigation extends GroundPathNavigation {

    public ACGroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }
}
