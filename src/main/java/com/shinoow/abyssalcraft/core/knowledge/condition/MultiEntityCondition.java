package com.shinoow.abyssalcraft.core.knowledge.condition;

/** Unlocked by encountering any entity in the supplied set. */
public final class MultiEntityCondition extends UnlockCondition {

    public MultiEntityCondition(String... entityIds) {
        super(4, entityIds);
    }
}