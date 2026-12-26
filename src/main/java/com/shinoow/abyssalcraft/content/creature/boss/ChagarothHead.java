package com.shinoow.abyssalcraft.content.creature.boss;

/** The heads of Cha'garoth. Each has a task of its own, which nobody does while it hangs down broken. */
public enum ChagarothHead {

    /** Spits slugs. */
    RIGHT("right", 80.0F, 1.3F, 1.1F),
    /** Calls for servants. */
    LEFT("left", 80.0F, 1.3F, 1.2F),
    /** Bites, breathes the plague and throws the dreaded charge. */
    MIDDLE("middle", 110.0F, 1.5F, 1.4F);

    private final String id;
    /** The damage that breaks it. */
    final float strength;
    final float width;
    final float height;

    ChagarothHead(String id, float strength, float width, float height) {
        this.id = id;
        this.strength = strength;
        this.width = width;
        this.height = height;
    }

    /** What its bones, animations and part of the body are called by. */
    public String id() {
        return id;
    }

    int bit() {
        return 1 << ordinal();
    }
}
