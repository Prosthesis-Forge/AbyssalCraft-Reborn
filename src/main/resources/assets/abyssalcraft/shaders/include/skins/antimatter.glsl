// Antimatter wears the colours of matter turned around. What the strength means:
//   0.0  It flickers: for moments parts of it turn, and seldom all of it for the blink of an eye.
//   0.5  All of it is turned. Now and then matter shows through in a thin line.
//   1.0  It has met its counterpart and burns up: hardly more than light.

vec4 skin(vec4 color, ivec2 spot, float edge, float strength, float day, inout vec3 glow) {
    int moment = int(floor(day * 8000.0));
    float turn = clamp(strength * 2.0, 0.0, 1.0);
    float blaze = clamp(strength * 2.0 - 1.0, 0.0, 1.0);

    float line = hash(ivec3(spot.y / 2, moment, 3));
    float patches = noise(vec3(vec2(spot) * 0.16, float(moment) * 0.45));
    float share = mix(0.10, 1.0, turn * turn);
    float there = max(step(1.0 - share * 0.8, line), smoothstep(0.86 - share, 0.92 - share, patches - 0.35 + 0.3 * turn));
    float blink = step(0.985, hash(ivec3(moment / 2, 11, 5)));
    float tear = step(0.996, hash(ivec3(spot.y, moment, 7))) * (1.0 - blaze);
    there = max(there, blink) * (1.0 - tear);

    vec3 other = vec3(1.0) - color.rgb;
    vec3 turned_around = other * vec3(0.72, 0.60, 1.0) * mix(0.25, 0.35, turn);
    float pulse = 0.85 + 0.15 * sin(TURN * day * 3000.0);
    vec3 light = mix(vec3(0.62, 0.50, 1.0), vec3(1.0, 0.97, 1.0), 0.35 + 0.65 * dot(other, vec3(0.30, 0.59, 0.11))) * pulse;
    glow = mix(turned_around, light, blaze * blaze) + vec3(0.72, 0.60, 1.0) * edge * edge * (0.12 * turn + 0.7 * blaze);
    return vec4(other, there + edge * blaze);
}
