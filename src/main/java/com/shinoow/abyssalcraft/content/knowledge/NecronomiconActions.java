package com.shinoow.abyssalcraft.content.knowledge;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.platform.InteractionCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * What a Necronomicon does to the block it is used on. The first action whose condition holds runs. The
 * modules register theirs at start-up in the order in which they are tried.
 */
public final class NecronomiconActions {

    private static final List<Action> REGISTERED = new ArrayList<>();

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
        return InteractionResult.PASS;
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
        return REGISTERED.stream().map(Action::id).toList();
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
