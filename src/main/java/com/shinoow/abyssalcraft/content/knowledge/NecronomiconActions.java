package com.shinoow.abyssalcraft.content.knowledge;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.core.energy.place.StructureHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * What a Necronomicon does to the block it is used on. The first action whose condition holds runs. Modules
 * register theirs in order at start-up; forming a Place of Power is tried after all of them.
 */
public final class NecronomiconActions {

    private static final List<Action> REGISTERED = new ArrayList<>();
    private static final Action PLACE_OF_POWER = new Action("place_of_power",
        (player, level, pos, bookType) -> StructureHandler.instance().canFormStructure(level, pos, bookType, player),
        (player, level, pos, bookType, hand) ->
            StructureHandler.instance().formStructure(level, pos, bookType, player));

    private NecronomiconActions() {}

    /** Adds an action; {@code id} is what research and advancements refer to. */
    public static void register(String id, Condition condition, Executor executor) {
        if (actionIds().contains(id)) throw new IllegalStateException("Duplicate Necronomicon action: " + id);
        REGISTERED.add(new Action(id, condition, executor));
    }

    public static InteractionResult execute(Player player, Level level, BlockPos pos, int bookType,
                                            InteractionHand hand) {
        for (Action action : REGISTERED) {
            if (action.condition().test(player, level, pos, bookType)) {
                return run(action, player, level, pos, bookType, hand);
            }
        }
        return PLACE_OF_POWER.condition().test(player, level, pos, bookType)
            ? run(PLACE_OF_POWER, player, level, pos, bookType, hand) : InteractionResult.PASS;
    }

    private static InteractionResult run(Action action, Player player, Level level, BlockPos pos, int bookType,
                                         InteractionHand hand) {
        if (!level.isClientSide()) {
            action.executor().execute(player, level, pos, bookType, hand);
            if (player instanceof ServerPlayer serverPlayer) KnowledgeHooks.onAction(serverPlayer, action.id());
        }
        return InteractionCompat.success(level);
    }

    /** The ids in the order the actions are tried. */
    public static List<String> actionIds() {
        List<String> ids = new ArrayList<>();
        REGISTERED.forEach(action -> ids.add(action.id()));
        ids.add(PLACE_OF_POWER.id());
        return List.copyOf(ids);
    }

    private record Action(String id, Condition condition, Executor executor) {}

    @FunctionalInterface
    public interface Condition {
        boolean test(Player player, Level level, BlockPos pos, int bookType);
    }

    @FunctionalInterface
    public interface Executor {
        void execute(Player player, Level level, BlockPos pos, int bookType, InteractionHand hand);
    }
}
