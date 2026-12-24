package com.shinoow.abyssalcraft.content.creature.base;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.creature.boss.ACBossMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.platform.entity.MonsterCompat;

/** The base of the hostile creatures. In hardcore mode their blows also deal damage that passes through armor. */
public class ACMob extends MonsterCompat {

    public ACMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        HardcoreMeleeDamage.applyChip(this, target, hardcoreChipBaseDamage());
        return super.doHurtTarget(target);
    }

    protected float hardcoreChipBaseDamage() {
        return this instanceof ACBossMob ? 4.5F : this instanceof EliteMob ? 3.0F : 1.5F;
    }

    /** The attributes of a vanilla monster, for creatures without values of their own. */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes();
    }
}
