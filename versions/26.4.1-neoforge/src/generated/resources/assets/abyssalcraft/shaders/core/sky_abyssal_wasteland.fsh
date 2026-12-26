#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:globals.glsl>
#include <abyssalcraft:shared.glsl>
#include <abyssalcraft:skies/abyssal_wasteland.glsl>

layout(location = 0) in vec3 direction;

layout(location = 0) out vec4 fragColor;

void main() {
    ivec3 cell;
    vec3 middle = pixel(normalize(direction), 256.0, cell);
    fragColor = vec4(stepped(sky(middle, cell, GameTime), cell, 64.0), 1.0) * ColorModulator;
}
