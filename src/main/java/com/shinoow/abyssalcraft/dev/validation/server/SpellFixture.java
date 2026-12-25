package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.Spell;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.TamableCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Casts every spell like a player, with a greater scroll in one hand and a Necronomicon in the other. */
public final class SpellFixture {

    private static final float ENERGY = 20000.0F;

    private final ServerLevel level;
    private final ServerPlayer caster;
    private final BlockPos ahead;

    private SpellFixture(ServerLevel level) {
        this.level = level;
        caster = PlayerDevCompat.player(level);
        BlockPos stand = LevelCompat.spawnPoint(level).atY(200);
        ahead = stand.south(6).above();
        caster.absMoveTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, 0.0F, 0.0F);
        caster.setYHeadRot(0.0F);
    }

    public static void run(ServerLevel level) {
        SpellFixture fixture = new SpellFixture(level);
        fixture.onCreatures();
        fixture.onBlocks();
        fixture.onTheCaster();
        fixture.caster.removeAllEffects();
        fixture.caster.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        fixture.caster.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        System.out.println("RR_SPELLS_OK spells=" + Spells.ALL.size());
    }

    private void onCreatures() {
        Mob golem = creature(EntityType.IRON_GOLEM);
        float health = golem.getHealth();
        require(cast("lifedrain") && golem.getHealth() == health - 12.5F, "life drain left " + golem.getHealth() + " of " + health);
        require(cast("graspofcthulhu") && golem.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() == 14, "the grasp slows nobody down");
        require(cast("invisibility") && golem.hasEffect(MobEffects.INVISIBILITY), "the golem stays visible");
        require(cast("stealvigor") && golem.getEffect(MobEffects.WEAKNESS).getAmplifier() == 4
            && caster.getEffect(MobEffects.DAMAGE_BOOST).getAmplifier() == 4, "no vigor was stolen");
        require(!cast("detachment") && !cast("sirenssong") && !cast("undeathtodust") && !cast("teleporthostiles"),
            "a golem was undressed, tamed, dusted or sacrificed");
        setBlock(ahead.north(2), Blocks.STONE);
        require(!cast("lifedrain"), "life drain went through a stone");
        setBlock(ahead.north(2), Blocks.AIR);
        try (ConfigSwitch option = new ConfigSwitch(ACConfig.life_drain_spell, value -> ACConfig.life_drain_spell = value)) {
            option.set(false);
            require(!cast("lifedrain"), "a disabled spell works");
        }
        golem.discard();

        Mob zombie = creature(EntityType.ZOMBIE);
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        zombie.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        require(cast("detachment") && zombie.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
            && zombie.getItemBySlot(EquipmentSlot.FEET).isEmpty(), "the zombie kept armor");
        require(cast("undeathtodust") && zombie.isRemoved(), "the zombie is no dust");

        Wolf wolf = (Wolf) creature(EntityType.WOLF);
        require(cast("sirenssong"), "the song missed the wolf");
        require(TamableCompat.isOwner(caster, wolf) && wolf.getHealth() == wolf.getMaxHealth(), "the wolf was not tamed");
        wolf.discard();

        Mob calf = creature(EntityType.COW);
        calf.setBaby(true);
        aimAt(calf);
        require(cast("teleporthostiles") && calf.isDeadOrDying(), "the calf was not sacrificed");
        calf.discard();
    }

    private void onBlocks() {
        for (Block block : new Block[] {Blocks.STONE, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.SAND}) {
            setBlock(ahead, block);
            require(cast("entropy") && !level.getBlockState(ahead).is(block), "entropy left " + block);
        }
        require(level.isEmptyBlock(ahead), "sand did not vanish");

        setBlock(ahead, Blocks.STONE);
        setBlock(ahead.east(4), Blocks.WATER);
        setBlock(ahead.east(5), Blocks.COBBLESTONE);
        require(cast("mining") && level.getBlockState(ahead).is(Blocks.MAGMA_BLOCK) && level.isEmptyBlock(ahead.east(4))
            && level.getBlockState(ahead.east(5)).is(Blocks.STONE), "the tunnel is wrong");
        setBlock(ahead, Blocks.AIR);
        setBlock(ahead.east(5), Blocks.AIR);
    }

    private void onTheCaster() {
        require(cast("floating") && caster.getDeltaMovement().y > 0.0D, "nobody floats");
        require(cast("invisibility") && caster.hasEffect(MobEffects.INVISIBILITY), "the caster stays visible");
        BlockPos ooze = caster.blockPosition().offset(20, 3, 0);
        require(!cast("oozeremoval"), "there was ooze already");
        level.setBlock(ooze, ShoggothBlocks.SHOGGOTH_OOZE.get().defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        require(cast("oozeremoval") && level.isEmptyBlock(ooze), "the ooze is still there");
        require(!cast("teleportHome"), "someone without a bed went home");
        require(!cast("compass"), "the compass works outside of Omothol");
    }

    /** Uses a scroll and checks what it cost. Returns whether the spell worked. */
    private boolean cast(String id) {
        Spell spell = Spells.get(id);
        ItemStack scroll = ScrollItem.inscribe(new ItemStack(ScrollItems.GREATER.get()), spell);
        ItemStack book = new ItemStack(BookItems.ABYSSALNOMICON.get());
        IEnergyContainerItem energy = (IEnergyContainerItem) book.getItem();
        energy.setEnergy(book, ENERGY);
        caster.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        caster.setItemInHand(InteractionHand.OFF_HAND, book);
        if (spell.charged()) scroll.finishUsingItem(level, caster);
        else scroll.use(level, caster, InteractionHand.MAIN_HAND);
        float used = ENERGY - energy.getContainedEnergy(book);
        boolean worked = used != 0.0F;
        require(used == (worked ? spell.energy() : 0) || id.equals("entropy") && used <= -5.0F && used >= -9.0F, id + " used " + used);
        require(scroll.isEmpty() == (worked && spell.charged()), id + (scroll.isEmpty() ? " used up" : " kept") + " the scroll");
        return worked;
    }

    private Mob creature(EntityType<? extends Mob> type) {
        Mob mob = MobSpawnCompat.create(type, level);
        mob.setNoAi(true);
        mob.setNoGravity(true);
        aimAt(mob);
        require(level.addFreshEntity(mob), "no place for " + type);
        return mob;
    }

    /** Lets a creature float where the caster looks, however small it is. */
    private void aimAt(Mob mob) {
        mob.absMoveTo(ahead.getX() + 0.5D, caster.getEyeY() - mob.getBbHeight() * 0.5D, ahead.getZ() + 0.5D, 180.0F, 0.0F);
    }

    private void setBlock(BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_SPELLS_FAIL " + message);
    }
}
