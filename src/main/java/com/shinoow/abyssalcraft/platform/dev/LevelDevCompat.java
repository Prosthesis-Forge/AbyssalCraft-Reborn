package com.shinoow.abyssalcraft.platform.dev;

import com.shinoow.abyssalcraft.core.ModInfo;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

//? if >=1.21 {
/*import net.minecraft.nbt.NbtAccounter;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.entity.InsideBlockEffectApplier;
*///?}

//? if >=26.1 && <26.4 {
/*import net.minecraft.world.item.crafting.RecipeType;
*///?}

//? if >=26.4 {
/*import net.minecraft.core.component.DataComponents;
*///?}

/** Sets the time and the rules of a world in which something is checked. */
public final class LevelDevCompat {

    private LevelDevCompat() {}

    public static long dayTime(ServerLevel level) {
        //? if >=26.1 {
        /*return level.getDefaultClockTime();
        *///?} else {
        return level.getDayTime();
        //?}
    }

    public static void setDayTime(ServerLevel level, long time) {
        //? if >=26.1 {
        /*level.dimensionType().defaultClock().ifPresent(clock -> level.clockManager().setTotalTicks(clock, time));
        *///?} else {
        level.setDayTime(time);
        //?}
    }

    /** Whether it rains, or begins to. */
    public static boolean isRaining(ServerLevel level) {
        //? if >=26.1 {
        /*return level.getWeatherData().isRaining();
        *///?} else {
        return level.getLevelData().isRaining();
        //?}
    }

    /** Whether an item burns in a furnace. */
    public static boolean isFuel(ServerLevel level, ItemStack stack) {
        //? if >=26.4 {
        /*return stack.has(DataComponents.COOKING_FUEL);
        *///?} else if >=26.1 {
        /*return stack.getBurnTime(RecipeType.SMELTING, level.fuelValues()) > 0;
        *///?} else {
        return AbstractFurnaceBlockEntity.isFuel(stack);
        //?}
    }

    /** Lets a block notice an entity that touches it. */
    public static void touch(ServerLevel level, BlockPos pos, Entity entity) {
        level.getBlockState(pos).entityInside(level, pos, entity/*? if >=26.1 {*//*, InsideBlockEffectApplier.NOOP, true*//*?}*/);
    }

    /** Stops the time and the weather, and lets no creatures appear. */
    public static void freeze(MinecraftServer server) {
        GameRules rules = server.getGameRules();
        //? if >=26.1 {
        /*rules.set(GameRules.ADVANCE_TIME, false, server);
        rules.set(GameRules.ADVANCE_WEATHER, false, server);
        rules.set(GameRules.SPAWN_MOBS, false, server);
        *///?} else {
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        //?}
    }

    /** The structure templates of the mod whose data have the form of another version. */
    public static List<ResourceLocation> oldTemplates(MinecraftServer server) {
        int current = SharedConstants.getCurrentVersion()./*? if >=26.1 {*//*dataVersion().version*//*?} else {*/getDataVersion().getVersion/*?}*/();
        List<ResourceLocation> old = new ArrayList<>();
        var templates = server.getResourceManager().listResources(/*? if >=1.21 {*//*"structure"*//*?} else {*/"structures"/*?}*/,
            path -> path.getNamespace().equals(ModInfo.MOD_ID));
        if (templates.isEmpty()) throw new IllegalStateException("There are no structure templates");
        templates.forEach((path, template) -> {
            try (InputStream in = template.open()) {
                CompoundTag tag = NbtIo.readCompressed(in/*? if >=1.21 {*//*, NbtAccounter.unlimitedHeap()*//*?}*/);
                if (NbtUtils.getDataVersion(tag, 0) != current) old.add(path);
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        });
        return old;
    }
}
