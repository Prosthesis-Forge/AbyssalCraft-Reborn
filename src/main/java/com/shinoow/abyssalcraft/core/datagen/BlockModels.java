package com.shinoow.abyssalcraft.core.datagen;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/**
 * Writes the block states, the models and the item model of blocks. Models are named after their block; textures and
 * models without a namespace are those of the mod, under {@code block/}.
 */
public final class BlockModels {

    private static final int VARIANTS = 3;

    private final Datagen.Sink sink;

    public BlockModels(Datagen.Sink sink) {
        this.sink = sink;
    }

    private enum RenderType { CUTOUT, TRANSLUCENT }

    /** A model as a block state shows it: turned, and picked at random by weight. */
    private record Placed(String model, int x, int y, boolean uvlock, int weight) {

        Placed(String model) {
            this(model, 0, 0, false, 1);
        }

        Placed(String model, int x, int y) {
            this(model, x, y, false, 1);
        }

        JsonObject json() {
            JsonObject json = Json.object("model", model);
            if (x != 0) json.addProperty("x", x);
            if (y != 0) json.addProperty("y", y);
            if (uvlock) json.addProperty("uvlock", true);
            if (weight != 1) json.addProperty("weight", weight);
            return json;
        }
    }

    /** A cube with one texture on every side. */
    public void cube(Block block, String texture) {
        simple(block, cubeAll(name(block), texture));
    }

    /** A cube that has no item. */
    public void cubeWithoutItem(Block block, String texture) {
        states(block, cubeAll(name(block), texture));
    }

    public void translucentCube(Block block, String texture) {
        simple(block, model(RenderType.TRANSLUCENT, name(block), "minecraft:block/cube_all", "all", texture));
    }

    /** A cube with one texture around its sides and another at its ends. */
    public void column(Block block, String side, String end) {
        simple(block, model(name(block), "minecraft:block/cube_column", "side", side, "end", end));
    }

    /** A column that lies along any axis. */
    public void pillar(RotatedPillarBlock block, String side, String end) {
        axis(block, model(name(block), "minecraft:block/cube_column", "side", side, "end", end));
    }

    /** A log whose sides carry a second, partly transparent texture. */
    public void layeredPillar(RotatedPillarBlock block, String side, String end, String overlay) {
        axis(block, model(RenderType.CUTOUT, name(block), "darklands_oak_log_layered",
            "side", side, "end", end, "overlay", overlay, "particle", side));
    }

    public void leaves(Block block, String texture) {
        simple(block, model(name(block), "minecraft:block/leaves", "all", texture));
    }

    /** A plant of two crossed planes, with a flat item. */
    public void cross(Block block, String texture) {
        states(block, model(RenderType.CUTOUT, name(block), "minecraft:block/cross", "cross", texture));
        flatItem(name(block), "block/" + texture);
    }

    /** A block that shows a model written by hand. */
    public void shared(Block block, String model) {
        simple(block, block(model));
    }

    /** A block that shows a model written by hand and faces the player who placed it. */
    public void sharedFacing(Block block, String model) {
        sharedFacing(block, state -> model);
        item(block, block(model));
    }

    /** The same for a block that shows several models, and whose item has a model of its own written by hand. */
    public void sharedFacing(Block block, Function<BlockState, String> model) {
        variants(block, state -> new Placed(block(model.apply(state)), 0,
            turn(state.getValue(BlockStateProperties.HORIZONTAL_FACING), 180)));
    }

    /** A block with the shape of a model written by hand and the given textures. */
    public void shaped(Block block, String parent, String... textures) {
        simple(block, model(name(block), parent, textures));
    }

    public void shapedCutout(Block block, String parent, String... textures) {
        simple(block, model(RenderType.CUTOUT, name(block), parent, textures));
    }

    /** A cutout block with the shape of a model written by hand that points in any of the six directions. */
    public void pointing(Block block, String parent, String... textures) {
        String model = model(RenderType.CUTOUT, name(block), parent, textures);
        variants(block, state -> {
            Direction facing = state.getValue(BlockStateProperties.FACING);
            return facing.getAxis().isVertical() ? new Placed(model, facing == Direction.DOWN ? 180 : 0, 0)
                : new Placed(model, 90, turn(facing, 180));
        });
        item(block, model);
    }

