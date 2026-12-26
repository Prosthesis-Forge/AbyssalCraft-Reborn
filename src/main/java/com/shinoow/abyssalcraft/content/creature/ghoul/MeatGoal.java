package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.ItemParticleCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.EnumSet;

/** Meat on the ground makes a ghoul forget its prey: it goes there and eats, unless somebody has just hurt it. */
public final class MeatGoal extends Goal {

    private static final double SCENT = 10.0D;
    private static final double SPEED = 1.2D;
    /** From how far it reaches the meat. */
    private static final double ARM = 1.8D;
    private static final int LONGEST_WAY = 120;
    /** For so long it is full after a meal. */
    private static final int FULL = 300;
    /** The ticks of its meal between two bites. */
    private static final int BITE = 11;
    /** What smells like a meal to it. */
    public static final String MEALS = "ghoul_food";
    private static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, ACRef.id(MEALS));

    private final AbstractGhoul ghoul;
    private ItemEntity meat;
    private int ticks;
    private int hungryAt;

    MeatGoal(AbstractGhoul ghoul) {
        this.ghoul = ghoul;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if ((ghoul.tickCount + ghoul.getId()) % 20 > 1 || ghoul.tickCount < hungryAt || ghoul.isAngry() || ghoul.moves().current() != null) return false;
        meat = ghoul.level().getEntitiesOfClass(ItemEntity.class, ghoul.getBoundingBox().inflate(SCENT), entity -> entity.isAlive() && entity.getItem().is(FOOD)).stream()
            .filter(ghoul::hasLineOfSight).min(Comparator.comparingDouble(ghoul::distanceToSqr)).orElse(null);
        return meat != null && ghoul.getNavigation().moveTo(meat, SPEED);
    }

    @Override
    public void start() {
        ticks = 0;
        ghoul.setTarget(null);
        ghoul.targetSelector.setControlFlag(Flag.TARGET, false);
        Blows.sound(ghoul, "entity.husk.ambient", 0.8F, 1.5F);
    }

    @Override
    public boolean canContinueToUse() {
        if (ghoul.isAngry()) return false;
        return ghoul.moves().is(AbstractGhoul.EAT) || ghoul.moves().current() == null && ticks < LONGEST_WAY && meat.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        ticks++;
        if (ghoul.moves().is(AbstractGhoul.EAT)) {
            eat(Math.round(ghoul.moves().time(0.0F)));
        } else if (ghoul.distanceToSqr(meat) < ARM * ARM) {
            ghoul.getNavigation().stop();
            ghoul.moves().start(AbstractGhoul.EAT);
            // After the meal the goal is over.
            ticks = LONGEST_WAY;
        } else if (ticks % 10 == 0) {
            ghoul.getNavigation().moveTo(meat, SPEED);
        }
    }

    private void eat(int time) {
        if (!meat.isAlive()) {
            ghoul.moves().stop();
            return;
        }
        Body.turn(ghoul, meat, 20.0F);
        if (time < BITE || time > 72 || time % BITE != 3) return;
        ItemStack stack = meat.getItem();
        Blows.cloud(ghoul, ItemParticleCompat.crumbs(stack.copy()), meat.position().add(0.0D, 0.3D, 0.0D), 8, 0.1D, 0.06D);
        Blows.sound(ghoul, "entity.generic.eat", 0.8F, 0.7F);
        ghoul.heal(1.0F);
        // Every second bite is the last one of a piece.
        if (time / BITE % 2 == 1) return;
        ItemStack rest = stack.copy();
        rest.shrink(1);
        if (rest.isEmpty()) meat.discard();
        else meat.setItem(rest);
    }

    @Override
    public void stop() {
        hungryAt = ghoul.tickCount + FULL;
        ghoul.targetSelector.setControlFlag(Flag.TARGET, true);
        if (!ghoul.isAlive()) return;
        if (ghoul.moves().is(AbstractGhoul.EAT)) ghoul.moves().stop();
        LivingEntity enemy = ghoul.getLastHurtByMob();
        if (ghoul.isAngry() && enemy != null && ghoul.canAttack(enemy)) ghoul.setTarget(enemy);
    }
}
