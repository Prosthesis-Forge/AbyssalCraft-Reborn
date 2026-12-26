#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>
#include <minecraft:fog.glsl>
#include <abyssalcraft:shared.glsl>
#include <abyssalcraft:skins/antimatter.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 at;
layout(location = 1) in vec4 tint;
layout(location = 2) in vec4 lit;
layout(location = 3) in vec4 wound;
layout(location = 4) in vec3 normal;
layout(location = 5) in vec3 direction;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, at);
    if (color.a < 0.1) discard;
    ivec2 spot = ivec2(floor(at * vec2(textureSize(Sampler0, 0))));
    float edge = 1.0 - abs(dot(normalize(normal), normalize(direction)));
    vec3 glow = vec3(0.0);
    color = skin(color, spot, edge, tint.a, GameTime, glow);
    if (color.a <= hash(ivec3(spot, 71))) discard;
    color.rgb = mix(wound.rgb, color.rgb * tint.rgb, wound.a) * lit.rgb + glow;
    fragColor = apply_fog(vec4(color.rgb, 1.0), length(direction), length(direction), FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
