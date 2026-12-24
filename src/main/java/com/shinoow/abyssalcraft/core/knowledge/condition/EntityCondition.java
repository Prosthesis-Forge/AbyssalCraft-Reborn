package com.shinoow.abyssalcraft.core.knowledge.condition;

/** Met after meeting a creature. */
public class EntityCondition extends UnlockCondition {

    public EntityCondition(String entityId) {
        super(1, entityId);
    }
}
