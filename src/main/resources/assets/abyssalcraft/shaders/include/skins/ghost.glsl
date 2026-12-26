// A ghost: one sees through its skin, but its outline glows, and what is pale in the skin, such as bones, stays solid.
// Skins return a colour that takes the light of the world, and how likely a pixel is there; glow adds light of their own.

vec4 skin(vec4 color, ivec2 spot, float edge, float strength, float day, inout vec3 glow) {
    float pale = smoothstep(0.50, 0.75, dot(color.rgb, vec3(0.30, 0.59, 0.11)));
    float flow = noise(vec3(vec2(spot) * 0.20, 9.0 * sin(TURN * day * 40.0)));
    float rim = edge * edge;
    float cover = 0.18 + 0.50 * rim + 0.60 * pale + 0.25 * (flow - 0.5);
    glow = color.rgb * (0.20 + 0.70 * rim + 0.35 * pale) * (0.55 + 0.90 * flow);
    return vec4(color.rgb * 0.7, cover * strength);
}
