package com.shinoow.abyssalcraft.content.creature.shoggoth;

import java.util.Locale;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.world.ACDimensions;

/** The kinds of shoggoths. The dimension decides the kind, and the kind the skin, the loot and what a blow does. */
public enum ShoggothKind {

    OVERWORLD(null, victim -> {}),
    ABYSSAL(ACDimensions.ABYSSAL_WASTELAND, Infection::coralium),
    DREADED(ACDimensions.DREADLANDS, Infection::dread),
    OMOTHOL(ACDimensions.OMOTHOL, victim -> victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100))),
    SHADOW(ACDimensions.DARK_REALM, victim -> victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100)));

    private static final ShoggothKind[] ALL = values();

    @Nullable
    private final ResourceKey<Level> home;
    final Consumer<LivingEntity> blow;

    ShoggothKind(@Nullable ResourceKey<Level> home, Consumer<LivingEntity> blow) {
        this.home = home;
        this.blow = blow;
    }

    /** The kind that lives in a dimension. All dimensions of other mods and of the game share one. */
    public static ShoggothKind of(Level level) {
        for (ShoggothKind kind : ALL) if (kind.home == level.dimension()) return kind;
        return OVERWORLD;
    }

    static ShoggothKind byNumber(int number) {
        return number >= 0 && number < ALL.length ? ALL[number] : OVERWORLD;
    }

    String lootTable() {
        return name().toLowerCase(Locale.ROOT) + "_shoggoth";
    }
}
