package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.misc.Implosion;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Predicate;

/** Checks the breaths and deaths of the bosses, and what J'zahar does to foes and rivals. */
public final class BossFixture extends StageFixture {

    private BossFixture(ServerLevel level) {
        super(level);
    }

    public static void run(ServerLevel level) {
        BossFixture fixture = new BossFixture(level);
        Predicate<LivingEntity> infected = victim -> MobEffectCompat.hasEffect(victim, ACEffects.DREAD_PLAGUE);
        Predicate<LivingEntity> blind = victim -> victim.hasEffect(MobEffects.BLINDNESS);
        fixture.clean(() -> fixture.breath(BossEntities.CHAGAROTH.get(), 5, infected));
        fixture.clean(() -> fixture.breath(BossEntities.DREADGUARD.get(), 3, infected));
        fixture.clean(() -> fixture.breath(BossEntities.SACTHOTH.get(), 3, blind));
        fixture.clean(() -> fixture.breath(CommonEntities.SHADOW_BEAST.get(), 3, blind));
        fixture.clean(fixture::gatekeeper);
        List.of(BossEntities.CHAGAROTH, BossEntities.SACTHOTH, BossEntities.DRAGON_BOSS, BossEntities.JZAHAR)
            .forEach(boss -> fixture.clean(() -> fixture.death(boss.get())));
        System.out.println("RR_BOSS_OK");
    }

    /** The breath follows the head, which turns towards a target that the body does not face. */
    private void breath(EntityType<? extends Mob> type, int distance, Predicate<LivingEntity> hit) {
        Mob owner = add(type, pos);
        owner.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0D);
        owner.setYRot(-30.0F);
        owner.setYHeadRot(-30.0F);
        owner.setYBodyRot(-30.0F);
        Mob victim = add(EntityType.COW, pos.east(distance));
        owner.setTarget(victim);
        ((Performer) owner).moves().start("attack.breath");
        for (int tick = 0; tick < 60 && !hit.test(victim); tick++) tick(owner, 1);
        require(hit.test(victim), "the breath of a " + EntityType.getKey(type) + " misses: it looks from " + owner.getEyePosition()
            + " towards " + owner.getViewVector(1.0F) + " and leaves " + victim.getHealth() + " health to a cow at " + victim.position());
    }

    private void gatekeeper() {
        ConfigSwitch noHoles = new ConfigSwitch(ACConfig.no_black_holes, value -> ACConfig.no_black_holes = value);
        try (noHoles) {
            noHoles.set(true);
            Mob elder = add(BossEntities.JZAHAR.get(), pos);
            Mob younger = add(BossEntities.JZAHAR.get(), pos.east(8));
            Mob shadow = add(BossEntities.SACTHOTH.get(), pos.west(8));
            Mob cow = add(EntityType.COW, pos.south(8));
            cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
            cow.setHealth(1000.0F);
            tick(elder, 20);
            require(!elder.isRemoved() && younger.isRemoved() && shadow.isRemoved() && !cow.isRemoved(),
                "J'zahar banishes the wrong creatures");
            // He casts his spells from the second phase on.
            elder.setHealth(elder.getMaxHealth() * 0.6F);
            elder.setTarget(cow);
            for (int tick = 0; tick < 1000 && (cow.getHealth() == 1000.0F || !isImploding()); tick++) tick(elder, 1);
            require(cow.getHealth() < 1000.0F, "J'zahar never shouts");
            require(isImploding(), "J'zahar conjures no implosion");
        }
    }

    private boolean isImploding() {
        return !level.getEntitiesOfClass(Implosion.class, new AABB(pos).inflate(32.0D)).isEmpty();
    }

    /** A boss dies slowly, and leaves its loot at the end. */
    private void death(EntityType<? extends Mob> type) {
        Mob boss = add(type, pos);
        boss.setHealth(0.0F);
        tick(boss, 1000);
        require(boss.isRemoved(), "a dying " + EntityType.getKey(type) + " remains");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_BOSS_FAIL " + message);
    }
}
