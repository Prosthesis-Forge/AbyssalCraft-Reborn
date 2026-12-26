// A ghost. What is pale in the skin is bone and stays solid. All that is darker is only a veil around it: patches of it
// drift over the bones, dissolve at their edges, and close up where one looks along the skin, so that an outline remains.
// Skins return a colour that takes the light of the world, and how likely a pixel is there; glow adds light of their own.

// How often a veil drifts there and back in a day of the game.
const float DRIFTS = 40.0;

// The pixels of a veil disappear in the order of a fine net and not at random, which would hide the bones behind it.
float net(ivec2 spot) {
    int mixed = spot.x ^ spot.y;
    return (float((mixed & 1) << 3 | (spot.y & 1) << 2 | (mixed & 2) | (spot.y & 2) >> 1) + 0.5) / 16.0;
}

vec4 skin(vec4 color, ivec2 spot, float edge, float strength, float day, inout vec3 glow) {
    float light = dot(color.rgb, vec3(0.30, 0.59, 0.11));
    float bone = smoothstep(0.48, 0.56, light);
    float rim = edge * edge;
    float turn = TURN * day * DRIFTS;
    float drift = noise(vec3(float(spot.x) * 0.11 + 2.5 * sin(turn), float(spot.y) * 0.16, 3.0 * cos(turn)));
    float wisp = smoothstep(0.44, 0.72, drift);
    float veil = (1.5 * max(light - 0.22, 0.0) + 0.50 * rim + 0.75 * wisp) * strength;
    glow = color.rgb * mix(0.35 + 0.60 * rim + 0.25 * wisp, 0.08 + 0.10 * wisp, bone);
    return vec4(color.rgb * mix(0.50, 0.95, bone), mix(step(net(spot), veil), strength, bone));
}
