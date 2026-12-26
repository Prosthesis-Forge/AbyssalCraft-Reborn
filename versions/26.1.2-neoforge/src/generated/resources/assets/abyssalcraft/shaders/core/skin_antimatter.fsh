#version 330

#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:fog.glsl>
#moj_import <abyssalcraft:shared.glsl>
#moj_import <abyssalcraft:skins/antimatter.glsl>

uniform sampler2D Sampler0;

in vec2 at;
in vec4 tint;
in vec4 lit;
in vec4 wound;
in vec3 normal;
in vec3 direction;

out vec4 fragColor;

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
