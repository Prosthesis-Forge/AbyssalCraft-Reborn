package com.shinoow.abyssalcraft.content.creature.shoggoth;

/** The three sizes of shoggoths. */
public enum ShoggothSize {

    LESSER("lesser_shoggoth", 25.0D, 6.0D, 0.9F, 1.3F, 4,
        new Part(0.8F, 0.6F, 0.25D, 0.75D), new Part(0.9F, 1.1F, -0.35D, 0.0D)),
    NORMAL("shoggoth", 50.0D, 8.0D, 1.2F, 1.8F, 8,
        new Part(1.1F, 0.6F, 0.5D, 1.2D), new Part(1.2F, 1.4F, -0.5D, 0.0D)),
    GREATER("greater_shoggoth", 100.0D, 10.0D, 1.8F, 2.6F, 12,
        new Part(1.6F, 1.2F, 0.5D, 1.5D), new Part(1.8F, 2.2F, -0.7D, 0.0D));

    final String id;
    final double health;
    final double damage;
    final float width;
    final float height;
    /** How much its spray of acid wears off armor. */
    final int corrosion;
    final Part head;
    final Part body;

    ShoggothSize(String id, double health, double damage, float width, float height, int corrosion, Part head, Part body) {
        this.id = id;
        this.health = health;
        this.damage = damage;
        this.width = width;
        this.height = height;
        this.corrosion = corrosion;
        this.head = head;
        this.body = body;
    }

    /** A part of the body that can be hit, and where it is, seen from the middle of the feet. */
    record Part(float width, float height, double forward, double up) {}
}
