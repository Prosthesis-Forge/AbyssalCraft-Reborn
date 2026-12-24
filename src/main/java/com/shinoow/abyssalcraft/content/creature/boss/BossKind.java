package com.shinoow.abyssalcraft.content.creature.boss;

/** The four bosses with a health bar: their ids, attributes and spawn egg colours. */
public enum BossKind {

    CHAGAROTH("chagaroth", 1000.0D, 15.0D, 0.0D, 16.0D, 0.0D, 1.0D, 2.0F, 4.8F, 0xE60000, 0xCC0000),
    JZAHAR("jzahar", 500.0D, 30.0D, 0.25D, 80.0D, 10.0D, 0.0D, 1.5F, 5.7F, 0x133133, 0x342122),
    SACTHOTH("shadowboss", 300.0D, 15.0D, 0.799D, 160.0D, 0.0D, 0.4D, 1.2F, 3.8F, 0x000000, 0xFFFFFF),
    DRAGON_BOSS("dragonboss", 400.0D, 10.0D, 0.3D, 32.0D, 0.0D, 1.0D, 24.0F, 12.0F, 0x476767, 0x768833);

    private final String id;
    private final double health;
    private final double attack;
    private final double speed;
    private final double followRange;
    private final double armor;
    private final double knockbackResistance;
    private final float width;
    private final float height;
    private final int eggPrimary;
    private final int eggSecondary;

    BossKind(String id, double health, double attack, double speed, double followRange, double armor,
             double knockbackResistance, float width, float height,
             int eggPrimary, int eggSecondary) {
        this.id = id;
        this.health = health;
        this.attack = attack;
        this.speed = speed;
        this.followRange = followRange;
        this.armor = armor;
        this.knockbackResistance = knockbackResistance;
        this.width = width;
        this.height = height;
        this.eggPrimary = eggPrimary;
        this.eggSecondary = eggSecondary;
    }

    public String id() { return id; }
    public double health() { return health; }
    public double attack() { return attack; }
    public double speed() { return speed; }
    public double followRange() { return followRange; }
    public double armor() { return armor; }
    public double knockbackResistance() { return knockbackResistance; }
    public float width() { return width; }
    public float height() { return height; }
    public int eggPrimary() { return eggPrimary; }
    public int eggSecondary() { return eggSecondary; }
}
