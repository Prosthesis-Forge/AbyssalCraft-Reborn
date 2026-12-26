package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.misc.BlackHole;
import com.shinoow.abyssalcraft.content.creature.misc.Implosion;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.Quake;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The four spells of J'zahar. He casts them one after the other, always in the same order, and leaves out those that he
 * has cast too lately. Each has words of its own, a pose, and signs on the ground where it is going to strike.
 */
final class JzaharSpells {

    private enum Spell {

        SHOUT("shout", "Uftoin...", 300),
        EARTHQUAKE("earthquake", "Shugnah throd!", 360),
        IMPLOSION("implosion", "Nilgh'ri mtli!", 600),
        BLACK_HOLE("black_hole", "Ph'nilgh'ri n'ghft!", 1000);

        private static final Spell[] ALL = values();

        /** The name of its sound, of its move, and of its cooldown in the saved data. */
        private final String id;
        private final String chant;
        private final int cooldown;

        Spell(String id, String chant, int cooldown) {
            this.id = id;
            this.chant = chant;
            this.cooldown = cooldown;
        }

        private String move() {
            return "attack." + id;
        }
    }

    /** A part of the area of the shout: so many blocks ahead, with such a radius. The closest part comes first. */
    private record Zone(double ahead, double radius, float damage) {}

    private static final List<Zone> SHOUTED_AT =
        List.of(new Zone(3.5D, 2.2D, 16.0F), new Zone(8.5D, 3.8D, 12.0F), new Zone(15.5D, 5.5D, 8.0F));
    private static final double SHOUT_HEIGHT = 5.0D;
    /** The tick of the chant after which he no longer turns, and how long he shouts later. */
    private static final int LOCKED = 28;
    private static final int SHOUTING = 36;

    private static final int STAMPING = 34;
    /** The ticks between two of his three steps, each of which sends out a ring. */
    private static final int STEP = 11;
    private static final float QUAKE = 0.35F;

    private static final int CHANTING = 50;
    private static final int MARKED = 4;
    /** The sign of the implosion follows its victim until this tick of the chant. */
    private static final int SETTLED = 16;
    /** So much damage during the chant breaks one of the two great spells. */
    private static final float BREAKING = 22.0F;
    private static final double HOLE_AWAY = 7.0D;
    private static final double HOLE_SIGN = BlackHole.MOUTH + 0.6D;

    /** The pause between two spells. */
    private static final int PAUSE = 60;
    /** A spell that is due comes before almost everything else. */
    private static final int WEIGHT = 40;

    private final JzaharBoss master;
    private final Omens omens;
    private final int[] cooldowns = new int[Spell.ALL.length];
    private int pause;
    /** The place of the spell in the list whose turn it is. */
    private int next;
    /** Where the great spell that he chants is going to appear. */
    private Vec3 place = Vec3.ZERO;

    JzaharSpells(JzaharBoss master, Omens omens) {
        this.master = master;
        this.omens = omens;
        spell(Spell.SHOUT).lasts(SHOUTING, 6, 30).reach(0.0D, 16.0D).turning(0.0F, 0.0F)
            .windingUp(this::breatheIn).hits(this::shout).onEnd(this::end);
        spell(Spell.EARTHQUAKE).lasts(STAMPING, STEP * 2 + 2, 30).reach(0.0D, 14.0D)
            .windingUp(tick -> {
                if (tick == MARKED) omens.add(master.position(), 3.0D, STAMPING - MARKED);
            })
            .acting(tick -> {
                if (tick % STEP == 0) stamp();
            })
            .onEnd(this::end);
        spell(Spell.IMPLOSION).lasts(CHANTING, 10, 40).reach(0.0D, 20.0D).breaksAt(BREAKING, master::stagger)
            .windingUp(this::markImplosion)
            .hits(() -> conjure(MobSpawnCompat.create(MiscEntities.IMPLOSION.get(), master.level()).setOwner(master), 1.0D))
            .onEnd(this::end);
        spell(Spell.BLACK_HOLE).lasts(CHANTING, 10, 40).reach(0.0D, 20.0D).harmless().breaksAt(BREAKING, master::stagger)
            .windingUp(this::markHole)
            .hits(() -> conjure(MobSpawnCompat.create(MiscEntities.BLACK_HOLE.get(), master.level()).setOwner(master), 0.8D))
            .onEnd(this::end);
    }

    private Move spell(Spell spell) {
        return master.moves().add(spell.move()).weight(WEIGHT).turning(10.0F, 0.0F)
            .when(target -> master.phase() > 1 && master.isRested() && isDue(spell)
                && (spell != Spell.EARTHQUAKE || !master.isSweeping()))
            .onStart(() -> begin(spell));
    }

    /** @param step how much of the cooldowns passes in this tick */
    void tick(int step) {
        for (int spell = 0; spell < cooldowns.length; spell++) cooldowns[spell] = Math.max(0, cooldowns[spell] - step);
        pause = Math.max(0, pause - step);
    }

    private boolean isDue(Spell spell) {
        if (pause > 0) return false;
        for (int turn = 0; turn < Spell.ALL.length; turn++) {
            Spell candidate = Spell.ALL[(next + turn) % Spell.ALL.length];
            if (cooldowns[candidate.ordinal()] > 0 || candidate == Spell.BLACK_HOLE && ACConfig.no_black_holes.get()) continue;
            return candidate == spell;
        }
        return false;
    }

