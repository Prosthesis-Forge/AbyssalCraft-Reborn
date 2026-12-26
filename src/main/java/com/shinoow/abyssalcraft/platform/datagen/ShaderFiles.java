package com.shinoow.abyssalcraft.platform.datagen;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Writes the shader programs. What they draw is in {@code shaders/include}, the same for all versions: a function
 * {@code sky} for each dimension, {@code skin} for each way to draw creatures, and one for each effect. The frame around
 * it differs.
 */
final class ShaderFiles {

    private static final String SHADERS = "assets/abyssalcraft/shaders/";
    private static final String EXTENSION = ".glsl";
    private static final String PORTAL = "portal_";
    private static final String ELSEWHERE = "elsewhere";

    //? if >=26.4 {
    /*private static final String START = "#version 330\n#extension GL_ARB_separate_shader_objects : require\n\n";
    private static final String IMPORT = "#include";
    *///?} else if >=26.1 {
    /*private static final String START = "#version 330\n\n";
    private static final String IMPORT = "#moj_import";
    *///?} else {
    private static final String START = "#version 150\n\n";
    private static final String IMPORT = "#moj_import";
    //?}

    private static final String MATRICES = given("dynamictransforms", "uniform mat4 ModelViewMat;")
        + given("projection", "uniform mat4 ProjMat;");
    private static final String TIME = given("globals", "uniform float GameTime;");
    private static final String FOG = given("fog", "#moj_import <fog.glsl>\nuniform float FogStart;\nuniform float FogEnd;\nuniform vec4 FogColor;");
    private static final String LIGHT = given("light", "#moj_import <light.glsl>\nuniform vec3 Light0_Direction;\nuniform vec3 Light1_Direction;")
        /*? if >=26.1 {*//*+ given("sample_lightmap", "")*//*?}*/;

    /** The usual number of pixels that a square in the world has: the same everywhere. */
    private static final String FIXED = "vec2 grid = vec2(%s);";
    /** The square can have any size. How many pixels lead across it is in front of the point of the texture coordinate. */
    private static final String COUNTED = "vec2 grid = vec2(floor(place.x));\n    place.x = fract(place.x) * 2.0;";

    /** The pixels of the sky: from the middle of a side of the cube to its edge, and the shades of each colour. */
    private static final String IN_SKY = "256.0, cell";

    //? if <26.1 {
    private static final String IDENTITY = "[1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0]";
    //?}

    private ShaderFiles() {}

    static void write(Datagen.Sink sink) {
        put(sink, "core/sky.vsh", START + MATRICES + "\n" + in(0, "vec3 Position") + "\n" + out(0, "vec3 direction") + """

            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                direction = Position;
            }
            """);
        // A place counts from the viewer on. Up to 1.20.1 it is turned with the view as well.
        put(sink, "core/effect.vsh", START + MATRICES
            + /*? if >=1.21 {*//*""*//*?} else {*/"uniform mat3 IViewRotMat;\n"/*?}*/
            + "\n" + in(0, "vec3 Position") + in(1, "vec2 UV0") + in(2, "vec4 Color")
            + "\n" + out(0, "vec3 direction") + out(1, "vec2 at") + out(2, "vec4 tint") + """

            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                direction = %s;
                at = UV0 * vec2(2.0, -2.0) + vec2(-1.0, 1.0);
                tint = Color;
            }
            """.formatted(/*? if >=1.21 {*//*"Position"*//*?} else {*/"IViewRotMat * Position"/*?}*/));

        for (String sky : names("skies")) {
            program(sink, "sky_" + sky, "sky", START + given("dynamictransforms", "uniform vec4 ColorModulator;") + TIME
                + include("shared") + include("skies/" + sky)
                + "\n" + in(0, "vec3 direction") + "\n" + out(0, "vec4 fragColor") + """

                void main() {
                    ivec3 cell;
                    vec3 middle = pixel(normalize(direction), %s);
                    fragColor = vec4(stepped(sky(middle, cell, GameTime), cell, 64.0), 1.0) * ColorModulator;
                }
                """.formatted(IN_SKY));
            effect(sink, PORTAL + sky, include("skies/" + sky) + include("effects/portal"), FIXED.formatted("40.0, 60.0"), """
                ivec3 cell;
                    vec3 beyond = sky(pixel(lifted(direction), %s), cell, GameTime);
                    vec4 color = portal(middle, beyond, tint.rgb, GameTime);""".formatted(IN_SKY));
        }
        effect(sink, PORTAL + ELSEWHERE, include("effects/" + ELSEWHERE) + include("effects/portal"), FIXED.formatted("40.0, 60.0"), """
            ivec3 cell;
                vec3 beyond = sky(pixel(lifted(direction), %s), cell, GameTime) * tint.rgb;
                vec4 color = portal(middle, beyond, tint.rgb, GameTime);""".formatted(IN_SKY));
        effect(sink, "black_hole", include("effects/black_hole"), FIXED.formatted("96.0, 96.0"),
            "vec4 color = black_hole(middle, tint.rgb, GameTime);");
        effect(sink, "omen", include("effects/omen"), COUNTED, "vec4 color = omen(middle, tint.rgb, tint.a, GameTime);");
        effect(sink, "darkness", include("effects/darkness"), FIXED.formatted("384.0, 96.0"),
            "vec4 color = darkness(middle, tint.r, GameTime);");

        effect(sink, "plague_fog", include("effects/plague_fog"), COUNTED, "vec4 color = plague_fog(middle, tint.r, tint.g, GameTime);");

        skinFrame(sink);
        for (String skin : names("skins")) skin(sink, skin);
    }

