package com.shinoow.abyssalcraft.core.knowledge;

/** The kinds of things a player learns for the Necronomicon by meeting, visiting or owning them. */
public enum KnowledgeTopic {
    BIOME("biomeTriggers"),
    ENTITY("entityTriggers"),
    DIMENSION("dimensionTriggers"),
    ARTIFACT("artifactTriggers"),
    PAGE("pageTriggers"),
    WHISPER("whisperTriggers"),
    MISC("miscTriggers"),
    ADVANCEMENT("advancementTriggers"),
    RESEARCH("completedResearches");

    final String key;

    KnowledgeTopic(String key) {
        this.key = key;
    }
}