    /** A block with one model for each value of a flag. */
    public void either(Block block, Property<Boolean> flag, String unset, String set) {
        variants(block, state -> new Placed(state.getValue(flag) ? set : unset));
        item(block, unset);
    }

    public void slab(SlabBlock block, String texture) {
        slab(block, texture, texture, texture, cubeAll(name(block) + "_double", texture));
    }

    /** A slab whose sides differ from its faces. */
    public void slab(SlabBlock block, String side, String bottom, String top) {
        slab(block, side, bottom, top, model(name(block) + "_double", "minecraft:block/cube_bottom_top",
            "side", side, "bottom", bottom, "top", top));
    }

    private void slab(SlabBlock block, String side, String bottom, String top, String doubled) {
        String lower = faces(name(block), "slab", side, bottom, top);
        String upper = faces(name(block) + "_top", "slab_top", side, bottom, top);
        variants(block, state -> new Placed(bySlabType(state, lower, upper, doubled)), SlabBlock.WATERLOGGED);
        item(block, lower);
    }

    /** A slab that picks one of three textures at random. */
    public void weightedSlab(SlabBlock block, String textures) {
        List<String> lower = each(textures, (suffix, texture) -> faces(name(block) + suffix, "slab", texture));
        List<String> upper = each(textures, (suffix, texture) -> faces(name(block) + "_top" + suffix, "slab_top", texture));
        List<String> doubled = each(textures, (suffix, texture) -> cubeAll(name(block) + "_double" + suffix, texture));
        weightedVariants(block, state -> weighted(bySlabType(state, lower, upper, doubled), 0, 0, false),
            SlabBlock.WATERLOGGED);
        item(block, lower.get(0));
    }

    public void stairs(StairBlock block, String texture) {
        String straight = faces(name(block), "stairs", texture);
        String inner = faces(name(block) + "_inner", "inner_stairs", texture);
        String outer = faces(name(block) + "_outer", "outer_stairs", texture);
        weightedVariants(block, state -> stair(state, List.of(straight), List.of(inner), List.of(outer)),
            StairBlock.WATERLOGGED);
        item(block, straight);
    }

    /** Stairs that pick one of three textures at random. */
    public void weightedStairs(StairBlock block, String textures) {
        List<String> straight = each(textures, (suffix, texture) -> faces(name(block) + suffix, "stairs", texture));
        List<String> inner = each(textures, (suffix, texture) -> faces(name(block) + "_inner" + suffix, "inner_stairs", texture));
        List<String> outer = each(textures, (suffix, texture) -> faces(name(block) + "_outer" + suffix, "outer_stairs", texture));
        weightedVariants(block, state -> stair(state, straight, inner, outer), StairBlock.WATERLOGGED);
        item(block, straight.get(0));
    }

