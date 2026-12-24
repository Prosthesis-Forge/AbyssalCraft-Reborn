package com.shinoow.abyssalcraft.core.knowledge.condition;

/** Met after meeting every creature of a list, even when all knowledge is granted. */
public class MandatoryMultiEntityCondition extends UnlockCondition {

    public MandatoryMultiEntityCondition(String... entityIds) {
        super(11, entityIds);
    }
}
