package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.behavior.Acid;
import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.platform.world.ItemParticleCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Swells up until its skin shines, spits what burns in it over everything before it, and has to fill itself again. A
 * good blow while it swells bursts the bag.
 */
public final class DemonPig extends DemonAnimal {

    private static final String SPEW = "attack.spew";
    private static final String BURST = "misc.burst";
    private static final int SWELL = 22;
    private static final int SPIT = 16;
    private static final double REACH = 5.5D;
    /** How wide it spits, in degrees. */
    private static final double FAN = 50.0D;
    private static final float THIN_SKIN = 5.0F;
    private static final double BURST_RADIUS = 1.5D;
    private static final int CORROSION = 2;
    private static final int COLOR = 0xB184FF;

    /** Signs on the ground, a small one close by and a larger one farther away. */
    private Omen near;
    private Omen far;

    public DemonPig(EntityType<? extends Monster> type, Level level) {
        super(type, level, AnimalKind.PIG, 56);
        moves().add("attack.bite").lasts(8, 2, 10).reach(0.9D).turning(20.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.hoglin.attack", 0.7F, 0.8F);
                Blows.strikeTarget(this, 1.6D, 1.0F);
            });
        moves().add(SPEW).lasts(SWELL, SPIT, 28).cooldown(120).reach(1.0D, 5.0D).turning(12.0F, 2.0F)
            .breaksAt(THIN_SKIN, this::burst)
            .windingUp(this::swell).acting(this::spit)
            .onEnd(() -> {
                if (near != null) near.discard();
                if (far != null) far.discard();
            });
        moves().add(BURST).lasts(0, 0, 44).onCommand();
    }

    private void swell(int tick) {
        if (tick == 0) Blows.sound(this, "entity.puffer_fish.blow_up", 1.2F, 0.5F);
        if (tick % 7 == 5) Blows.sound(this, "entity.hoglin.ambient", 0.7F, 0.5F + tick * 0.03F);
        if (tick == SWELL - 12 && level() instanceof ServerLevel server) {
            near = Omen.mark(server, Reach.before(this, 1.8D), 0.8D, 12, COLOR);
            far = Omen.mark(server, Reach.before(this, 4.2D), 1.7D, 12, COLOR);
        } else if (tick > SWELL - 12) {
            near.setPos(Reach.before(this, 1.8D));
            far.setPos(Reach.before(this, 4.2D));
        }
    }

    private void spit(int tick) {
        if (tick == 0) Blows.sound(this, "entity.llama.spit", 1.5F, 0.4F);
        if (tick % 4 == 0) Blows.sound(this, "entity.puffer_fish.blow_out", 0.9F, 0.6F);
        // A victim is safe from the next blow for half a second.
        if (tick == 1 || tick == 12) scald(Reach.ahead(this, REACH, FAN), 0.75F);
    }

    private void burst() {
        Blows.sound(this, "entity.slime.squish", 1.5F, 0.4F);
        Blows.sound(this, "entity.hoglin.converted_to_zombified", 0.8F, 0.7F);
        Blows.shards(this, "minecraft:amethyst_block", position().add(0.0D, 0.5D, 0.0D), 50, 0.4D);
        scald(Reach.around(this, BURST_RADIUS), 0.5F);
        moves().start(BURST);
    }

    private void scald(List<LivingEntity> victims, float share) {
        DamageSource source = ACDamageTypes.source(this, ACDamageTypes.ACID);
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * share;
        for (LivingEntity victim : victims) {
            if (hasLineOfSight(victim)) Acid.burn(victim, source, damage, CORROSION);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() || !moves().is(SPEW) || moves().phase() != Moves.Phase.ACTING) return;
        Breath.blow(this, 0.4D, ParticleTypes.SPIT, 3, 0.12D, 0.3D, 0.6D);
        Breath.blow(this, 0.4D, ItemParticleCompat.crumbs(new ItemStack(Items.AMETHYST_SHARD)), 8, 0.14D, 0.35D, 0.7D);
    }

    /** It digs, and swallows what it finds with difficulty. */
    @Override
    protected void showHabit(int tick) {
        if (tick >= 10 && tick <= 28 && tick % 6 == 0) {
            Blows.sound(this, "block.rooted_dirt.break", 0.5F, 0.7F);
            Blows.crumbs(this, Reach.before(this, 0.9D), 5);
        } else if (tick == 46) {
            Blows.sound(this, "entity.player.burp", 0.6F, 0.4F);
        }
    }
}
