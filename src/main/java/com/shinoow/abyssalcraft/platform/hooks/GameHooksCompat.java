package com.shinoow.abyssalcraft.platform.hooks;

import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.PurgeHooks;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.base.Hardcore;
import com.shinoow.abyssalcraft.content.creature.behavior.Hunting;
import com.shinoow.abyssalcraft.content.equipment.ArmorEffects;
import com.shinoow.abyssalcraft.content.equipment.enchant.EnchantmentEffects;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeCommand;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeHooks;
import com.shinoow.abyssalcraft.content.material.FurnaceFuels;
import com.shinoow.abyssalcraft.content.plague.DeathConversions;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Faction;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.content.world.Omothol;
import com.shinoow.abyssalcraft.content.world.darklands.DarklandsGloom;
import com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe;
import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

//? if forge {
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerSetSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
//?} else {
/*import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
*///?}

/** Listens to the events of the game and passes them to the modules that act on them. */
public final class GameHooksCompat {

    private GameHooksCompat() {}

    /** Subscribe the knowledge event hooks to the game/runtime event bus. Server + client safe. */
    public static void attach() {
        EventBuses.game().addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> onLivingDeath(event));
        EventBuses.game().addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel().isClientSide()) return;
            Hardcore.toughen(event.getEntity());
            Hunting.begin(event.getEntity());
        });
        //? if forge {
        EventBuses.game().addListener((LivingAttackEvent event) -> {
            if (Faction.protects(event.getEntity(), event.getSource())) event.setCanceled(true);
        });
        //?} else {
        /*EventBuses.game().addListener((LivingIncomingDamageEvent event) -> {
            if (Faction.protects(event.getEntity(), event.getSource())) event.setCanceled(true);
        });
        *///?}
        EventBuses.game().addListener((AdvancementEvent.AdvancementEarnEvent event) -> onAdvancementEarned(event));
        EventBuses.game().addListener((RegisterCommandsEvent event) -> KnowledgeCommand.register(event.getDispatcher()));
        EventBuses.game().addListener((AnvilUpdateEvent event) -> onAnvilUpdate(event));
        //? if forge {
        EventBuses.game().addListener((LivingHurtEvent event) -> {
            event.setAmount(onDamage(event.getEntity(), event.getSource(), event.getAmount()));
        });
        //?} else {
        /*EventBuses.game().addListener((LivingDamageEvent.Pre event) -> {
            event.setNewDamage(onDamage(event.getEntity(), event.getSource(), event.getNewDamage()));
        });
        *///?}
        EventBuses.game().addListener((FurnaceFuelBurnTimeEvent event) -> {
            int ticks = FurnaceFuels.ticks(event.getItemStack());
            if (ticks > 0) event.setBurnTime(ticks);
        });
        EventBuses.game().addListener((LivingKnockBackEvent event) -> {
            if (EnchantmentEffects.preventsKnockback(event.getEntity())) {
                event.setCanceled(true);
                event.getEntity().setDeltaMovement(0.0D, 0.0D, 0.0D);
            }
        });
        EventBuses.game().addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> onChangedDimension(event));
        EventBuses.game().addListener((PlayerEvent.PlayerLoggedInEvent event) -> onLoggedIn(event));
        EventBuses.game().addListener((PlayerEvent.PlayerLoggedOutEvent event) -> onLoggedOut(event));
        EventBuses.game().addListener((PlayerEvent.PlayerRespawnEvent event) -> onRespawn(event));
        EventBuses.game().addListener((BabyEntitySpawnEvent event) -> onBabySpawn(event));
        EventBuses.game().addListener((AnimalTameEvent event) -> onAnimalTame(event));
        EventBuses.game().addListener((BonemealEvent event) -> onBonemeal(event));
        EventBuses.game().addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (!(event.getTarget() instanceof AntiEntity) || !(event.getTarget() instanceof Mob creature)) return;
            InteractionResult named = AntiEntity.useNameTag(creature, event.getEntity(), event.getItemStack());
            if (!named.consumesAction()) return;
            event.setCancellationResult(named);
            event.setCanceled(true);
        });
        EventBuses.game().addListener((BlockEvent.BlockToolModificationEvent event) -> onToolModification(event));
        EventBuses.game().addListener((PlayerSetSpawnEvent event) -> onSetSpawn(event));
        EventBuses.game().addListener(GameHooksCompat::onSleep);
        EventBuses.game().addListener((EntityTeleportEvent.EnderPearl event) -> {
            if (Omothol.holds(event.getPlayer(), event.getAttackDamage())) event.setCanceled(true);
        });
        EventBuses.game().addListener((EntityTeleportEvent.EnderEntity event) -> {
            if (Omothol.holds(event.getEntityLiving(), 0.0F)) event.setCanceled(true);
        });
        EventBuses.game().addListener((EntityTeleportEvent./*? if >=26.1 {*//*ItemConsumption*//*?} else {*/ChorusFruit/*?}*/ event) -> {
            if (Omothol.holds(event.getEntityLiving(), 0.0F)) event.setCanceled(true);
        });
        //? if forge {
        EventBuses.game().addListener((TickEvent.PlayerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
                KnowledgeHooks.onPlayerTick(player);
                ArmorEffects.tick(player);
                DarklandsGloom.tick(player);
            }
        });
        //?} else {
        /*EventBuses.game().addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                KnowledgeHooks.onPlayerTick(player);
                ArmorEffects.tick(player);
                DarklandsGloom.tick(player);
            }
        });
        *///?}
    }

    /** What is left of the damage. */
    private static float onDamage(LivingEntity victim, DamageSource source, float amount) {
        EffectHooks.onLivingHurt(victim, source);
        float left = ArmorEffects.modifyDamage(victim, source, EnchantmentEffects.modifyDamage(victim, source, amount));
        if (left > 0.0F) EnchantmentEffects.infect(victim, source);
        return left;
    }

    private static void onAdvancementEarned(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        //? if forge {
        KnowledgeHooks.onAdvancementEarned(player, event.getAdvancement().getId());
        //?} else {
        /*KnowledgeHooks.onAdvancementEarned(player, event.getAdvancement().id());
        *///?}
    }

    private static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        AnvilForgingRecipe.find(event.getPlayer().level(), left, event.getRight()).ifPresent(recipe -> {
            ItemStack forged = recipe.forge(left, event.getRight());
            if (forged.isEmpty()) return;
            event.setOutput(forged);
            event.setMaterialCost(left.getCount());
            event./*? if >=26.1 {*//*setXpCost*//*?} else {*/setCost/*?}*/(recipe.price() * left.getCount());
        });
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Player) && event.getSource().getEntity() instanceof Player player) {
            KnowledgeHooks.onEntityKilled(player, event.getEntity());
        }
        if (victim.level() instanceof ServerLevel level) {
            NecromancyData.remember(level, victim);
            EffectHooks.onDeath(victim);
            DeathConversions.onDeath(level, victim, event.getSource());
        }
    }

    private static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (PurgeHooks.isPurged(event.getParentA())) {
            event.setCanceled(true);
        }
    }

    private static void onAnimalTame(AnimalTameEvent event) {
        if (PurgeHooks.isPurged(event.getTamer())) {
            event.setCanceled(true);
        }
    }

    private static void onBonemeal(BonemealEvent event) {
        if (!PurgeHooks.isPurged(event.getLevel(), event.getPos())) return;
        if (!event.getLevel().isClientSide()) {
            //? if forge {
            if (event.getBlock().getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock) {
            //?} else {
            /*if (event.isValidBonemealTarget()) {
            *///?}
                event.getStack().shrink(1);
            }
        }
        event.setCanceled(true);
    }

    private static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        //? if forge {
        if (event.getToolAction() != ToolActions.HOE_TILL) return;
        //?} else {
        /*if (event.getItemAbility() != ItemAbilities.HOE_TILL) return;
        *///?}
        if (!PurgeHooks.isPurged(event.getLevel(), event.getPos())) {
            BlockState ground = event.getState();
            if ((ground.is(DecoBlocks.DREADLANDS_DIRT.get()) || ground.is(DecoBlocks.DREADLANDS_GRASS.get()))
                && HoeItem.onlyIfAirAbove(event.getContext())) event.setFinalState(Blocks.FARMLAND.defaultBlockState());
            return;
        }
        if (!event.isSimulated() && !event.getContext().getLevel().isClientSide() && event.getPlayer() != null) {
            //? if <1.21 {
            event.getHeldItemStack().hurtAndBreak(1, event.getPlayer(),
                player -> player.broadcastBreakEvent(event.getContext().getHand()));
            //?} else {
            /*event.getHeldItemStack().hurtAndBreak(1, event.getPlayer(),
                event.getContext().getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                    ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            *///?}
        }
        event.setCanceled(true);
    }

    private static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (event.getNewSpawn() == null || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel level = player.level().getServer().getLevel(event.getSpawnLevel());
        if (level != null && PurgeHooks
                .isPurged(level, event.getNewSpawn())) {
            event.setCanceled(true);
        }
    }

    //? if forge {
    private static void onSleep(PlayerSleepInBedEvent event) {
        event.getOptionalPos().filter(pos -> PurgeHooks
            .isPurged(event.getEntity().level(), pos)).ifPresent(pos ->
                event.setResult(Player.BedSleepingProblem.NOT_POSSIBLE_HERE));
    }
    //?} else {
    /*private static void onSleep(CanPlayerSleepEvent event) {
        if (PurgeHooks.isPurged(event.getLevel(), event.getPos())) {
            event.setProblem(Player.BedSleepingProblem./^? if >=26.1 {^//^OTHER_PROBLEM^//^?} else {^/NOT_POSSIBLE_HERE/^?}^/);
        }
    }
    *///?}

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        KnowledgeHooks.onDimensionChanged(event.getEntity(), event.getTo());
    }

    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            KnowledgeHooks.onLoggedIn(player);
        }
    }

    private static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            KnowledgeHooks.onPlayerLoggedOut(player);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            KnowledgeHooks.scheduleSync(player);
        }
    }
}
