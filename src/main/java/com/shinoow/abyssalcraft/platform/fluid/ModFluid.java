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

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.ForgeRegistries;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
*///?}

/** A fluid with everything that belongs to it: its type, source, flowing form, block and bucket. */
public final class ModFluid {

    public static final ModRegistrar<FluidType> TYPES = ModRegistrar.of(
        //? if forge {
        ForgeRegistries.Keys.FLUID_TYPES, ModInfo.MOD_ID);
        //?} else {
        /*NeoForgeRegistries.Keys.FLUID_TYPES, ModInfo.MOD_ID);
        *///?}
    public static final ModRegistrar<Fluid> FLUIDS = ModRegistrar.of(Registries.FLUID, ModInfo.MOD_ID);
    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    private final String name;
    private final int light;
    private final Supplier<FluidType> type;
    private final Supplier<Fluid> source;
    private final Supplier<Fluid> flowing;
    private final Supplier<LiquidBlock> block;
    private final Supplier<Item> bucket;

    /** Registers the fluid under {@code name}; it flows like water and gives off {@code light}. */
    public ModFluid(String name, MapColor color, int light, BiFunction<FlowingFluid, BlockBehaviour.Properties, LiquidBlock> block) {
        this.name = name;
        this.light = light;
        this.type = TYPES.register(name, this::createType);
        this.source = FLUIDS.register(name, () -> createFluid(true));
        this.flowing = FLUIDS.register("flowing_" + name, () -> createFluid(false));
        this.block = BLOCKS.register(name, () -> block.apply((FlowingFluid) source().get(),
            BlockFactory.properties().mapColor(color).replaceable().noCollission().strength(100.0F).noLootTable().liquid()
                .lightLevel(state -> light)));
        this.bucket = ITEMS.register(name + "_bucket", () ->
            new BucketItem(source().get(), ItemCompat.properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    }

    public Supplier<Fluid> source() {
        return source;
    }

    public LiquidBlock block() {
        return block.get();
    }

    public Item bucket() {
        return bucket.get();
    }

    /** Whether {@code fluid} is this one, still or flowing. */
    public boolean is(Fluid fluid) {
        return fluid == source.get() || fluid == flowing.get();
    }

    private FluidType createType() {
        ResourceLocation still = ACRef.id("block/" + name + "_still");
        ResourceLocation flow = ACRef.id("block/" + name + "_flow");
        return new FluidType(FluidType.Properties.create().descriptionId("fluid." + ModInfo.MOD_ID + "." + name)
            .canConvertToSource(true).canSwim(true).canDrown(true).lightLevel(light).density(1000).viscosity(1000)) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override public ResourceLocation getStillTexture() { return still; }
                    @Override public ResourceLocation getFlowingTexture() { return flow; }
                });
            }
        };
    }

    private Fluid createFluid(boolean isSource) {
        //? if forge {
        ForgeFlowingFluid.Properties properties = new ForgeFlowingFluid.Properties(type, source, flowing)
            .block(block).bucket(bucket).slopeFindDistance(4).levelDecreasePerBlock(1)
            .explosionResistance(500.0F).tickRate(5);
        return isSource ? new ForgeFlowingFluid.Source(properties) : new ForgeFlowingFluid.Flowing(properties);
        //?} else {
        /*BaseFlowingFluid.Properties properties = new BaseFlowingFluid.Properties(type, source, flowing)
            .block(block).bucket(bucket).slopeFindDistance(4).levelDecreasePerBlock(1)
            .explosionResistance(500.0F).tickRate(5);
        return isSource ? new BaseFlowingFluid.Source(properties) : new BaseFlowingFluid.Flowing(properties);
        *///?}
    }

    //? if neoforge {
    /*/^* Lets pipes and tanks fill and empty the buckets; Forge does this by itself. ^/
    public static void attach(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> ITEMS.entries().forEach(bucket ->
            event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ignored) -> new FluidBucketWrapper(stack),
                bucket.get())));
    }
    *///?}
}
