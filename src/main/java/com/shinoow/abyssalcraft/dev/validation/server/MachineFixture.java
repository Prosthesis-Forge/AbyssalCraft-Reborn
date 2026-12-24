package com.shinoow.abyssalcraft.dev.validation.server;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Items;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.core.ModInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;

import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestalBlockEntity;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

/** Lets every machine work through every one of its recipes, and the rending pedestal drain a creature. */
public final class MachineFixture {

    private MachineFixture() {}

    public static void run(ServerLevel level) {
        BlockPos pos = new BlockPos(352, LevelCompat.top(level) - 8, 320);
        try {
            for (Machine machine : Machines.ALL) runMachine(level, pos, machine);
            runPedestal(level, pos);
            clickBlocks(level, pos);
        } finally {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void runMachine(ServerLevel level, BlockPos pos, Machine machine) {
        int recipes = 0;
        for (DataRecipeCompat.Entry<MachineRecipe> entry : DataRecipeCompat.entriesOfType(level, machine.recipes().type())) {
            MachineRecipe recipe = entry.value();
            level.setBlockAndUpdate(pos, machine.block().defaultBlockState());
            MachineBlockEntity block = (MachineBlockEntity) level.getBlockEntity(pos);
            ItemStack[] inputs = recipe.input().getItems();
            require(inputs.length > 0, entry.id() + " has an input that does not exist");
            block.setItem(MachineBlockEntity.SLOT_INPUT, inputs[0].copyWithCount(1));
            block.setItem(MachineBlockEntity.SLOT_HELPER, recipe.tool().map(tool -> tool.getItems()[0].copy())
                .orElseGet(() -> machine.fuels().examples().get(0)));

            int ticks = 0;
            while (block.getItem(MachineBlockEntity.SLOT_RESULT).isEmpty() && ticks <= recipe.time()) {
                tick(level, pos, machine, block);
                ticks++;
            }
            require(ticks == recipe.time(), entry.id() + " takes " + ticks + " ticks instead of " + recipe.time());
            require(ItemStack.matches(block.getItem(MachineBlockEntity.SLOT_RESULT), recipe.result()), entry.id()
                + " makes " + block.getItem(MachineBlockEntity.SLOT_RESULT) + " instead of " + recipe.result());
            require(machine.results() == 1
                || ItemStack.matches(block.getItem(MachineBlockEntity.SLOT_RESULT + 1), recipe.secondaryResult()),
                entry.id() + " makes the wrong second result");
            ItemStack left = MachineItemCompat.craftingRemainder(inputs[0]);
            require(ItemStack.matches(block.getItem(MachineBlockEntity.SLOT_INPUT), left), entry.id() + " leaves "
                + block.getItem(MachineBlockEntity.SLOT_INPUT) + " instead of " + left);
            require(recipe.tool().isEmpty() || block.getItem(MachineBlockEntity.SLOT_HELPER).getDamageValue() == 1,
                entry.id() + " does not wear its tool");
            block.clearContent();
            recipes++;
        }
        require(recipes > 0, machine.id() + " has no recipes");
        System.out.println("RR_MACHINE_OK " + machine.id() + " recipes=" + recipes);
    }

    @SuppressWarnings("unchecked")
    private static void tick(ServerLevel level, BlockPos pos, Machine machine, MachineBlockEntity block) {
        BlockEntityTicker<MachineBlockEntity> ticker = (BlockEntityTicker<MachineBlockEntity>) machine.block()
            .getTicker(level, block.getBlockState(), (BlockEntityType<MachineBlockEntity>) block.getType());
        ticker.tick(level, pos, block.getBlockState(), block);
    }

    private static void runPedestal(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, RendingPedestals.RENDING_PEDESTAL.get().defaultBlockState());
        RendingPedestalBlockEntity pedestal = (RendingPedestalBlockEntity) level.getBlockEntity(pos);
        LivingEntity shadow = creature(level, pos.east(3), CommonEntities.SHADOW_CREATURE.get());
        LivingEntity zombie = creature(level, pos.west(3), CommonEntities.ABYSSAL_ZOMBIE.get());
        try {
            for (RendingRecipe energy : RendingRecipe.all(level)) {
                require(Rending.matches(energy, shadow) == energy.energy().equals("shadow"),
                    "a shadow creature in the overworld is wrong for the energy " + energy.energy());
                require(!Rending.matches(energy, zombie), "an abyssal zombie gives energy in the overworld");
            }
            pedestal.setEnergy(RendingPedestalBlockEntity.MAX_ENERGY);
            pedestal.setItem(RendingPedestalBlockEntity.SLOT_STAFF, new ItemStack(RitualItems.STAFF_OF_RENDING.get()));
            float health = shadow.getHealth();
            pedestal.serverTick();
            require(shadow.getHealth() < health && zombie.getHealth() == zombie.getMaxHealth(),
                "the rending pedestal hurts the wrong creatures");
            require(pedestal.stored("shadow") > 0 && pedestal.stored().size() == 1
                && pedestal.getContainedEnergy() == RendingPedestalBlockEntity.MAX_ENERGY - shadow.getMaxHealth() / 2.0F,
                "the rending pedestal keeps the wrong energy");
            System.out.println("RR_RENDING_OK energies=" + RendingRecipe.all(level).size());
        } finally {
            shadow.discard();
            zombie.discard();
            pedestal.clearContent();
        }
    }

    /** Every block with a menu opens it, whatever the player holds. */
    private static void clickBlocks(ServerLevel level, BlockPos pos) {
        ServerPlayer player = PlayerDevCompat.player(level);
        ItemStack stick = new ItemStack(Items.STICK);
        player.setItemInHand(InteractionHand.MAIN_HAND, stick);
        int menus = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof EntityBlock) || !BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ModInfo.MOD_ID)) continue;
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            if (!(level.getBlockEntity(pos) instanceof MenuProvider)) continue;
            require(player.gameMode.useItemOn(player, level, stick, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)).consumesAction(), block + " stays closed");
            menus++;
        }
        player.closeContainer();
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        require(menus >= Machines.ALL.size() + 8, "only " + menus + " blocks have a menu");
        System.out.println("RR_MENUS_OK " + menus);
    }

    private static LivingEntity creature(ServerLevel level, BlockPos pos, EntityType<? extends LivingEntity> type) {
        LivingEntity creature = type.create(level);
        creature.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        level.addFreshEntity(creature);
        return creature;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_MACHINE_FAIL " + message);
    }
}
