package com.shinoow.abyssalcraft.core.knowledge.condition;

import com.shinoow.abyssalcraft.core.knowledge.KnowledgeType;

/** Something a player must have done before a research entry unlocks. */
public interface IUnlockCondition {

    boolean areConditionObjectsEqual(Object other);

    Object getConditionObject();

    int getType();

    IUnlockCondition setHint(String hint);

    String getHint();

    int getPointsCost();

    IUnlockCondition setPointsCost(int cost);

    KnowledgeType getKnowledgeType();

    IUnlockCondition setKnowledgeType(KnowledgeType type);
}
