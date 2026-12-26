package com.shinoow.abyssalcraft.content.creature.shoggoth;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The voices of a shoggoth. Now and then it repeats what it has heard, to somebody who is near but does not see it: the
 * creatures around it, a door, or footsteps. All of it sounds a little too low.
 */
final class Mimicry {

    /** Tells the clients that all its mouths open. */
    static final byte EVENT = 77;
    private static final double EARSHOT = 24.0D;
    /** It waits 20 to 40 seconds, and tries again after 5 if nobody listens. */
    private static final int PAUSE = 400;
    private static final int NEXT_TRY = 100;

    private final Shoggoth shoggoth;
    /** The sounds that are still to come, and the ticks between them. */
    private List<String> sounds = List.of();
    private int step;
    private int waiting = NEXT_TRY;

    Mimicry(Shoggoth shoggoth) {
        this.shoggoth = shoggoth;
    }

    /** Runs in every tick on the server. */
    void tick() {
        if (--waiting > 0) return;
        if (sounds.isEmpty()) {
            if (!isOnlyHeard()) {
                waiting = NEXT_TRY;
                return;
            }
            choose();
        }
        Blows.sound(shoggoth, sounds.get(0), 1.5F, 0.75F + shoggoth.getRandom().nextFloat() * 0.1F);
        shoggoth.level().broadcastEntityEvent(shoggoth, EVENT);
        sounds = sounds.subList(1, sounds.size());
        waiting = sounds.isEmpty() ? PAUSE + shoggoth.getRandom().nextInt(PAUSE) : step;
    }

    private boolean isOnlyHeard() {
        if (shoggoth.getTarget() != null) return false;
        Player listener = shoggoth.level().getNearestPlayer(shoggoth, EARSHOT);
        return listener != null && !listener.hasLineOfSight(shoggoth);
    }

    private void choose() {
        RandomSource random = shoggoth.getRandom();
        List<String> voices = shoggoth.level()
            .getEntitiesOfClass(Mob.class, shoggoth.getBoundingBox().inflate(EARSHOT), other -> !(other instanceof Shoggoth))
            .stream().map(Mimicry::voice).filter(Objects::nonNull).distinct().toList();
        if (!voices.isEmpty() && random.nextInt(3) > 0) {
            sounds = Collections.nCopies(1 + random.nextInt(2), voices.get(random.nextInt(voices.size())));
            step = 40;
        } else if (random.nextBoolean()) {
            sounds = List.of("block.wooden_door.open", "block.wooden_door.close");
            step = 25;
        } else {
            boolean outside = shoggoth.level().canSeeSky(shoggoth.blockPosition());
            sounds = Collections.nCopies(5 + random.nextInt(4), outside ? "block.grass.step" : "block.stone.step");
            step = 7;
        }
    }

    /** What a creature sounds like while nothing happens, or null. The game and this mod each have their own name for it. */
    @Nullable
    private static String voice(Mob creature) {
        ResourceLocation type = EntityType.getKey(creature.getType());
        for (String name : List.of("entity." + type.getPath() + ".ambient", type.getPath() + ".idle")) {
            String sound = type.getNamespace() + ":" + name;
            if (BuiltInRegistries.SOUND_EVENT.containsKey(ACRef.parse(sound))) return sound;
        }
        return null;
    }
}
