package com.shinoow.abyssalcraft.content.creature.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.level.Level;

/** Navigation shared by the mod's climbing mobs. */
public class ACWallClimberNavigation extends WallClimberNavigation {

    public ACWallClimberNavigation(Mob mob, Level level) {
        super(mob, level);
    }
}