    private void begin(Spell spell) {
        cooldowns[spell.ordinal()] = spell.cooldown;
        next = (spell.ordinal() + 1) % Spell.ALL.length;
        master.playSound(ModSounds.event("jzahar." + spell.id), 5.0F, 1.0F);
        master.say(Component.literal(spell.chant));
    }

    private void end() {
        omens.discard();
        pause = PAUSE;
        master.tire();
    }

    /** Whether he chants one of the two great spells, which can be broken. */
    boolean isChanting() {
        Moves moves = master.moves();
        return (moves.is(Spell.IMPLOSION.move()) || moves.is(Spell.BLACK_HOLE.move())) && moves.phase() == Moves.Phase.WINDING_UP;
    }

    boolean isStamping() {
        return master.moves().is(Spell.EARTHQUAKE.move());
    }

    // The shout

    private void breatheIn(int tick) {
        if (tick == MARKED) SHOUTED_AT.forEach(zone -> omens.add(before(zone), zone.radius, SHOUTING - MARKED));
        if (tick > LOCKED) return;
        master.aim(10.0F);
        for (int zone = 0; tick > MARKED && zone < SHOUTED_AT.size(); zone++) omens.move(zone, before(SHOUTED_AT.get(zone)));
    }

    private Vec3 before(Zone zone) {
        return Reach.before(master, zone.ahead);
    }

    /** It hurts and throws back everybody whom he sees in one of the marked areas, the more the closer they are. */
    private void shout() {
        master.playSound(ModSounds.event("jzahar.blast"), 5.0F, 1.0F);
        master.say(Component.literal("...mglagln!"));
        master.level().broadcastEntityEvent(master, Breath.EVENT);
        Vec3 way = Body.facing(master);
        Set<Entity> struck = new HashSet<>();
        for (Zone zone : SHOUTED_AT) {
            Vec3 middle = before(zone);
            AABB area = new AABB(middle, middle).inflate(zone.radius, SHOUT_HEIGHT, zone.radius);
            for (Entity victim : master.level().getEntities(master, area, JzaharSpells::isStranger)) {
                double beside = victim.position().subtract(middle).horizontalDistance() - victim.getBbWidth() * 0.5D;
                if (beside > zone.radius || !master.hasLineOfSight(victim) || !struck.add(victim)) continue;
                double force = zone.damage * 0.12D;
                EntityCompat.push(victim, way.x * force, 0.35D, way.z * force);
                victim.hurt(master.damageSources().flyIntoWall(), zone.damage * JzaharBoss.strength());
            }
        }
    }

    private static boolean isStranger(Entity entity) {
        return !entity.isSpectator() && !(entity instanceof Projectile)
            && !(entity instanceof LivingEntity living && CreatureKinds.isEldritch(living));
    }

    // The earthquake

    private void stamp() {
        Blows.sound(master, "entity.generic.explode", 2.0F, 0.6F);
        Blows.crack(master, master.position(), 1.8D);
        Quake.begin(master, master.position(), QUAKE * JzaharBoss.strength());
    }

    // The great spells

    private void markImplosion(int tick) {
        LivingEntity target = master.getTarget();
        if (tick < MARKED || tick > SETTLED || target == null && tick > MARKED) return;
        place = Reach.onGround(master.level(), target == null ? Reach.before(master, HOLE_AWAY) : target.position());
        if (tick == MARKED) omens.add(place, Implosion.BURST, CHANTING - MARKED + Implosion.PULLING);
        else omens.move(0, place);
    }

    private void markHole(int tick) {
        if (tick != MARKED) return;
        place = placeForHole(master.getTarget());
        omens.add(place, HOLE_SIGN, CHANTING - MARKED + BlackHole.GROWING);
    }

    /** A free place at some distance from the target, which can see it. */
    private Vec3 placeForHole(@Nullable LivingEntity target) {
        if (target == null) return Reach.before(master, HOLE_AWAY);
        double start = master.getRandom().nextDouble() * Mth.TWO_PI;
        for (int turn = 0; turn < 8; turn++) {
            double angle = start + turn * Mth.HALF_PI / 2.0D;
            Vec3 spot = Reach.onGround(master.level(),
                target.position().add(Math.cos(angle) * HOLE_AWAY, 0.0D, Math.sin(angle) * HOLE_AWAY));
            Vec3 middle = spot.add(0.0D, 1.8D, 0.0D);
            if (master.level().noCollision(AABB.ofSize(middle, 2.0D, 2.0D, 2.0D)) && sees(target, middle)) return spot;
        }
        return Reach.onGround(master.level(), target.position().add(master.position()).scale(0.5D));
    }

    private boolean sees(LivingEntity target, Vec3 spot) {
        return master.level().clip(new ClipContext(target.getEyePosition(), spot, ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, target)).getType() == HitResult.Type.MISS;
    }

    /** Lets the spell appear over its sign, which stays there from now on. */
    private void conjure(Entity thing, double above) {
        omens.leave();
        thing.setPos(place.add(0.0D, above, 0.0D));
        master.level().levelEvent(null, 3000, thing.blockPosition(), 0);
        master.level().addFreshEntity(thing);
    }

    void save(DataWriter out) {
        for (Spell spell : Spell.ALL) out.putInt(spell.id, cooldowns[spell.ordinal()]);
        out.putInt("Pause", pause);
        out.putInt("NextSpell", next);
    }

    void load(DataReader in) {
        for (Spell spell : Spell.ALL) cooldowns[spell.ordinal()] = in.getInt(spell.id);
        pause = in.getInt("Pause");
        next = Math.floorMod(in.getInt("NextSpell"), Spell.ALL.length);
    }
}
