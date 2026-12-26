package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * What a remnant does all day: it works at a block of its trade near its home, walks to a neighbour and talks with it, or
 * goes home. It also talks with its customers. It makes up its mind only every 10 to 20 seconds.
 */
final class RemnantDayGoal extends Goal {

    private static final int THINKING = 200;
    /** So long it stands about after it has done something. */
    private static final int PAUSE = 60;
    private static final int LONGEST_WAY = 300;
    private static final int LASTS = 160;
    /** So many ticks a neighbour may take to answer. */
    private static final float ANSWER = 30.0F;
    private static final double SPEED = 1.0D;
    private static final double BESIDE = 2.3D;
    private static final int WORKSHOP = 8;
    private static final int STOREYS = 3;
    private static final int SEARCH_DELAY = 6000;
    private static final double NEIGHBOURHOOD = 16.0D;
    /** Closer than this it is at home. */
    private static final double AT_HOME = 6.0D;

    private final RemnantMob remnant;
    /** With whom it talks. */
    @Nullable
    private LivingEntity partner;
    /** Where it goes. */
    @Nullable
    private BlockPos place;
    /** What it does there, or null if it only wants to be there. */
    @Nullable
    private String pose;
    private int until;
    private int nextThought;
    /** The block that it works at. */
    @Nullable
    private BlockPos workplace;
    private int nextSearch;

    RemnantDayGoal(RemnantMob remnant) {
        this.remnant = remnant;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!remnant.isCalm() || remnant.moves().current() != null) return false;
        partner = remnant.getTradingPlayer() != null ? remnant.getTradingPlayer() : remnant.takeGuest();
        if (partner != null) return true;
        if (remnant.tickCount < nextThought) return false;
        nextThought = remnant.tickCount + THINKING + remnant.getRandom().nextInt(THINKING);
        return plan();
    }

    private boolean plan() {
        place = null;
        pose = null;
        double fromHome = remnant.blockPosition().distSqr(remnant.home());
        if (fromHome <= RemnantMob.HOMELAND * RemnantMob.HOMELAND) {
            switch (remnant.partOfDay()) {
                case WORK -> {
                    place = findWorkplace();
                    pose = remnant.isScholar() ? RemnantMob.STUDY : RemnantMob.WORK;
                    if (place != null) return true;
                }
                case VISIT -> {
                    partner = findNeighbour();
                    if (partner != null) return true;
                }
                default -> {}
            }
        }
        place = remnant.home();
        pose = null;
        return fromHome > AT_HOME * AT_HOME;
    }

    /** A block of its trade. It looks for one only now and then, and remembers it. */
    @Nullable
    private BlockPos findWorkplace() {
        Set<Block> tools = tools(remnant.getProfession());
        if (workplace != null && tools.contains(remnant.level().getBlockState(workplace).getBlock())) return workplace;
        if (remnant.tickCount < nextSearch) return null;
        nextSearch = remnant.tickCount + SEARCH_DELAY;
        workplace = null;
        BlockPos home = remnant.home();
        BlockPos corner = home.offset(-WORKSHOP, -STOREYS, -WORKSHOP);
        for (BlockPos pos : BlockPos.betweenClosed(corner, home.offset(WORKSHOP, STOREYS, WORKSHOP))) {
            if (tools.contains(remnant.level().getBlockState(pos).getBlock())
                && (workplace == null || pos.distSqr(home) < workplace.distSqr(home))) workplace = pos.immutable();
        }
        return workplace;
    }

    private static Set<Block> tools(Profession profession) {
        return switch (profession) {
            case FARMER -> Set.of(Blocks.COMPOSTER, Blocks.HAY_BLOCK, Blocks.FARMLAND, Blocks.DECORATED_POT);
            case LIBRARIAN -> Set.of(Blocks.LECTERN, Blocks.BOOKSHELF);
            case PRIEST -> Set.of(Blocks.ENCHANTING_TABLE, Blocks.LECTERN, Blocks.BOOKSHELF);
            case BLACKSMITH, MASTER_BLACKSMITH -> Set.of(Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL,
                Blocks.SMITHING_TABLE, Blocks.GRINDSTONE);
            case BUTCHER -> Set.of(Blocks.SMOKER, Blocks.CAULDRON, Blocks.BREWING_STAND);
            case BANKER -> Set.of(Blocks.LECTERN, Blocks.BARREL, Blocks.CRAFTING_TABLE);
        };
    }

    /** Another remnant that has nothing better to do. */
    @Nullable
    private RemnantMob findNeighbour() {
        List<RemnantMob> free = remnant.level().getEntitiesOfClass(RemnantMob.class,
            remnant.getBoundingBox().inflate(NEIGHBOURHOOD, 6.0D, NEIGHBOURHOOD), other -> other != remnant && other.isFree()
                && other.blockPosition().distSqr(remnant.home()) <= RemnantMob.HOMELAND * RemnantMob.HOMELAND);
        return free.isEmpty() ? null : free.get(remnant.getRandom().nextInt(free.size()));
    }

    @Override
    public void start() {
        if (partner != null) pose = RemnantMob.TALK;
        until = remnant.tickCount + LONGEST_WAY;
        if (partner != null && isThere(partner.position())) begin();
        else walk();
    }

    private void walk() {
        Vec3 way = partner != null ? partner.position() : Vec3.atBottomCenterOf(place);
        remnant.getNavigation().moveTo(way.x, way.y, way.z, SPEED);
    }

    /** Whether it is where it wants to be. A customer comes to it. */
    private boolean isThere(Vec3 spot) {
        if (partner instanceof Player) return true;
        Vec3 way = spot.subtract(remnant.position());
        return way.horizontalDistanceSqr() < BESIDE * BESIDE && Math.abs(way.y) < 2.5D;
    }

    @Override
    public boolean canContinueToUse() {
        if (!remnant.isCalm() || remnant.hasGuest()) return false;
        if (partner instanceof Player || remnant.getTradingPlayer() != null) return partner == remnant.getTradingPlayer();
        return remnant.tickCount < until && (!(partner instanceof RemnantMob other) || other.isCalm() && answers(other));
    }

    private boolean answers(RemnantMob other) {
        return !remnant.moves().is(RemnantMob.TALK) || remnant.moves().time(0.0F) < ANSWER || other.moves().is(RemnantMob.TALK);
    }

    @Override
    public void tick() {
        Vec3 spot = partner != null ? partner.position() : Vec3.atBottomCenterOf(place);
        if (partner != null) remnant.getLookControl().setLookAt(partner, 30.0F, 30.0F);
        if (pose != null && remnant.moves().is(pose)) {
            remnant.face(spot);
        } else if (isThere(spot)) {
            begin();
        } else if (remnant.getNavigation().isDone()) {
            // There is no way, or the neighbour has walked on.
            if (partner != null && remnant.tickCount % 20 < 2) walk();
            else if (partner == null) until = 0;
        }
    }

    /** It has arrived. */
    private void begin() {
        remnant.getNavigation().stop();
        if (pose == null) {
            until = 0;
            return;
        }
        until = remnant.tickCount + LASTS + remnant.getRandom().nextInt(LASTS);
        remnant.moves().start(pose);
        if (partner instanceof RemnantMob other) other.receive(remnant);
    }

    @Override
    public void stop() {
        if (pose != null && remnant.moves().is(pose)) remnant.moves().stop();
        remnant.getNavigation().stop();
        partner = null;
        nextThought = Math.max(nextThought, remnant.tickCount + PAUSE + remnant.getRandom().nextInt(PAUSE));
    }
}
