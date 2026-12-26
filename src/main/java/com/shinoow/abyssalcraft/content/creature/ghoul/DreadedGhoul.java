package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.Infection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Dreaded ghoul: fireproof, spreads the dread plague, and lashes about with the tentacles that have grown out of its back. */
public class DreadedGhoul extends AbstractGhoul {

    /** How far the tentacles reach. */
    private static final double LASH = 4.0D;

    public DreadedGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.lash").lasts(14, 6, 14).cooldown(90).reach(LASH - 0.5D).turning(15.0F, 0.0F).weight(12)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.zoglin.angry", 1.0F, 0.6F);
            })
            .acting(tick -> {
                if (tick == 0) Blows.sound(this, "entity.player.attack.sweep", 1.2F, 0.5F);
                if (tick == 2) lash();
            });
    }

    /** The tentacles come from both sides and meet in front. Only behind its back one is safe. */
    private void lash() {
        for (LivingEntity victim : Reach.ahead(this, LASH, 220.0D)) {
            if (Blows.strike(this, victim, 1.2F)) Body.knock(victim, position(), 0.5D, 0.2D);
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void afterBlow(Entity target) {
        Infection.dread(target);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(35.0D, 6.0D);
    }
}
