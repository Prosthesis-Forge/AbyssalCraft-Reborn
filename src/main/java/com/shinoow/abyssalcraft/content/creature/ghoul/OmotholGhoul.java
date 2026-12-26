package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Omothol ghoul: large, fireproof, immune to poison, slows and blinds its victims. The other ghouls follow its howl, and it
 * throws whoever it gets hold of.
 */
public class OmotholGhoul extends AbstractGhoul {

    private static final String THROW = "attack.throw";
    private static final double GRASP = 3.0D;
    /** Whoever is wider cannot be lifted. */
    private static final float WIDEST = 1.5F;
    /** So much damage loosens its grip, or keeps it from grabbing at all. */
    private static final float LOOSENING = 10.0F;
    /** For so long its howl drives the ghouls on. */
    private static final int FRENZY = 200;

    private final Grip grip = new Grip(this, this::hand);

    public OmotholGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.grab").lasts(18, 2, 14).cooldown(180).reach(GRASP).turning(12.0F, 0.0F).weight(8)
            .breaksAt(LOOSENING, () -> Blows.sound(this, "entity.hoglin.retreat", 1.2F, 0.5F))
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.ravager.ambient", 1.4F, 0.7F);
            })
            .hits(this::grab);
        moves().add(THROW).lasts(24, 2, 12).onCommand()
            .windingUp(tick -> {
                if (tick == 9) Blows.sound(this, "entity.ravager.roar", 1.0F, 0.8F);
                if (grip.victim() == null) moves().stop();
            })
            .hits(this::hurl)
            .onEnd(grip::release);
        howl().cooldown(500).reach(4.0D, 24.0D).weight(10).when(target -> hasFollowers());
    }

    private void grab() {
        Blows.sound(this, "entity.player.attack.sweep", 1.0F, 0.5F);
        LivingEntity target = getTarget();
        if (!Blows.strikeTarget(this, GRASP + 0.5D, 0.4F) || !target.isAlive() || target.getBbWidth() > WIDEST) return;
        grip.seize(target, 40, LOOSENING);
        moves().start(THROW);
    }

    private void hurl() {
        LivingEntity victim = grip.victim();
        grip.release();
        if (victim == null) return;
        Blows.sound(this, "entity.ravager.attack", 1.2F, 0.6F);
        Blows.strike(this, victim, 0.6F);
        Body.knock(victim, position().subtract(Body.facing(this).scale(3.0D)), 1.2D, 0.55D);
    }

    /** Where the feet of its victim are: before the face, and behind the shoulder when it is about to throw. */
    private Vec3 hand() {
        float time = moves().is(THROW) ? moves().time(0.0F) : 0.0F;
        float lifted = Mth.clamp(time / 6.0F, 0.0F, 1.0F);
        float back = Mth.clamp((time - 15.0F) / 6.0F, 0.0F, 1.0F);
        Vec3 facing = Body.facing(this);
        Vec3 right = new Vec3(-facing.z, 0.0D, facing.x);
        return position().add(facing.scale(Mth.lerp(back, 1.9F, 0.1F))).add(right.scale(Mth.lerp(back, 0.35F, 1.4F))).add(0.0D, 0.3D + lifted * 1.0D, 0.0D);
    }

    private boolean hasFollowers() {
        return tickCount % 20 < 2 && level().getEntitiesOfClass(AbstractGhoul.class, getBoundingBox().inflate(EARSHOT)).size() > 1;
    }

    @Override
    protected void howled() {
        rally(getTarget(), FRENZY);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        grip.tick();
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt) grip.hurt(amount);
        return hurt;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public void afterBlow(Entity target) {
        if (!(target instanceof LivingEntity living)) return;
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
        living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20));
        living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(60.0D, 15.0D)
            .add(Attributes.FOLLOW_RANGE, 64.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }
}
