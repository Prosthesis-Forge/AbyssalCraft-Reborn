// Antimatter flickers: for moments parts of it show the colours of matter turned around. The stronger it is drawn to its
// counterpart, the more of it flickers, until it is nothing but light.

vec4 skin(vec4 color, ivec2 spot, float edge, float strength, float day, inout vec3 glow) {
    float moment = floor(day * 8000.0);
    float line = hash(ivec3(spot.y / 2, int(moment), 3));
    float patches = noise(vec3(vec2(spot) * 0.16, moment * 0.45));
    float share = mix(0.10, 1.0, strength * strength);
    float there = max(step(1.0 - share * 0.8, line), smoothstep(0.86 - share, 0.92 - share, patches - 0.35 + 0.3 * strength));
    vec3 other = vec3(1.0) - color.rgb;
    vec3 violet = mix(vec3(0.72, 0.60, 1.0), vec3(1.0), strength);
    glow = other * violet * (0.25 + 0.75 * strength) + violet * edge * edge * 0.5 * strength;
    return vec4(other, there + edge * strength);
}
