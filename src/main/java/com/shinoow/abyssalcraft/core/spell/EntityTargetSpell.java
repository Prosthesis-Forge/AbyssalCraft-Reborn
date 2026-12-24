package com.shinoow.abyssalcraft.core.spell;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A spell cast on a creature. */
public abstract class EntityTargetSpell extends Spell {

    private float range = 15;

    protected EntityTargetSpell(String id, int bookType, float requiredEnergy, ItemStack... reagents) {
        super(id, bookType, requiredEnergy, reagents);
    }

    protected void setRange(float range) {
        this.range = range;
    }

    public float getRange() {
        return range;
    }

    /** Checks if the spell may affect the given target. */
    protected abstract boolean canCastSpellOnTarget(LivingEntity target, ScrollType scrollType);

    /** Applies the spell effect to the resolved target (server-side). */
    public abstract void castSpellOnTarget(Level level, BlockPos pos, Player player, ScrollType scrollType, LivingEntity target);

    @Override
    public boolean canCastSpell(Level level, BlockPos pos, Player player, ScrollType scrollType) {
        // Targeting is resolved client-side.
        return false;
    }

    @Override
    protected void castSpellClient(Level level, BlockPos pos, Player player, ScrollType scrollType) {
    }

    @Override
    protected void castSpellServer(Level level, BlockPos pos, Player player, ScrollType scrollType) {
    }
}
