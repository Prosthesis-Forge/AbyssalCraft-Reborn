package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The giant among the shadows, on six legs like stilts. Its breath is a ball of darkness that rolls over the ground. */
public final class ShadowBeast extends ShadowMob {

    public static final String BREATH = "attack.breath";
    /** The ball leaves the mouth at the end of the winding up, so far from the middle of the beast. */
    private static final double MOUTH = 1.6D;
    private static final double ROLLS = 10.0D;
    private static final int ROLLING = 30;
    private static final double BALL = 1.0D;
    /** The highest step that the ball rolls up. */
    private static final double STEP = 1.1D;
    /** The tick of the winding up from which on the way of the ball is certain. */
    private static final int AIMED = 8;
    private static final int GATHERING = 24;
    /** How long somebody is blind whom the ball has touched, and somebody who holds a light. */
    private static final int BLIND = 60;
    private static final int BLIND_WITH_LIGHT = 30;
    private static final int DARKNESS = 0x5B3FA8;

    private final List<Omen> omens = new ArrayList<>();
    private final Set<LivingEntity> touched = new HashSet<>();

    public ShadowBeast(EntityType<? extends Monster> type, Level level) {
        super(type, level, 26);
        moves().add("attack.claw").lasts(16, 3, 15).reach(2.0D).turning(14.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(this, "entity.ravager.ambient", 1.0F, 0.5F);
                if (tick == 10) Blows.sound(this, "entity.phantom.flap", 1.2F, 0.5F);
            })
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.strong", 1.2F, 0.5F);
                Blows.crumbs(this, Reach.before(this, 2.0D), 20);
                for (LivingEntity victim : Reach.ahead(this, 2.4D, 90.0D)) {
                    if (Blows.strike(this, victim, strength(1.2F))) Body.knock(victim, position(), 0.7D, 0.25D);
                }
            });
        moves().add(BREATH).lasts(GATHERING, ROLLING, 14).cooldown(180).reach(2.0D, 9.0D).weight(15).turning(0.0F, 0.0F)
            .onStart(() -> {
                touched.clear();
                Blows.sound(this, "entity.warden.sonic_charge", 1.5F, 0.6F);
            })
            .windingUp(this::gather)
            .acting(this::roll)
            .onEnd(this::forgetOmens);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(60.0D, 10.0D, 0.25D).add(Attributes.FOLLOW_RANGE, 42.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    private void gather(int tick) {
        if (tick < AIMED && getTarget() != null) Body.turn(this, getTarget(), 25.0F);
        if (tick == AIMED && level() instanceof ServerLevel level) {
            for (double way = 1.0D; way <= ROLLS; way += BALL * 2.0D) {
                int arrives = (int) (way / ROLLS * ROLLING);
                Vec3 place = ball(arrives);
                if (place == null) break;
                omens.add(Omen.mark(level, place, BALL, GATHERING - AIMED + arrives, DARKNESS));
            }
        }
        if (tick > AIMED) {
            Vec3 mouth = position().add(Body.facing(this).scale(MOUTH)).add(0.0D, 2.0D, 0.0D);
            Blows.cloud(this, ParticleTypes.REVERSE_PORTAL, mouth, 6, 0.5D, 0.05D);
        }
    }

    private void roll(int tick) {
        if (tick == 0) Blows.sound(this, "entity.warden.sonic_boom", 1.0F, 0.5F);
        Vec3 place = ball(tick);
        if (place == null) return;
        if (ball(tick + 1.0F) == null) {
            Blows.cloud(this, ParticleTypes.SQUID_INK, place.add(0.0D, 0.6D, 0.0D), 40, 0.4D, 0.12D);
            Blows.sound(this, "entity.warden.attack_impact", 1.0F, 0.5F);
        }
        Blows.cloud(this, ParticleTypes.LARGE_SMOKE, place.add(0.0D, 0.4D, 0.0D), 5, 0.4D, 0.02D);
        for (LivingEntity victim : Reach.near(this, place, BALL)) {
            if (touched.add(victim)) darken(victim);
        }
    }

    private void darken(LivingEntity victim) {
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * strength(0.7F);
        if (!DamageCompat.hurt(victim, ACDamageTypes.source(this, ACDamageTypes.SHADOW), damage)) return;
        victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, holdsLight(victim) ? BLIND_WITH_LIGHT : BLIND));
    }

    private static boolean holdsLight(LivingEntity victim) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (victim.getItemInHand(hand).getItem() instanceof BlockItem item
                && item.getBlock().defaultBlockState().getLightEmission() > 0) return true;
        }
        return false;
    }

    /**
     * Where the ball lies on the ground so many ticks after it has left the mouth, or null when it has burst: at the end of
     * its way, or at a wall.
     */
    @Nullable
    public Vec3 ball(float ticks) {
        if (ticks > ROLLING) return null;
        double way = ticks / ROLLING * ROLLS;
        Vec3 place = Reach.onGround(level(), position());
        for (double passed = 0.0D; ; passed = Math.min(passed + 1.0D, way)) {
            Vec3 next = position().add(Body.facing(this).scale(MOUTH + passed));
            next = Reach.onGround(level(), new Vec3(next.x, place.y, next.z));
            if (next.y > place.y + STEP) return null;
            place = next;
            if (passed >= way) return place;
        }
    }

    /** The ticks since the ball has left the mouth, or a number below 0. */
    public float rolling(float partialTick) {
        return moves().is(BREATH) ? moves().time(partialTick) - GATHERING : -1.0F;
    }

    private void forgetOmens() {
        omens.forEach(Omen::discard);
        omens.clear();
    }

    @Override
    protected double rises() {
        return 5.0D;
    }

    @Override
    protected float piercingDamage() {
        return 3.0F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.55F;
    }
}
