package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** One of the eight elites and boss minions. */
public abstract class EliteMob extends ModeledMob {

    private final EliteKind kind;

    protected EliteMob(EntityType<? extends Monster> type, Level level, EliteKind kind) {
        super(type, level);
        this.kind = kind;
    }

    public EliteKind kind() {
        return kind;
    }

    @Override
    protected float piercingDamage() {
        return switch (kind) {
            case DREADGUARD, SKELETON_GOLIATH, SHUB_OFFSPRING, GATEKEEPER_MINION -> 3.0F;
            case REMNANT, CHAGAROTH_FIST, CHAGAROTH_SPAWN -> 1.5F;
            case DRAGON_MINION -> 0.0F;
        };
    }

    public static AttributeSupplier.Builder createAttributes(EliteKind kind) {
        return createAttributes(kind.health(), kind.attack(), kind.speed())
            .add(Attributes.FOLLOW_RANGE, kind.followRange())
            .add(Attributes.ARMOR, kind.armor())
            .add(Attributes.ARMOR_TOUGHNESS, kind == EliteKind.DREADGUARD ? 4.0D : 0.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, kind.knockbackResistance());
    }
}
