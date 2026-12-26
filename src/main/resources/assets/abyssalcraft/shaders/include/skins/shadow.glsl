// A creature of the shadow. Its edges go up in smoke, and the weaker it is, the more of it is missing.

vec4 skin(vec4 color, ivec2 spot, float edge, float strength, float day, inout vec3 glow) {
    float drift = 9.0 * sin(TURN * day * 25.0);
    float smoke = clouds(vec3(vec2(spot) * vec2(0.16, 0.12), drift), 3);
    float torn = smoothstep(0.45, 0.95, edge) * smoothstep(0.62, 0.35, smoke);
    float cover = strength * (1.0 - 0.85 * torn) + 0.35 * (smoke - 0.5) * (1.0 - strength);
    return vec4(color.rgb * (0.75 + 0.5 * smoke), cover);
}
