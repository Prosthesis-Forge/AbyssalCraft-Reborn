// A creature of the shadow. Smoke runs up over it and tears its edges, and the weaker it is, the more of it is missing.

const float SMOKES = 160.0;

// Smoke that rises for ever: two pieces of it take turns, and each starts anew while only the other one is seen.
float rising(vec2 spot, float day) {
    vec2 turn = vec2(day * SMOKES, day * SMOKES + 0.5);
    vec2 risen = fract(turn);
    vec2 piece = mod(floor(turn), SMOKES) * 5.3;
    float one = clouds(vec3(spot.x * 0.17, spot.y * 0.12 + risen.x * 3.0, piece.x), 3);
    float other = clouds(vec3(spot.x * 0.17 + 31.0, spot.y * 0.12 + risen.y * 3.0, piece.y), 3);
    return mix(one, other, abs(risen.x * 2.0 - 1.0));
}

vec4 skin(vec4 color, ivec2 spot, float edge, float strength, float day, inout vec3 glow) {
    float smoke = rising(vec2(spot), day);
    float rim = edge * edge;
    float torn = smoothstep(0.50, 0.95, edge) * (1.0 - smoothstep(0.36, 0.58, smoke));
    float missing = 1.0 - strength;
    float cover = smoothstep(missing - 0.35, missing + 0.20, smoke) * (1.0 - 0.75 * torn);
    // A cold light behind its edges, so that one sees black before black.
    glow = vec3(0.115, 0.080, 0.260) * rim * (0.4 + smoke) * strength;
    return vec4(color.rgb * (0.70 + 0.60 * smoke), cover);
}
