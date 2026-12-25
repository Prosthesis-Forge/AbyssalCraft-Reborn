package com.shinoow.abyssalcraft.content.spell;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.misc.CompassTentacle;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.entity.CreatureTraits;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.TamableCompat;
import com.shinoow.abyssalcraft.platform.player.PlayerRespawnCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** What the spells do. Each returns false without a change where it has no use. */
final class SpellEffects {

    private SpellEffects() {}

    private record Stone(Supplier<Block> stone, Supplier<Block> cobblestone) {}

    private static final List<Stone> STONES = List.of(
        new Stone(() -> Blocks.STONE, () -> Blocks.COBBLESTONE),
        new Stone(BaseBlocks.DARKSTONE, BaseBlocks.DARKSTONE_COBBLESTONE),
        new Stone(BaseBlocks.ABYSSAL_STONE, BaseBlocks.ABYSSAL_COBBLESTONE),
        new Stone(BaseBlocks.CORALIUM_STONE, BaseBlocks.CORALIUM_COBBLESTONE),
        new Stone(BaseBlocks.DREADSTONE, BaseBlocks.DREADSTONE_COBBLESTONE),
        new Stone(BaseBlocks.ELYSIAN_STONE, BaseBlocks.ELYSIAN_COBBLESTONE));

    private static final List<EquipmentSlot> ARMOR =
        List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private static final double BANISHED = 50.0D;

    static boolean lifeDrain(SpellCast cast) {
        float amount = 5.0F + 2.5F * cast.quality();
        if (!harm(cast, amount)) return false;
        cast.caster().heal(amount);
        return true;
    }

    static boolean grasp(SpellCast cast) {
        LivingEntity target = cast.target();
        target.setDeltaMovement(Vec3.ZERO);
        target.setSprinting(false);
        target.addEffect(MobEffectCompat.vanillaEffect(MobEffects.MOVEMENT_SLOWDOWN, 10, 14));
        if (target.tickCount % 20 == 0 && target.getHealth() > 1.0F) harm(cast, cast.quality());
        return true;
    }

    static boolean hide(SpellCast cast) {
        return !cast.target().hasEffect(MobEffects.INVISIBILITY)
            && cast.target().addEffect(MobEffectCompat.vanillaEffect(MobEffects.INVISIBILITY, 6000, 0));
    }

    static boolean detach(SpellCast cast) {
        LivingEntity target = cast.target();
        List<EquipmentSlot> worn = new ArrayList<>(ARMOR);
        worn.removeIf(slot -> target.getItemBySlot(slot).isEmpty());
        if (worn.isEmpty()) return false;
        for (int pieces = cast.scroll().carries(ScrollType.GREATER) ? 2 : 1; pieces > 0 && !worn.isEmpty(); pieces--) {
            EquipmentSlot slot = worn.remove(cast.level().getRandom().nextInt(worn.size()));
            ItemStack piece = target.getItemBySlot(slot);
            target.setItemSlot(slot, ItemStack.EMPTY);
            EntityCompat.drop(target, piece);
        }
        return true;
    }

    static boolean stealVigor(SpellCast cast) {
        int amplifier = cast.quality() + 1;
        int duration = 600 + 600 * amplifier;
        for (var effect : List.of(MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.DIG_SLOWDOWN)) {
            cast.target().addEffect(MobEffectCompat.vanillaEffect(effect, duration, amplifier));
        }
        for (var effect : List.of(MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED)) {
            cast.caster().addEffect(MobEffectCompat.vanillaEffect(effect, duration, amplifier));
        }
        return true;
    }

    static boolean tame(SpellCast cast) {
        LivingEntity target = cast.target();
        if (target instanceof TamableAnimal animal && !animal.isOwnedBy(cast.caster())) animal.tame(cast.caster());
        else if (target instanceof AbstractHorse horse && !TamableCompat.isOwner(cast.caster(), horse)) {
            TamableCompat.tame(horse, cast.caster());
        } else return false;
        target.setHealth(target.getMaxHealth());
        return true;
    }

