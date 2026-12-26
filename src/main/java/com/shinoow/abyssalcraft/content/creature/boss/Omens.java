package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** The signs on the ground that belong to the move which a boss makes. */
final class Omens {

    private final Mob creature;
    private final int color;
    private final List<Omen> all = new ArrayList<>();

    Omens(Mob creature, int color) {
        this.creature = creature;
        this.color = color;
    }

    void add(Vec3 place, double radius, int ticks) {
        all.add(Omen.mark((ServerLevel) creature.level(), place, radius, ticks, color));
    }

    /** Moves a sign, given by its number, along with whoever is aimed at. */
    void move(int index, Vec3 place) {
        if (index < all.size()) all.get(index).setPos(place);
    }

    /** The move is over, or somebody has broken it. */
    void discard() {
        all.forEach(Omen::discard);
        all.clear();
    }

    /** Leaves the signs to themselves, because the blow comes after the end of the move. */
    void leave() {
        all.clear();
    }
}