    /** What all skins have in common: the light that falls on them, and that of the wounds. */
    private static void skinFrame(Datagen.Sink sink) {
        put(sink, "core/skin.vsh", START + MATRICES + LIGHT + "\nuniform sampler2D Sampler1;\nuniform sampler2D Sampler2;\n\n"
            + in(0, "vec3 Position") + in(1, "vec4 Color") + in(2, "vec2 UV0") + in(3, "ivec2 UV1") + in(4, "ivec2 UV2") + in(5, "vec3 Normal")
            + "\n" + out(0, "vec2 at") + out(1, "vec4 tint") + out(2, "vec4 lit") + out(3, "vec4 wound") + out(4, "vec3 normal") + out(5, "vec3 direction") + """

            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                at = UV0;
                tint = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
                lit = %s;
                wound = texelFetch(Sampler1, UV1, 0);
                normal = Normal;
                direction = Position;
            }
            """.formatted(/*? if >=26.1 {*//*"sample_lightmap(Sampler2, UV2)"*//*?} else {*/"texelFetch(Sampler2, UV2 / 16, 0)"/*?}*/));
    }

    /** The skin of a creature. Its pixels are solid or missing as well. */
    private static void skin(Datagen.Sink sink, String name) {
        put(sink, "core/skin_" + name + ".fsh", START + TIME + FOG + include("shared") + include("skins/" + name)
            + "\nuniform sampler2D Sampler0;\n\n"
            + in(0, "vec2 at") + in(1, "vec4 tint") + in(2, "vec4 lit") + in(3, "vec4 wound") + in(4, "vec3 normal") + in(5, "vec3 direction")
            + "\n" + out(0, "vec4 fragColor") + """

            void main() {
                vec4 color = texture(Sampler0, at);
                if (color.a < 0.1) discard;
                ivec2 spot = ivec2(floor(at * vec2(textureSize(Sampler0, 0))));
                float edge = 1.0 - abs(dot(normalize(normal), normalize(direction)));
                vec3 glow = vec3(0.0);
                color = skin(color, spot, edge, tint.a, GameTime, glow);
                if (color.a <= hash(ivec3(spot, 71))) discard;
                color.rgb = mix(wound.rgb, color.rgb * tint.rgb, wound.a) * lit.rgb + glow;
                fragColor = %s;
            }
            """.formatted(/*? if >=26.1 {*//*"apply_fog(vec4(color.rgb, 1.0), length(direction), length(direction), FogEnvironmentalStart, "
                + "FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor)"*//*?} else {*/"linear_fog(vec4(color.rgb, 1.0), length(direction), FogStart, FogEnd, FogColor)"/*?}*/));
        //? if <26.1 {
        put(sink, "core/skin_" + name + ".json", """
            {
              "vertex": "abyssalcraft:skin",
              "fragment": "abyssalcraft:skin_%s",
              "attributes": ["Position", "Color", "UV0", "UV1", "UV2", "Normal"],
              "samplers": [{ "name": "Sampler0" }, { "name": "Sampler1" }, { "name": "Sampler2" }],
              "uniforms": [
                { "name": "ModelViewMat", "type": "matrix4x4", "count": 16, "values": %s },
                { "name": "ProjMat", "type": "matrix4x4", "count": 16, "values": %s },
                { "name": "Light0_Direction", "type": "float", "count": 3, "values": [0.0, 0.0, 0.0] },
                { "name": "Light1_Direction", "type": "float", "count": 3, "values": [0.0, 0.0, 0.0] },
                { "name": "FogStart", "type": "float", "count": 1, "values": [0.0] },
                { "name": "FogEnd", "type": "float", "count": 1, "values": [1.0] },
                { "name": "FogColor", "type": "float", "count": 4, "values": [0.0, 0.0, 0.0, 0.0] },
                { "name": "GameTime", "type": "float", "count": 1, "values": [0.0] }
              ]
            }
            """.formatted(name, IDENTITY, IDENTITY));
        //?}
    }

