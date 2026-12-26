#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>
#include <abyssalcraft:shared.glsl>
#include <abyssalcraft:effects/elsewhere.glsl>
#include <abyssalcraft:effects/portal.glsl>

layout(location = 0) in vec3 direction;
layout(location = 1) in vec2 at;
layout(location = 2) in vec4 tint;

layout(location = 0) out vec4 fragColor;

void main() {
    vec2 place = at * 0.5 + 0.5;
    vec2 grid = vec2(40.0, 60.0);
    vec2 spot = floor(place * grid);
    vec2 middle = (spot + 0.5) / grid * 2.0 - 1.0;
    ivec3 cell;
    vec3 beyond = sky(pixel(lifted(direction), 256.0, cell), cell, GameTime) * tint.rgb;
    vec4 color = portal(middle, beyond, tint.rgb, GameTime);
    if (color.a <= hash(ivec3(ivec2(spot), 71))) discard;
    fragColor = vec4(stepped(color.rgb, ivec3(ivec2(spot), 5), 48.0), 1.0);
}
