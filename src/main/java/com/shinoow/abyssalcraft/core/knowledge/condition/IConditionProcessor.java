package com.shinoow.abyssalcraft.core.knowledge.condition;

import com.shinoow.abyssalcraft.core.knowledge.NecroData;

import net.minecraft.world.entity.player.Player;

/** Checks one type of unlock condition. */
@FunctionalInterface
public interface IConditionProcessor {

    boolean processUnlock(IUnlockCondition condition, NecroData data, Player player);
}
