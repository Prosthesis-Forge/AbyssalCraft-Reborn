package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.ai.WorshipGoal;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** At the same time all remnants gather around the statue of their city, kneel down in a circle and pray. */
final class RemnantPrayerGoal extends WorshipGoal {

    private static final int SEARCH_DELAY = 2400;
    private static final int UP = 12;
    /** The circles in which they kneel, and how many find room in the inner one. */
    private static final double INNER = 3.0D;
    private static final double OUTER = 4.5D;
    private static final int PLACES = 8;
    /** Whoever comes no closer than this kneels down where it stands. */
    private static final double FAR = 12.0D;

    private final RemnantMob remnant;
    @Nullable
    private BlockPos known;
    private int nextSearch;
    @Nullable
    private Vec3 place;

    RemnantPrayerGoal(RemnantMob remnant) {
        super(remnant);
        this.remnant = remnant;
    }

    @Override
    protected boolean isTime() {
        return remnant.isCalm() && remnant.getTradingPlayer() == null && remnant.partOfDay() == RemnantMob.Part.PRAYER;
    }

    @Override
    @Nullable
    protected BlockPos findStatue() {
        if (known != null && remnant.level().getBlockState(known).is(ShoggothBlocks.WORSHIP_TARGETS)) return known;
        if (remnant.tickCount < nextSearch) return null;
        nextSearch = remnant.tickCount + SEARCH_DELAY;
        known = null;
        BlockPos home = remnant.home();
        LevelCompat.loadedChunks(remnant.level(), home, (RemnantMob.HOMELAND >> 4) + 1).forEach(chunk -> search(chunk, home));
        return known;
    }

    /** Looks through a chunk, and passes over all sections that have no statue, so that it costs little. */
    private void search(LevelChunk chunk, BlockPos home) {
        LevelChunkSection[] sections = chunk.getSections();
        for (int index = 0; index < sections.length; index++) {
            int bottom = LevelCompat.bottom(remnant.level()) + SectionPos.sectionToBlockCoord(index);
            if (bottom > home.getY() + UP || bottom + 15 < home.getY() - UP || sections[index].hasOnlyAir()
                || !sections[index].maybeHas(RemnantPrayerGoal::isStatue)) continue;
            for (int place = 0; place < 4096; place++) {
                int x = place & 15, z = place >> 4 & 15, y = place >> 8;
                if (!isStatue(sections[index].getBlockState(x, y, z))) continue;
                BlockPos pos = chunk.getPos().getWorldPosition().offset(x, bottom + y, z);
                if (pos.distSqr(home) <= RemnantMob.HOMELAND * RemnantMob.HOMELAND
                    && (known == null || pos.distSqr(home) < known.distSqr(home))) known = pos;
            }
        }
    }

    private static boolean isStatue(BlockState state) {
        return state.is(ShoggothBlocks.WORSHIP_TARGETS);
    }

    @Override
    protected Vec3 place(BlockPos statue) {
        int number = remnant.getId() % (PLACES * 2);
        double angle = (number + (number < PLACES ? 0.0D : 0.5D)) * Math.PI * 2.0D / PLACES;
        double distance = number < PLACES ? INNER : OUTER;
        place = Vec3.atBottomCenterOf(statue).add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
        return place;
    }

    @Override
    public boolean canContinueToUse() {
        return isTime() && known != null;
    }

    @Override
    public void tick() {
        super.tick();
        if (remnant.moves().is(RemnantMob.PRAY)) {
            remnant.face(Vec3.atCenterOf(known));
        } else if (remnant.position().distanceToSqr(place) < 1.5D || remnant.getNavigation().isDone()) {
            // Whoever has not found the way tries again; the last ones kneel in the second row.
            if (remnant.position().distanceToSqr(Vec3.atCenterOf(known)) < FAR * FAR) remnant.moves().start(RemnantMob.PRAY);
            else if (remnant.tickCount % 40 < 2) remnant.getNavigation().moveTo(place.x, place.y, place.z, 1.0D);
        }
    }

    @Override
    public void stop() {
        if (remnant.moves().is(RemnantMob.PRAY)) remnant.moves().stop();
        remnant.getNavigation().stop();
    }
}
