package com.shinoow.abyssalcraft.platform.hooks;

import com.shinoow.abyssalcraft.content.creature.PurgeHooks;
import com.shinoow.abyssalcraft.content.creature.ShadowConversion;
import com.shinoow.abyssalcraft.content.creature.ghoul.DepthsGhoul;
import com.shinoow.abyssalcraft.content.equipment.ArmorEffects;
import com.shinoow.abyssalcraft.content.equipment.enchant.EnchantmentEffects;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeHooks;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.core.knowledge.AdvancementKnowledge;
import com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe;
import com.shinoow.abyssalcraft.platform.EventBuses;
import com.shinoow.abyssalcraft.platform.block.InteractiveBlockCompat;
import com.shinoow.abyssalcraft.platform.knowledge.ResearchAdvancementCompat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if forge {
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerSetSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.level.BlockEvent;
//?} else {
/*import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
*///?}

/** Listens to the events of the game and passes them to the modules that act on them. */
public final class GameHooksCompat {

    private GameHooksCompat() {}

    /** Subscribe the knowledge event hooks to the game/runtime event bus. Server + client safe. */
    public static void attach() {
        EventBuses.game().addListener((LivingDeathEvent event) -> onLivingDeath(event));
        EventBuses.game().addListener((AdvancementEvent.AdvancementEarnEvent event) -> onAdvancementEarned(event));
        EventBuses.game().addListener((AnvilUpdateEvent event) -> onAnvilUpdate(event));
        //? if forge {
        EventBuses.game().addListener((LivingHurtEvent event) -> {
            EffectHooks.onLivingHurt(event.getEntity(), event.getSource());
            event.setAmount(EnchantmentEffects
                .modifyDamage(event.getEntity(), event.getSource(), event.getAmount()));
        });
        //?} else {
        /*EventBuses.game().addListener((LivingDamageEvent.Pre event) -> {
            EffectHooks.onLivingHurt(event.getEntity(), event.getSource());
            event.setNewDamage(EnchantmentEffects
                .modifyDamage(event.getEntity(), event.getSource(), event.getNewDamage()));
        });
        *///?}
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
        EventBuses.game().addListener((EntityEvent.Size event) -> onEntitySize(event));
        EventBuses.game().addListener((AnimalTameEvent event) -> onAnimalTame(event));
        EventBuses.game().addListener((BonemealEvent event) -> onBonemeal(event));
        EventBuses.game().addListener((PlayerInteractEvent.RightClickBlock event) -> onRightClickBlock(event));
        EventBuses.game().addListener((BlockEvent.BlockToolModificationEvent event) -> onToolModification(event));
        EventBuses.game().addListener((PlayerSetSpawnEvent event) -> onSetSpawn(event));
        EventBuses.game().addListener(GameHooksCompat::onSleep);
        //? if forge {
        EventBuses.game().addListener((TickEvent.PlayerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
                KnowledgeHooks.onPlayerTick(player);
                ArmorEffects.tick(player);
            }
        });
        //?} else {
        /*EventBuses.game().addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                KnowledgeHooks.onPlayerTick(player);
                ArmorEffects.tick(player);
            }
        });
        *///?}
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
        AnvilForgingRecipe
            .find(event.getPlayer().level(), event.getLeft(), event.getRight())
            .ifPresent(recipe -> {
                event.setOutput(recipe.result().copy());
                event.setMaterialCost(1);
                event.setCost(recipe.price());
            });
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Player) && event.getSource().getEntity() instanceof Player player) {
            KnowledgeHooks.onEntityKilled(player, event.getEntity());
        }
        if (victim.level() instanceof ServerLevel level) {
            NecromancyData.remember(level, victim);
            boolean spawned = EffectHooks.onLivingDeath(level, victim);
            if (!spawned) {
                spawned = EffectHooks
                    .applyConfiguredDemonTransformation(level, victim);
            }
            if (!spawned) ShadowConversion.onDeath(level, victim, event.getSource().getEntity());
        }
    }

    private static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (PurgeHooks.isPurged(event.getParentA())) {
            event.setCanceled(true);
        }
    }

    private static void onEntitySize(EntityEvent.Size event) {
        if (event.getEntity() instanceof DepthsGhoul ghoul
                && ghoul.isBaby()) {
            event.setNewSize(event.getNewSize().scale(0.5F));
            //? if forge {
            event.setNewEyeHeight(event.getNewEyeHeight() * 0.5F);
            //?}
        }
    }

    private static void onAnimalTame(AnimalTameEvent event) {
        if (PurgeHooks.isPurged(event.getTamer())) {
            event.setCanceled(true);
        }
    }

    private static void onBonemeal(BonemealEvent event) {
        if (!PurgeHooks.isPurged(event.getLevel(), event.getPos())) return;
        if (!event.getLevel().isClientSide) {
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

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown()) return;
        if (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof InteractiveBlockCompat block
                && block.bypassesInteractionWhileSneaking()) {
            event.setCanceled(true);
        }
    }

    private static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        //? if forge {
        if (event.getToolAction() != ToolActions.HOE_TILL) return;
        //?} else {
        /*if (event.getItemAbility() != ItemAbilities.HOE_TILL) return;
        *///?}
        if (!PurgeHooks.isPurged(event.getLevel(), event.getPos())) return;
        if (!event.isSimulated() && !event.getContext().getLevel().isClientSide && event.getPlayer() != null) {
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
        ServerLevel level = player.getServer().getLevel(event.getSpawnLevel());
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
            event.setProblem(Player.BedSleepingProblem.NOT_POSSIBLE_HERE);
        }
    }
    *///?}

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        // PlayerEvent.getEntity() already returns Player on both loaders.
        KnowledgeHooks.onDimensionChanged(event.getEntity(), event.getTo());
    }

    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            backfillAdvancementKnowledge(player);
            ResearchAdvancementCompat.backfill(player);
            KnowledgeHooks.scheduleSync(player);
        }
    }

    private static void backfillAdvancementKnowledge(ServerPlayer player) {
        var manager = player.getServer().getAdvancements();
        for (AdvancementKnowledge.Entry entry : AdvancementKnowledge.ENTRIES) {
            //? if forge {
            net.minecraft.advancements.Advancement advancement = manager.getAdvancement(entry.id());
            if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                KnowledgeHooks.onAdvancementEarned(player, entry.id());
            }
            //?} else {
            /*net.minecraft.advancements.AdvancementHolder advancement = manager.get(entry.id());
            if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                KnowledgeHooks.onAdvancementEarned(player, entry.id());
            }
            *///?}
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