    public void wall(WallBlock block, String texture) {
        String post = model(name(block) + "_post", "minecraft:block/template_wall_post", "wall", texture);
        String side = model(name(block) + "_side", "minecraft:block/template_wall_side", "wall", texture);
        String tall = model(name(block) + "_side_tall", "minecraft:block/template_wall_side_tall", "wall", texture);
        JsonArray parts = new JsonArray();
        parts.add(part(new Placed(post), "up", "true"));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            int turn = turn(direction, 180);
            parts.add(part(new Placed(side, 0, turn, true, 1), direction.getName(), "low"));
            parts.add(part(new Placed(tall, 0, turn, true, 1), direction.getName(), "tall"));
        }
        sink.json(Datagen.Kind.BLOCKSTATE, name(block), Json.object("multipart", parts));
        item(block, model(name(block) + "_inventory", "minecraft:block/wall_inventory", "wall", texture));
    }

    public void fence(FenceBlock block, String texture) {
        String post = model(name(block) + "_post", "minecraft:block/fence_post", "texture", texture);
        String side = model(name(block) + "_side", "minecraft:block/fence_side", "texture", texture);
        JsonArray parts = new JsonArray();
        parts.add(Json.object("apply", new Placed(post).json()));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            parts.add(part(new Placed(side, 0, turn(direction, 180), true, 1), direction.getName(), "true"));
        }
        sink.json(Datagen.Kind.BLOCKSTATE, name(block), Json.object("multipart", parts));
        item(block, model(name(block) + "_inventory", "minecraft:block/fence_inventory", "texture", texture));
    }

    public void fenceGate(FenceGateBlock block, String texture) {
        String closed = model(name(block), "minecraft:block/template_fence_gate", "texture", texture);
        String open = model(name(block) + "_open", "minecraft:block/template_fence_gate_open", "texture", texture);
        String wall = model(name(block) + "_wall", "minecraft:block/template_fence_gate_wall", "texture", texture);
        String wallOpen = model(name(block) + "_wall_open", "minecraft:block/template_fence_gate_wall_open", "texture", texture);
        variants(block, state -> {
            boolean opened = state.getValue(FenceGateBlock.OPEN);
            String model = state.getValue(FenceGateBlock.IN_WALL) ? opened ? wallOpen : wall : opened ? open : closed;
            return new Placed(model, 0, turn(state.getValue(FenceGateBlock.FACING), 0), true, 1);
        }, FenceGateBlock.POWERED);
        item(block, closed);
    }

    public void button(ButtonBlock block, String texture) {
        String released = model(name(block), "minecraft:block/button", "texture", texture);
        String pressed = model(name(block) + "_pressed", "minecraft:block/button_pressed", "texture", texture);
        variants(block, state -> {
            AttachFace face = state.getValue(ButtonBlock.FACE);
            int x = face == AttachFace.FLOOR ? 0 : face == AttachFace.WALL ? 90 : 180;
            int y = turn(state.getValue(ButtonBlock.FACING), face == AttachFace.CEILING ? 0 : 180);
            return new Placed(state.getValue(ButtonBlock.POWERED) ? pressed : released, x, y, face == AttachFace.WALL, 1);
        });
        item(block, model(name(block) + "_inventory", "minecraft:block/button_inventory", "texture", texture));
    }

    public void pressurePlate(PressurePlateBlock block, String texture) {
        String up = model(name(block), "minecraft:block/pressure_plate_up", "texture", texture);
        String down = model(name(block) + "_down", "minecraft:block/pressure_plate_down", "texture", texture);
        variants(block, state -> new Placed(state.getValue(PressurePlateBlock.POWERED) ? down : up));
        item(block, up);
    }

    /** A door, with the flat item texture {@code item/<name>}. */
    public void door(DoorBlock block, String bottom, String top) {
        variants(block, state -> {
            boolean open = state.getValue(DoorBlock.OPEN);
            boolean right = state.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT;
            String half = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? "bottom" : "top";
            String shape = "_" + half + (right ? "_right" : "_left") + (open ? "_open" : "");
            int y = turn(state.getValue(DoorBlock.FACING), 90 + (open ? right ? 270 : 90 : 0));
            return new Placed(block(name(block) + shape), 0, y);
        }, DoorBlock.POWERED);
        for (String half : List.of("bottom", "top")) {
            for (String side : List.of("_left", "_right", "_left_open", "_right_open")) {
                model(RenderType.CUTOUT, name(block) + "_" + half + side, "minecraft:block/door_" + half + side,
                    "bottom", bottom, "top", top);
            }
        }
        flatItem(name(block), "item/" + name(block));
    }

    /** One model whatever the state, which the item shows as well. */
    private void simple(Block block, String model) {
        states(block, model);
        item(block, model);
    }

    /** A block that shows a model for each value of a property. */
    public <T extends Comparable<T>> void byValue(Block block, Property<T> property, Function<T, String> model) {
        variants(block, state -> new Placed(model.apply(state.getValue(property))));
    }

    private void states(Block block, String model) {
        sink.json(Datagen.Kind.BLOCKSTATE, name(block), Json.object("variants", Json.object("", new Placed(model).json())));
    }

    private void axis(RotatedPillarBlock block, String model) {
        variants(block, state -> switch (state.getValue(RotatedPillarBlock.AXIS)) {
            case X -> new Placed(model, 90, 90);
            case Y -> new Placed(model);
            case Z -> new Placed(model, 90, 0);
        });
        item(block, model);
    }

    private void variants(Block block, Function<BlockState, Placed> model, Property<?>... ignored) {
        weightedVariants(block, state -> List.of(model.apply(state)), ignored);
    }

    /** One variant for each state, leaving out the properties that change nothing. */
    private void weightedVariants(Block block, Function<BlockState, List<Placed>> models, Property<?>... ignored) {
        List<Property<?>> skipped = Arrays.asList(ignored);
        JsonObject variants = new JsonObject();
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            String key = state.getProperties().stream().filter(property -> !skipped.contains(property))
                .map(property -> property.getName() + "=" + value(state, property)).sorted().collect(Collectors.joining(","));
            if (variants.has(key)) continue;
            List<Placed> placed = models.apply(state);
            variants.add(key, placed.size() == 1 ? placed.get(0).json()
                : Json.array(placed.stream().map(Placed::json).toArray(JsonElement[]::new)));
        }
        sink.json(Datagen.Kind.BLOCKSTATE, name(block), Json.object("variants", variants));
    }

    private static <T extends Comparable<T>> String value(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    private static JsonObject part(Placed placed, String property, String value) {
        return Json.object("apply", placed.json(), "when", Json.object(property, value));
    }

    private static <T> T bySlabType(BlockState state, T lower, T upper, T doubled) {
        SlabType type = state.getValue(SlabBlock.TYPE);
        return type == SlabType.BOTTOM ? lower : type == SlabType.TOP ? upper : doubled;
    }

    private static List<Placed> stair(BlockState state, List<String> straight, List<String> inner, List<String> outer) {
        StairsShape shape = state.getValue(StairBlock.SHAPE);
        boolean top = state.getValue(StairBlock.HALF) == Half.TOP;
        int y = 90;
        if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) y += 270;
        if (shape != StairsShape.STRAIGHT && top) y += 90;
        y = turn(state.getValue(StairBlock.FACING), y);
        List<String> models = switch (shape) {
            case STRAIGHT -> straight;
            case INNER_LEFT, INNER_RIGHT -> inner;
            case OUTER_LEFT, OUTER_RIGHT -> outer;
        };
        return weighted(models, top ? 180 : 0, y, top || y != 0);
    }

    /** The first model comes up twice as often as each of the others. */
    private static List<Placed> weighted(List<String> models, int x, int y, boolean uvlock) {
        return models.stream()
            .map(model -> new Placed(model, x, y, uvlock, models.size() > 1 && model.equals(models.get(0)) ? 2 : 1)).toList();
    }

    private interface Variant {
        String model(String suffix, String texture);
    }

    /** The models of the textures {@code <textures>_1} to {@code _3}. */
    private static List<String> each(String textures, Variant variant) {
        return IntStream.rangeClosed(1, VARIANTS)
            .mapToObj(index -> variant.model(index == 1 ? "" : "_" + index, textures + "_" + index)).toList();
    }

    private static int turn(Direction facing, int offset) {
        return ((int) facing.toYRot() + offset) % 360;
    }

    private String cubeAll(String name, String texture) {
        return model(name, "minecraft:block/cube_all", "all", texture);
    }

    private String faces(String name, String shape, String texture) {
        return faces(name, shape, texture, texture, texture);
    }

    private String faces(String name, String shape, String side, String bottom, String top) {
        return model(name, "minecraft:block/" + shape, "side", side, "bottom", bottom, "top", top);
    }

    /**
     * Writes the model {@code block/<name>} with the shape of {@code parent}, and gives back its id. The textures are
     * pairs of a slot and a texture.
     */
    public String model(String name, String parent, String... textures) {
        return model(null, name, parent, textures);
    }

    private String model(RenderType renderType, String name, String parent, String... textures) {
        JsonObject slots = new JsonObject();
        for (int index = 0; index < textures.length; index += 2) slots.addProperty(textures[index], block(textures[index + 1]));
        JsonObject json = Json.object("parent", block(parent), "textures", slots);
        if (renderType != null) json.addProperty("render_type", renderType.name().toLowerCase(Locale.ROOT));
        sink.json(Datagen.Kind.MODEL, "block/" + name, json);
        return block(name);
    }

    private void item(Block block, String model) {
        sink.json(Datagen.Kind.MODEL, "item/" + name(block), Json.object("parent", model));
    }

    private void flatItem(String name, String texture) {
        sink.json(Datagen.Kind.MODEL, "item/" + name, Json.object("parent", "minecraft:item/generated",
            "textures", Json.object("layer0", Datagen.id(texture))));
    }

    private static String block(String name) {
        return name.indexOf(':') < 0 ? Datagen.id("block/" + name) : name;
    }

    /** The name of a block, which its models share. */
    public static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }
}
