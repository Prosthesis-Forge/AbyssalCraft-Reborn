package com.shinoow.abyssalcraft.content.ritual;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.shinoow.abyssalcraft.content.knowledge.NecronomiconActions;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualActions;
import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.core.registry.ModSounds;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** All rituals, what each kind of them does, and the two ways a Necronomicon works on an altar. */
public final class Rituals {

    public static final List<Ritual> ALL = RitualTable.rituals();

    private static final Map<String, Ritual> BY_ID = ALL.stream().collect(Collectors.toMap(Ritual::id, Function.identity()));
    private static final Map<Ritual.Kind, Action> ACTIONS = new EnumMap<>(Ritual.Kind.class);

    private record Action(Predicate<Ceremony> possible, Consumer<Ceremony> effect) {}

    private Rituals() {}

    public static void bootstrap() {
        RitualActions.register();
        NecronomiconActions.register("create_altar",
            (player, level, pos, bookType) -> RitualAltarFormation.canCreate(level, pos, bookType),
            (player, level, pos, bookType, hand) -> {
                RitualAltarFormation.create(level, pos);
                Milestones.ALTAR_BUILT.trigger(player, Map.of());
                level.playSound(null, pos, ModSounds.event("remnant.scream"), SoundSource.PLAYERS, 3.0F, 1.0F);
            });
        NecronomiconActions.register("ritual",
            (player, level, pos, bookType) -> level.getBlockEntity(pos) instanceof RitualAltarBlockEntity,
            (player, level, pos, bookType, hand) -> ((RitualAltarBlockEntity) level.getBlockEntity(pos)).tryRitual(player, hand));
    }

    /**
     * Says what the rituals of a kind do. Every module does so for its own kinds at start-up.
     *
     * @param possible is asked before the offerings are taken
     * @param effect   throws if the ritual fails after all
     */
    public static void register(Ritual.Kind kind, Predicate<Ceremony> possible, Consumer<Ceremony> effect) {
        if (ACTIONS.put(kind, new Action(possible, effect)) != null) throw new IllegalStateException("Two actions for " + kind);
    }

    public static boolean hasAction(Ritual.Kind kind) {
        return ACTIONS.containsKey(kind);
    }

    /** The ritual of that name, or {@code null}. */
    public static Ritual get(String id) {
        return BY_ID.get(id);
    }

    /** The first ritual that fits what lies on the altar and its pedestals, or {@code null}. */
    public static Ritual find(List<ItemStack> offerings, ItemStack onAltar, int book, ResourceKey<Level> dimension) {
        return ALL.stream().filter(ritual -> ritual.fits(offerings, onAltar, book, dimension)).findFirst().orElse(null);
    }

    static boolean isPossible(Ceremony ceremony) {
        return ACTIONS.get(ceremony.ritual().kind()).possible().test(ceremony);
    }

    static void complete(Ceremony ceremony) {
        Ritual ritual = ceremony.ritual();
        ACTIONS.get(ritual.kind()).effect().accept(ceremony);
        Milestones.RITUAL_PERFORMED.trigger(ceremony.player(), Map.of("ritual", ritual.id(), "kind", ritual.kind().id()));
    }
}