    static boolean turnToDust(SpellCast cast) {
        LivingEntity target = cast.target();
        if (!CreatureTraits.isUndead(target) || CreatureKinds.isBoss(target)) return false;
        target.discard();
        cast.level().sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 2.0D, target.getZ(), 1, 0, 0, 0, 0);
        return true;
    }

    /** Sacrifices a young animal to send every monster nearby away. */
    static boolean banish(SpellCast cast) {
        if (!(cast.target() instanceof Animal animal) || !animal.isBaby() || !harm(cast, 200.0F)) return false;
        for (LivingEntity monster : cast.level().getEntitiesOfClass(LivingEntity.class,
                cast.caster().getBoundingBox().inflate(BANISHED),
                creature -> creature.isAlive() && creature.getType().getCategory() == MobCategory.MONSTER)) {
            sendAway(cast, monster);
        }
        return true;
    }

    private static void sendAway(SpellCast cast, LivingEntity monster) {
        RandomSource random = cast.level().getRandom();
        for (int attempt = 0; attempt < 20; attempt++) {
            double x = monster.getX() + (random.nextDouble() - 0.5D) * 96.0D;
            double y = monster.getY() + random.nextInt(64) - 32;
            double z = monster.getZ() + (random.nextDouble() - 0.5D) * 96.0D;
            if (cast.caster().distanceToSqr(x, y, z) >= BANISHED * BANISHED && monster.randomTeleport(x, y, z, true)) {
                cast.level().playSound(null, monster.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                return;
            }
        }
    }

    static boolean removeOoze(SpellCast cast) {
        int range = 6 * (cast.quality() + 1);
        BlockPos center = cast.caster().blockPosition();
        boolean found = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (cast.level().getBlockState(pos).is(ShoggothBlocks.SHOGGOTH_OOZE.get())) {
                found |= cast.level().removeBlock(pos, false);
            }
        }
        return found;
    }

    static boolean lift(SpellCast cast) {
        ServerPlayer caster = cast.caster();
        Vec3 movement = caster.getDeltaMovement();
        caster.setDeltaMovement(movement.x, 0.119D, movement.z);
        caster.resetFallDistance();
        caster.hurtMarked = true;
        return true;
    }

    static boolean goHome(SpellCast cast) {
        return PlayerRespawnCompat.teleportHome(cast.caster());
    }

    static boolean pointTheWay(SpellCast cast) {
        ServerLevel level = cast.level();
        ServerPlayer caster = cast.caster();
        CompassTentacle tentacle = level.dimension() == ACDimensions.OMOTHOL ? MobSpawnCompat.create(MiscEntities.COMPASS_TENTACLE.get(), level) : null;
        if (tentacle == null) return false;
        tentacle.absMoveTo(caster.getX(), caster.getY(), caster.getZ());
        level.addFreshEntity(tentacle);
        level.playSound(null, caster.blockPosition(), ModSounds.event("misc.compass"), SoundSource.PLAYERS, 3.0F, 1.0F);
        caster.sendSystemMessage(Component.literal("Ftah J'zahar fhtagn, nog"));
        return true;
    }

    static boolean entropy(SpellCast cast) {
        BlockPos pos = cast.block().getBlockPos();
        Block weathered = weather(cast.level().getBlockState(pos).getBlock());
        if (weathered == null) return false;
        cast.level().setBlockAndUpdate(pos, weathered.defaultBlockState());
        cast.give(5 + cast.level().getRandom().nextInt(5));
        return true;
    }

    private static Block weather(Block block) {
        for (Stone stone : STONES) {
            if (block == stone.stone().get()) return stone.cobblestone().get();
            if (block == stone.cobblestone().get()) return Blocks.GRAVEL;
        }
        return block == Blocks.GRAVEL ? Blocks.SAND : block == Blocks.SAND ? Blocks.AIR : null;
    }

    /** Digs a tunnel away from the caster and hardens its walls, until the hardness of the changed blocks adds up to the limit. */
    static boolean mine(SpellCast cast) {
        BlockPos start = cast.block().getBlockPos();
        BlockState first = cast.level().getBlockState(start);
        if (melt(first) == null) return false;
        Direction forward = cast.block().getDirection().getOpposite();
        boolean great = cast.scroll().carries(ScrollType.GREATER);
        int radius = cast.quality() + 1;
        int length = 128 * radius + (great ? 256 : 0);
        float left = 500.0F * radius + (great ? 1000.0F : 0.0F);
        for (int step = 0; step < length && left > 0.0F; step++) {
            BlockPos middle = start.relative(forward, step);
            if (!cast.level().isLoaded(middle)) break;
            left = ring(cast, middle, forward, 0, radius, left, SpellEffects::melt);
            left = ring(cast, middle, forward, radius + 1, radius + 1, left, SpellEffects::harden);
        }
        return true;
    }

    /** Changes the blocks across the tunnel from the inner to the outer distance and returns what is left of the limit. */
    private static float ring(SpellCast cast, BlockPos middle, Direction forward, int inner, int outer, float left,
                              Function<BlockState, Block> change) {
        ServerLevel level = cast.level();
        Direction.Axis across = forward.getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        Direction.Axis up = forward.getAxis() == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
        for (int side = -outer; side <= outer; side++) {
            for (int height = -outer; height <= outer; height++) {
                if (left <= 0.0F) return left;
                if (Math.max(Math.abs(side), Math.abs(height)) < inner) continue;
                BlockPos pos = middle.relative(across, side).relative(up, height);
                BlockState state = level.getBlockState(pos);
                Block changed = change.apply(state);
                if (changed == null || !level.mayInteract(cast.caster(), pos)) continue;
                left -= Math.max(0.0F, state.getDestroySpeed(level, pos)) * (state.getFluidState().isEmpty() ? 2.0F : 0.5F);
                level.setBlockAndUpdate(pos, changed.defaultBlockState());
            }
        }
        return left;
    }

    private static Block melt(BlockState state) {
        Block block = state.getBlock();
        if (!state.getFluidState().isEmpty()) return Blocks.AIR;
        if (block == BaseBlocks.CORALIUM_STONE.get()) return ModFluids.CORALIUM.block();
        if (STONES.stream().anyMatch(stone -> block == stone.stone().get()) || block == BaseBlocks.OMOTHOL_STONE.get()
            || block == BaseBlocks.MONOLITH_STONE.get() || block == DecoBlocks.DREADLANDS_DIRT.get()
            || block == Blocks.DIRT || block == Blocks.GRAVEL || block == Blocks.SANDSTONE) return Blocks.MAGMA_BLOCK;
        return harden(state);
    }

    private static Block harden(BlockState state) {
        Block block = state.getBlock();
        for (Stone stone : STONES) if (block == stone.cobblestone().get()) return stone.stone().get();
        if (block == Blocks.SAND) return Blocks.GLASS;
        if (block == Blocks.RED_SAND) return Blocks.RED_STAINED_GLASS;
        return block == DecoBlocks.ABYSSAL_SAND.get() ? DecoBlocks.ABYSSAL_SAND_GLASS.get() : null;
    }

    private static boolean harm(SpellCast cast, float amount) {
        return DamageCompat.hurt(cast.target(), ACDamageTypes.source(cast.caster(), ACDamageTypes.SPELL), amount);
    }
}
