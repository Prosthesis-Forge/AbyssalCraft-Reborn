// A wall of darkness around its middle, which runs outwards and is torn to shreds on the way. The first number of the place
// leads around it, the second from below the ground up; the spread is 1 when it is gone.

const float LOWEST = -0.26;
const float HIGHEST = 1.31;
const vec2 EYES = vec2(48.0, 12.0);

// Now and then an eye opens in the dark: how bright it is here.
float eye(vec2 at, float day) {
    vec2 field = (at * 0.5 + 0.5) * EYES;
    ivec3 cell = ivec3(ivec2(floor(field)), 23);
    if (hash(cell) > 0.07) return 0.0;
    vec2 p = fract(field) - 0.5;
    float open = 0.24 * smoothstep(0.15, 0.6, sin(TURN * (day * 500.0 + hash(cell + 5))));
    float lid = step(abs(p.y), open * (1.0 - p.x * p.x * 6.0));
    return lid * step(0.07, abs(p.x));
}

vec4 darkness(vec2 at, float spread, float day) {
    float up = at.y * 0.5 + 0.5;
    float angle = at.x * TURN * 0.5;
    float tilt = mix(LOWEST, HIGHEST, up);
    vec3 out_there = vec3(cos(tilt) * cos(angle), sin(tilt), cos(tilt) * sin(angle));
    // It passes through shreds that hang in the air and only sink a little, so they change while it runs through them.
    vec3 p = out_there * (0.8 + spread * 7.0) * vec3(1.0, 0.45, 1.0) + vec3(0.0, day * 1500.0, 0.0);
    float cloth = clouds(p, 4);
    float torn = mix(0.26, 0.46, spread) + 0.30 * smoothstep(0.55, 1.0, up) + 0.35 * smoothstep(0.80, 1.0, spread);
    float whole = cloth - torn;
    float cover = smoothstep(-0.03, 0.03, whole);
    float rim = smoothstep(0.10, 0.0, whole);
    vec3 color = vec3(0.010, 0.006, 0.026) + vec3(0.05, 0.03, 0.11) * noise(p * 5.0) + vec3(0.40, 0.24, 0.85) * rim * rim;
    color += vec3(0.80, 0.62, 1.0) * eye(at, day) * smoothstep(0.03, 0.10, whole);
    return vec4(color, cover);
}
