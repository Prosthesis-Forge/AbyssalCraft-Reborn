package com.shinoow.abyssalcraft.content.world.structure;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;

/** The creatures that wait in a structure, and how close a player must come to wake them. */
public enum Encounter {
    CHAGAROTH("chagaroth_spawner", () -> BossEntities.CHAGAROTH.get(), 32, true),
    JZAHAR("jzahar_spawner", () -> BossEntities.JZAHAR.get(), 12, true) {
        @Override
        boolean wakesFor(Player player, BlockPos pos) {
            return super.wakesFor(player, pos) && player.getY() >= pos.getY() - 1;
        }
    },
    DREADGUARD("dreadguard_spawner", () -> BossEntities.DREADGUARD.get(), 16, false),
    GATEKEEPER_MINION("gatekeeper_minion_spawner", () -> BossEntities.GATEKEEPER_MINION.get(), 16, false);

    private final String block;
    private final Supplier<EntityType<? extends Mob>> creature;
    private final int range;
    private final boolean boss;

    Encounter(String block, Supplier<EntityType<? extends Mob>> creature, int range, boolean boss) {
        this.block = block;
        this.creature = creature;
        this.range = range;
        this.boss = boss;
    }

    public String block() {
        return block;
    }

    public EntityType<? extends Mob> creature() {
        return creature.get();
    }

    int range() {
        return range;
    }

    boolean isBoss() {
        return boss;
    }

    boolean wakesFor(Player player, BlockPos pos) {
        return !player.isCreative() && !player.isSpectator();
    }
}
