#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:light.glsl>
#include <minecraft:sample_lightmap.glsl>

uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV1;
layout(location = 4) in ivec2 UV2;
layout(location = 5) in vec3 Normal;

layout(location = 0) out vec2 at;
layout(location = 1) out vec4 tint;
layout(location = 2) out vec4 lit;
layout(location = 3) out vec4 wound;
layout(location = 4) out vec3 normal;
layout(location = 5) out vec3 direction;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    at = UV0;
    tint = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
    lit = sample_lightmap(Sampler2, UV2);
    wound = texelFetch(Sampler1, UV1, 0);
    normal = Normal;
    direction = Position;
}