    /** A square in the world. Its pixels are solid or missing; the more a pixel covers, the more likely it is there. */
    private static void effect(Datagen.Sink sink, String name, String includes, String grid, String color) {
        program(sink, name, "effect", START + TIME + include("shared") + includes
            + "\n" + in(0, "vec3 direction") + in(1, "vec2 at") + in(2, "vec4 tint")
            + "\n" + out(0, "vec4 fragColor") + """

            void main() {
                vec2 place = at * 0.5 + 0.5;
                %s
                vec2 spot = floor(place * grid);
                vec2 middle = (spot + 0.5) / grid * 2.0 - 1.0;
                %s
                if (color.a <= hash(ivec3(ivec2(spot), 71))) discard;
                fragColor = vec4(stepped(color.rgb, ivec3(ivec2(spot), 5), 48.0), 1.0);
            }
            """.formatted(grid, color));
    }

    /** Up to 1.21.1 a file beside the program names its parts and its inputs. */
    private static void program(Datagen.Sink sink, String name, String vertex, String fragment) {
        put(sink, "core/" + name + ".fsh", fragment);
        //? if <26.1 {
        put(sink, "core/" + name + ".json", """
            {
              "vertex": "abyssalcraft:%s",
              "fragment": "abyssalcraft:%s",
              "attributes": ["Position", "UV0", "Color"],
              "samplers": [],
              "uniforms": [
                { "name": "ModelViewMat", "type": "matrix4x4", "count": 16, "values": %s },
                { "name": "ProjMat", "type": "matrix4x4", "count": 16, "values": %s },%s
                { "name": "GameTime", "type": "float", "count": 1, "values": [0.0] }
              ]
            }
            """.formatted(vertex, name, IDENTITY, IDENTITY, vertex.equals("sky")
                ? "\n    { \"name\": \"ColorModulator\", \"type\": \"float\", \"count\": 4, \"values\": [1.0, 1.0, 1.0, 1.0] },"
                : /*? if >=1.21 {*//*""*//*?} else {*/!name.startsWith(PORTAL) ? "" : "\n    { \"name\": \"IViewRotMat\", \"type\": \"matrix3x3\", \"count\": 9, \"values\": [1.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 1.0] },"/*?}*/));
        //?}
    }

    /** What the game hands to a program: from 26.1 on in a file of its own, before as single values. */
    private static String given(String file, String value) {
        return /*? if >=26.1 {*//*IMPORT + " <minecraft:" + file + ".glsl>\n"*//*?} else {*/value + "\n"/*?}*/;
    }

    private static String include(String file) {
        return IMPORT + " <abyssalcraft:" + file + EXTENSION + ">\n";
    }

    private static String in(int place, String value) {
        return at(place) + "in " + value + ";\n";
    }

    private static String out(int place, String value) {
        return at(place) + "out " + value + ";\n";
    }

    /** From 26.4 on inputs and outputs are numbered. */
    private static String at(int place) {
        return /*? if >=26.4 {*//*"layout(location = " + place + ") "*//*?} else {*/""/*?}*/;
    }

    private static List<String> names(String folder) {
        try (Stream<Path> files = Files.list(Datagen.resources().resolve(SHADERS + "include/" + folder))) {
            return files.map(file -> file.getFileName().toString()).sorted()
                .map(name -> name.substring(0, name.length() - EXTENSION.length())).toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void put(Datagen.Sink sink, String path, String text) {
        sink.converted(SHADERS + path, text.getBytes(StandardCharsets.UTF_8));
    }
}
