package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.world.Omothol;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlock;
import com.shinoow.abyssalcraft.content.world.portal.PortalAnchorBlockEntity;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport.WayBack;
import com.shinoow.abyssalcraft.core.world.PortalAnchorIndex;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Sends creatures through portals and back, and lets one fall out of Omothol. */
public final class PortalFixture {

    private PortalFixture() {}

    public static void run(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        ServerLevel wasteland = server.getLevel(ACDimensions.ABYSSAL_WASTELAND);
        BlockPos spawn = LevelCompat.spawnPoint(overworld);
        BlockPos home = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, spawn.offset(24, 0, 24));
        load(overworld, home);
        load(wasteland, home);

        PortalAnchorBlockEntity anchor = travel(overworld, wasteland, home);
        toggle(overworld, home, anchor);
        lifetime(overworld, home);
        fall(server.getLevel(ACDimensions.OMOTHOL), server.getLevel(ACDimensions.DARK_REALM));
        System.out.println("RR_PORTAL_OK");
    }

    /** There, back, and there again: one anchor on each side serves every journey. */
    private static PortalAnchorBlockEntity travel(ServerLevel overworld, ServerLevel wasteland, BlockPos home) {
        PortalAnchorBlock.build(overworld, home, ACDimensions.ABYSSAL_WASTELAND, false);
        require(overworld.getBlockEntity(home) instanceof PortalAnchorBlockEntity built && built.returnsTo(ACDimensions.ABYSSAL_WASTELAND),
            "the anchor is not open");

        Entity first = send(pig(overworld, home), ACDimensions.ABYSSAL_WASTELAND);
        BlockPos arrival = first.blockPosition();
        require(first.level() == wasteland, "the first traveller is not in the wasteland");
        require(wasteland.getBlockEntity(arrival) instanceof PortalAnchorBlockEntity back && back.returnsTo(Level.OVERWORLD),
            "no anchor leads back from " + arrival);
        require(wasteland.noCollision(first), "the first traveller is stuck at " + arrival);
        require(arrival.equals(PortalAnchorIndex.get(wasteland).nearest(arrival, Level.OVERWORLD, 1)), "the anchor is not in the index");

        Entity second = send(pig(overworld, home.offset(40, 0, 0)), ACDimensions.ABYSSAL_WASTELAND);
        require(second.blockPosition().equals(arrival), "a second anchor was built at " + second.blockPosition());
        Entity returned = send(second, Level.OVERWORLD);
        require(returned.level() == overworld && returned.blockPosition().equals(home), "the way back ends at " + returned.blockPosition());
        first.discard();
        returned.discard();
        return (PortalAnchorBlockEntity) overworld.getBlockEntity(home);
    }

    private static void toggle(ServerLevel level, BlockPos pos, PortalAnchorBlockEntity anchor) {
        PortalAnchorIndex index = PortalAnchorIndex.get(level);
        anchor.close();
        require(!anchor.isOpen() && index.nearest(pos, ACDimensions.ABYSSAL_WASTELAND, 1) == null, "the anchor did not close");
        anchor.open(ACDimensions.DREADLANDS);
        require(anchor.returnsTo(ACDimensions.DREADLANDS) && pos.equals(index.nearest(pos, ACDimensions.DREADLANDS, 1)),
            "the anchor did not open to its new destination");
        level.removeBlock(pos, false);
        require(index.nearest(pos, ACDimensions.DREADLANDS, 1) == null, "a broken anchor is still in the index");
    }

    private static void lifetime(ServerLevel level, BlockPos pos) {
        DimensionPortal portal = DimensionPortal.open(MiscEntities.PORTAL.get(), level, pos, ACDimensions.ABYSSAL_WASTELAND);
        for (int tick = 1; tick < DimensionPortal.LIFETIME; tick++) portal.tick();
        require(!portal.isRemoved(), "a portal closed too early");
        CompoundTag saved = EntityDataCompat.save(portal);
        portal.discard();
        DimensionPortal restored = MobSpawnCompat.create(MiscEntities.PORTAL.get(), level);
        EntityDataCompat.load(restored, saved);
        require(restored.getDestination().dimension() == ACDimensions.ABYSSAL_WASTELAND, "a portal forgot its destination");
        restored.tick();
        require(restored.isRemoved(), "a portal forgot its lifetime");
    }

    private static void fall(ServerLevel omothol, ServerLevel darkRealm) {
        BlockPos edge = new BlockPos(8, -1, 8);
        load(omothol, edge);
        load(darkRealm, edge);
        LivingEntity pig = pig(omothol, edge);
        require(Omothol.holds(pig, 0.0F), "Omothol lets a creature teleport");
        pig.checkBelowWorld();
        LivingEntity fallen = darkRealm.getEntitiesOfClass(Pig.class, pig.getBoundingBox().inflate(16.0D, 512.0D, 16.0D))
            .stream().findFirst().orElse(null);
        require(fallen != null, "a creature that fell out of Omothol is not in the Dark Realm");
        require(darkRealm.noCollision(fallen) && !darkRealm.getBlockState(fallen.blockPosition().below()).isAir(),
            "a creature that fell out of Omothol has no ground at " + fallen.blockPosition());
        require(!Omothol.holds(fallen, 0.0F), "the Dark Realm keeps creatures from teleporting");
        fallen.discard();
    }

    private static Entity send(Entity entity, ResourceKey<Level> destination) {
        Entity arrived = DimensionTeleport.throughPortal(entity, destination, WayBack.ANCHOR);
        require(arrived != null, "a creature did not leave for " + ACRef.of(destination));
        return arrived;
    }

    private static LivingEntity pig(ServerLevel level, BlockPos pos) {
        LivingEntity pig = MobSpawnCompat.create(EntityType.PIG, level);
        pig.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        require(level.addFreshEntity(pig), "a creature did not appear at " + pos);
        return pig;
    }

    /** Creatures wait for chunks, and none load while this runs. */
    private static void load(ServerLevel level, BlockPos pos) {
        LevelCompat.requestChunks(level, pos);
        LevelCompat.loadChunks(level, pos, 5);
    }

    private static void require(boolean condition, String problem) {
        if (!condition) throw new IllegalStateException("RR_PORTAL_FAIL " + problem);
    }
}
