package com.shinoow.abyssalcraft.platform.recipe;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

//? if forge {
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.FriendlyByteBuf;
//?} else {
/*import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
*///?}

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.Platform;
import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
*///?}

/** One kind of data recipes. A single codec says how they are written, in the files as well as on the way to the clients. */
public final class RecipeKind<R extends DataRecipe> {

    /** A recipe with its id. */
    public record Entry<R extends DataRecipe>(ResourceLocation id, R recipe) {}

    //? if >=26.1 {
    /*private static final List<RecipeKind<?>> ALL = new ArrayList<>();
    /^* What the server has sent to this client. ^/
    private static RecipeMap received = RecipeMap.EMPTY;
    *///?}

    private final String name;
    private final Supplier<RecipeType<R>> type;
    private final Supplier<RecipeSerializer<R>> serializer;

    public RecipeKind(ModRegistrar<RecipeType<?>> types, ModRegistrar<RecipeSerializer<?>> serializers, String name,
                      Function<RecipeKind<R>, MapCodec<R>> codec) {
        this.name = name;
        this.type = types.register(name, () -> RecipeType.simple(ACRef.id(name)));
        this.serializer = serializers.register(name, () -> serializer(codec.apply(this)));
        //? if >=26.1 {
        /*ALL.add(this);
        *///?}
    }

    public String name() {
        return name;
    }

    RecipeType<R> type() {
        return type.get();
    }

    RecipeSerializer<R> serializer() {
        return serializer.get();
    }

    /** Lets the server send the recipes to the clients. Before 26.1 the game itself sends all recipes. */
    public static void attach() {
        //? if >=26.1 {
        /*NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> {
            ALL.forEach(kind -> event.sendRecipes(kind.type()));
            // The Necronomicon shows how things are crafted.
            event.sendRecipes(RecipeType.CRAFTING);
        });
        if (Platform.isPhysicalClient()) {
            NeoForge.EVENT_BUS.addListener((RecipesReceivedEvent event) -> received = event.getRecipeMap());
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> received = RecipeMap.EMPTY);
        }
        *///?}
    }

    /** Another object after every loading of the recipes, so whoever remembers a recipe can tell that it is out of date. */
    public static Object source(Level level) {
        //? if >=26.1 {
        /*return level instanceof ServerLevel server ? server.recipeAccess() : received;
        *///?} else {
        return level.getRecipeManager();
        //?}
    }

    //? if >=26.1 {
    /*/^* The recipes as far as this side knows them. ^/
    static RecipeMap recipes(Level level) {
        return level instanceof ServerLevel server ? server.recipeAccess().recipeMap() : received;
    }
    *///?}

    public List<Entry<R>> entries(Level level) {
        //? if >=26.1 {
        /*return recipes(level).byType(type()).stream().map(holder -> new Entry<>(holder.id().identifier(), holder.value())).toList();
        *///?} else if >=1.21 {
        /*return level.getRecipeManager().getAllRecipesFor(type()).stream()
            .map(holder -> new Entry<>(holder.id(), holder.value())).toList();
        *///?} else {
        return level.getRecipeManager().getAllRecipesFor(type()).stream().map(recipe -> new Entry<>(recipe.id, recipe)).toList();
        //?}
    }

    public List<R> all(Level level) {
        return entries(level).stream().map(Entry::recipe).toList();
    }

    /** The first recipe that passes the test. */
    public Optional<Entry<R>> find(Level level, Predicate<R> test) {
        return entries(level).stream().filter(entry -> test.test(entry.recipe())).findFirst();
    }

    //? if forge {
    private static <R extends DataRecipe> RecipeSerializer<R> serializer(MapCodec<R> fields) {
        Codec<R> codec = fields.codec();
        return new RecipeSerializer<>() {
            @Override
            public R fromJson(ResourceLocation id, JsonObject json) {
                return named(id, codec.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> {
                    throw new JsonParseException(error);
                }));
            }

            @Override
            public R fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
                return named(id, buffer.readJsonWithCodec(codec));
            }

            @Override
            public void toNetwork(FriendlyByteBuf buffer, R recipe) {
                buffer.writeJsonWithCodec(codec, recipe);
            }

            private R named(ResourceLocation id, R recipe) {
                recipe.id = id;
                return recipe;
            }
        };
    }
    //?} else {
    /*static <R extends Recipe<?>> RecipeSerializer<R> serializer(MapCodec<R> codec) {
        StreamCodec<RegistryFriendlyByteBuf, R> stream = ByteBufCodecs.fromCodecWithRegistries(codec.codec());
        //? if >=26.1 {
        /^return new RecipeSerializer<>(codec, stream);
        ^///?} else {
        return new RecipeSerializer<>() {
            @Override
            public MapCodec<R> codec() {
                return codec;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, R> streamCodec() {
                return stream;
            }
        };
        //?}
    }
    *///?}
}
