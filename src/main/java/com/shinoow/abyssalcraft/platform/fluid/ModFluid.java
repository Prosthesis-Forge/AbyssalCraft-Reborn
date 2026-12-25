package com.shinoow.abyssalcraft.platform.fluid;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

//? if <26.1 {
import java.util.function.Consumer;
//?}

//? if forge {
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.ForgeRegistries;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
*///?}

//? if neoforge && <26.4 {
/*import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
*///?}

//? if >=26.1 {
/*import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
*///?} else if >=1.21 {
/*import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
*///?}

//? if >=26.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
*///?}

/** A fluid with everything that belongs to it: its type, source, flowing form, block and bucket. */
public final class ModFluid {

    //? if forge {
    private static final ModRegistrar<FluidType> TYPES = ModRegistrar.of(ForgeRegistries.Keys.FLUID_TYPES, ModInfo.MOD_ID);
    //?} else if <26.4 {
    /*private static final ModRegistrar<FluidType> TYPES = ModRegistrar.of(NeoForgeRegistries.Keys.FLUID_TYPES, ModInfo.MOD_ID);
    *///?}
    public static final ModRegistrar<Fluid> FLUIDS = ModRegistrar.of(Registries.FLUID, ModInfo.MOD_ID);
    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    private static final List<ModFluid> ALL = new ArrayList<>();

    private final String name;
    private final int light;
    //? if <26.4 {
    private final Supplier<FluidType> type;
    //?}
    private final Supplier<Fluid> source;
    private final Supplier<Fluid> flowing;
    private final Supplier<LiquidBlock> block;
    private final Supplier<Item> bucket;

    /** Registers the fluid under {@code name}; it flows like water and gives off {@code light}. */
    public ModFluid(String name, MapColor color, int light, BiFunction<FlowingFluid, BlockBehaviour.Properties, LiquidBlock> block) {
        this.name = name;
        this.light = light;
        //? if >=26.4 {
        /*this.source = FLUIDS.register(name, Liquid::new);
        this.flowing = source;
        *///?} else {
        this.type = TYPES.register(name, this::createType);
        this.source = FLUIDS.register(name, () -> createFluid(true));
        this.flowing = FLUIDS.register("flowing_" + name, () -> createFluid(false));
        //?}
        this.block = BLOCKS.register(name, () -> block.apply((FlowingFluid) source().get(),
            BlockFactory.properties().mapColor(color).replaceable().noCollission().strength(100.0F).noLootTable().liquid()
                .lightLevel(state -> light)));
        this.bucket = ITEMS.register(name + "_bucket", () ->
            new BucketItem(source().get(), ItemCompat.properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        ALL.add(this);
    }

    /** Every fluid of the mod. */
    public static List<ModFluid> all() {
        return ALL;
    }

    public ResourceLocation stillTexture() {
        return ACRef.id("block/" + name + "_still");
    }

    public ResourceLocation flowingTexture() {
        return ACRef.id("block/" + name + "_flow");
    }

    public Supplier<Fluid> source() {
        return source;
    }

    /** The fluid as it flows. From 26.4 on it is the same as the source. */
    public Supplier<Fluid> flowing() {
        return flowing;
    }

    public LiquidBlock block() {
        return block.get();
    }

    public Item bucket() {
        return bucket.get();
    }

    /** Lets the fluids register with the game. */
    public static void register(IEventBus modBus) {
        //? if <26.4 {
        TYPES.attach(modBus);
        //?}
    }

    /** Whether {@code fluid} is this one, still or flowing. */
    public boolean is(Fluid fluid) {
        return fluid == source.get() || fluid == flowing.get();
    }

    //? if <26.4 {
    private FluidType createType() {
        return new FluidType(FluidType.Properties.create().descriptionId("fluid." + ModInfo.MOD_ID + "." + name)
            .canConvertToSource(true).canSwim(true).canDrown(true).lightLevel(light).density(1000).viscosity(1000)
            /*? if >=26.1 {*//*.isWaterLike(true)*//*?}*/) {
            //? if <26.1 {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override public ResourceLocation getStillTexture() { return stillTexture(); }
                    @Override public ResourceLocation getFlowingTexture() { return flowingTexture(); }
                });
            }
            //?}
        };
    }
    //?}

    //? if forge {
    private Fluid createFluid(boolean isSource) {
        ForgeFlowingFluid.Properties properties = new ForgeFlowingFluid.Properties(type, source, flowing)
            .block(block).bucket(bucket).slopeFindDistance(4).levelDecreasePerBlock(1)
            .explosionResistance(500.0F).tickRate(5);
        return isSource ? new ForgeFlowingFluid.Source(properties) : new ForgeFlowingFluid.Flowing(properties);
    }
    //?} else if <26.4 {
    /*private Fluid createFluid(boolean isSource) {
        BaseFlowingFluid.Properties properties = new BaseFlowingFluid.Properties(type, source, flowing)
            .block(block).bucket(bucket).slopeFindDistance(4).levelDecreasePerBlock(1)
            .explosionResistance(500.0F).tickRate(5);
        return isSource ? new BaseFlowingFluid.Source(properties) : new BaseFlowingFluid.Flowing(properties);
    }
    *///?} else {
    /*private final class Liquid extends BaseFlowingFluid {

        private Liquid() {
            super(Fluid.Properties.of().descriptionId("fluid." + ModInfo.MOD_ID + "." + name).bucketItem(ResourceKey.create(Registries.ITEM, ACRef.id(name + "_bucket")))
                .soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(500.0F).fallDistanceMultiplier(0.5F).drag(0.8F).pathfindable(), block);
        }

        @Override
        protected boolean canConvertToSource(ServerLevel level) {
            return true;
        }

        @Override
        public double getFlowScale(Level level) {
            return Fluids.WATER.getFlowScale(level);
        }
    }
    *///?}

    //? if neoforge {
    /*/^* Lets pipes and tanks fill and empty the buckets; Forge does this by itself. ^/
    public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> ITEMS.entries().forEach(bucket ->
            event.registerItem(
                /^? if >=26.1 {^//^Capabilities.Fluid.ITEM, (stack, access) -> new BucketResourceHandler(access)^//^?} else {^/Capabilities.FluidHandler.ITEM, (stack, ignored) -> new FluidBucketWrapper(stack)/^?}^/,
                bucket.get())));
    }
    *///?}
}
