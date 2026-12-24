package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.core.knowledge.condition.IUnlockCondition;

import net.minecraft.resources.ResourceLocation;

/** A plain research entry. */
public class ResearchItem implements IResearchItem {

    private final ResourceLocation id;
    private final String name;
    private final KnowledgeType type;
    private final int requiredLevel;
    private final int pointsCost;
    private IUnlockCondition[] conditions = new IUnlockCondition[0];

    public ResearchItem(ResourceLocation id, String name, KnowledgeType type, int requiredLevel, int pointsCost) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.requiredLevel = requiredLevel;
        this.pointsCost = pointsCost;
    }

    @Override
    public IResearchItem setUnlockConditions(IUnlockCondition... conditions) {
        this.conditions = conditions;
        return this;
    }

    @Override
    public IUnlockCondition[] getUnlockConditions() {
        return conditions;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getRequiredLevel() {
        return requiredLevel;
    }

    @Override
    public int getPointsCost() {
        return pointsCost;
    }

    @Override
    public KnowledgeType getType() {
        return type;
    }

    @Override
    public ResourceLocation getID() {
        return id;
    }
}
