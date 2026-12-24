package com.shinoow.abyssalcraft.content.spell;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.core.world.Sight;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What a spell costs and does.
 *
 * @param book the lowest tier of the Necronomicon that can write it
 * @param scroll the worst scroll that can carry it
 * @param charged whether the scroll must be held for a while, which uses it up
 * @param reagents what writes it, in any order
 * @param option the setting that allows it
 */
public record Spell(String id, int book, int energy, ScrollType scroll, Target target, boolean charged,
                    List<Requirement> reagents, Supplier<Boolean> option, Effect effect) {

    public static final int REAGENTS = 5;
    private static final double RANGE = 16.0D;
    private static final double FLAMES_PER_BLOCK = 15.0D;

    public enum Target {
        ENTITY,
        ENTITY_OR_SELF,
        BLOCK,
        SELF
    }

    /** What a spell does. */
    @FunctionalInterface
    interface Effect {
        /** Returns false without a change where the spell has no use. */
        boolean cast(SpellCast cast);
    }

    public String translationKey() {
        return "ac.spell." + id;
    }

    public boolean isEnabled() {
        return option.get();
    }

    /** Which of the stacks writes each reagent, or null if they do not write this spell. Empty stacks do not count. */
    List<Integer> match(List<ItemStack> stacks) {
        if (stacks.stream().filter(stack -> !stack.isEmpty()).count() != reagents.size()) return null;
        List<Integer> used = new ArrayList<>();
        for (Requirement reagent : reagents) {
            int slot = 0;
            while (slot < stacks.size() && (used.contains(slot) || !reagent.matches(stacks.get(slot)))) slot++;
            if (slot == stacks.size()) return null;
            used.add(slot);
        }
        return used;
    }

    /** Casts the spell and takes its energy from an item the caster holds. Returns false if nothing came of it. */
    boolean cast(ServerPlayer caster, ScrollType quality) {
        if (!isEnabled() || !quality.carries(scroll)) return false;
        ItemStack source = source(caster);
        if (energy > 0 && source.isEmpty() || !aim(caster, quality)) return false;
        if (source.getItem() instanceof IEnergyContainerItem container) container.consumeEnergy(source, energy);
        return true;
    }

    private ItemStack source(ServerPlayer caster) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = caster.getItemInHand(hand);
            if (held.getItem() instanceof IEnergyContainerItem container && container.getContainedEnergy(held) >= energy) return held;
        }
        return ItemStack.EMPTY;
    }

    private boolean aim(ServerPlayer caster, ScrollType quality) {
        if (target == Target.BLOCK) {
            return caster.pick(RANGE, 1.0F, true) instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && caster.serverLevel().mayInteract(caster, hit.getBlockPos())
                && effect.cast(new SpellCast(caster, quality, caster, hit));
        }
        LivingEntity seen = target == Target.SELF ? null : Sight.creature(caster, RANGE);
        if (seen != null) {
            Vec3 place = seen.getEyePosition();
            if (effect.cast(new SpellCast(caster, quality, seen, null))) {
                flames(caster, place);
                return true;
            }
        }
        return target != Target.ENTITY && effect.cast(new SpellCast(caster, quality, caster, null));
    }

    private static void flames(ServerPlayer caster, Vec3 place) {
        Vec3 start = caster.getEyePosition();
        Vec3 way = place.subtract(start);
        int flames = Math.max(1, (int) (way.length() * FLAMES_PER_BLOCK));
        for (int flame = 0; flame < flames; flame++) {
            Vec3 point = start.add(way.scale(flame / (double) flames));
            caster.serverLevel().sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
    }
}
