package com.shinoow.abyssalcraft.dev.client;

import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.dev.EntityDevCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/** Every move of every creature: in the middle and at the end of the winding up, after the hit, and while it recovers. */
final class MoveGallery {

    /** In the ground of a flat world, where creatures of the shadow are solid. */
    private static final double DARK = -63.0D;
    private static final float ANGLE = 40.0F;
    /** How long a creature stands still at first. */
    private static final int CALM = 6;
    private static final int[] OF_A_STATE = {5, 15, 25, 35};
    private static final int[] OF_DEATH = {4, 9, 14, 19};
    /** The death of a boss lasts long: how much of it is over in each view. */
    private static final double[] OF_LONG_DEATH = {0.25D, 0.5D, 0.75D, 0.95D};
    private static final int SPARE = 6;
    /** The moves that a boss makes in its second and in its third form. */
    private static final Set<String> OPENED = Set.of("misc.phase_two", "attack.pages", "attack.gates", "attack.shout",
        "attack.earthquake", "attack.implosion", "attack.black_hole", "attack.fog");
    private static final Set<String> TORN = Set.of("misc.phase_three", "attack.lash_right", "attack.lash_left", "attack.slam",
        "attack.pounce", "attack.grab", "misc.hold", "attack.wave", "attack.leap", "attack.crystals");

    private MoveGallery() {}

    /** Long moves need their own pages, so that the short ones do not wait for them. */
    static List<Gallery.Picture> pictures() {
        List<Gallery.Picture> pictures = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(type -> EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID))
            .forEach(type -> {
                if (!(CreatureSheet.create(type, DARK, ANGLE) instanceof Performer performer) || performer.moves().all().isEmpty()) return;
                List<Exhibit> exhibits = new ArrayList<>();
                for (int move = 0; move < performer.moves().all().size(); move++) exhibits.add(new Exhibit(type, move));
                Exhibit death = new Exhibit(type, -1);
                if (performer instanceof BossMob) addPages(pictures, type, List.of(death));
                else exhibits.add(death);
                addPages(pictures, type, exhibits);
            });
        return pictures;
    }

    private static void addPages(List<Gallery.Picture> pictures, EntityType<?> type, List<Exhibit> exhibits) {
        int longest = exhibits.stream().mapToInt(Exhibit::last).max().orElseThrow();
        for (Gallery.Picture page : CreatureSheet.pictures(exhibits, longest + CALM + SPARE)) {
            pictures.add(new Gallery.Picture(EntityType.getKey(type).getPath(), page.pause(), page.steps()));
        }
    }

    private static int[] times(Move move) {
        if (move.isEndless()) return OF_A_STATE;
        int over = move.windUp() + move.active();
        return new int[] {move.windUp() / 2, move.windUp(), over + 1, (over + move.length()) / 2};
    }

    /** One move, or the death of a creature. Each view stops at its time. */
    private static final class Exhibit implements CreatureSheet.Exhibit {

        private final String label;
        private final int[] times;
        private final int index;
        private final List<Mob> views = new ArrayList<>();
        private int ticks;

        /** @param index the place of the move in the list of the creature, or -1 for its death */
        Exhibit(EntityType<?> type, int index) {
            this.index = index;
            Mob first = add(type);
            Move move = move(first);
            times = move != null ? times(move) : first instanceof BossMob boss
                ? Arrays.stream(OF_LONG_DEATH).mapToInt(share -> (int) (share * boss.getACDeathDuration())).toArray() : OF_DEATH;
            for (int view = 1; view < times.length; view++) add(type);
            label = EntityType.getKey(type).getPath() + " " + (move == null ? "dies" : move.animation() + " "
                + (move.isEndless() ? "until it is stopped" : move.windUp() + "/" + move.active() + "/" + (move.length() - move.windUp() - move.active())));
        }

        private Mob add(EntityType<?> type) {
            Mob creature = (Mob) CreatureSheet.create(type, DARK, ANGLE);
            views.add(creature);
            Move move = move(creature);
            if (creature instanceof BossMob && move != null) {
                load(creature, "{Phase:" + (TORN.contains(move.animation()) ? 3 : OPENED.contains(move.animation()) ? 2 : 1) + "}");
            }
            return creature;
        }

        private static void load(Mob creature, String data) {
            Vec3 place = creature.position();
            EntityDevCompat.load(creature, data);
            creature.setPos(place);
            CreatureSheet.turn(creature, ANGLE);
        }

        @Nullable
        private Move move(Mob creature) {
            return index < 0 ? null : ((Performer) creature).moves().all().get(index);
        }

        int last() {
            return times[times.length - 1];
        }

        @Override
        public String label() {
            return label;
        }

        @Override
        public List<? extends Entity> views() {
            return views;
        }

        @Override
        public void tick() {
            ticks++;
            for (int view = 0; view < views.size(); view++) {
                Mob creature = views.get(view);
                if (ticks - CALM > times[view]) continue;
                creature.tickCount++;
                if (ticks < CALM) continue;
                if (index < 0) die(creature, ticks - CALM);
                else if (ticks == CALM) ((Performer) creature).moves().pose(move(creature));
                else ((Performer) creature).moves().tick();
            }
        }

        private static void die(Mob creature, int time) {
            if (creature instanceof BossMob) load(creature, "{Phase:3,Health:0.0f,ACDeathTime:" + time + "}");
            creature.setHealth(0.0F);
            creature.deathTime = time;
        }
    }
}
