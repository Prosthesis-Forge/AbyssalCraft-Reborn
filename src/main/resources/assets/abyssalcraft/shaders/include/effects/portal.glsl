// A torn hole in the air with another place behind it. The last number is how much of the pixel is covered.

// Looks higher up than the viewer does, where there is more to see in every sky.
vec3 lifted(vec3 direction) {
    vec3 d = normalize(direction);
    float height = min(asin(clamp(d.y, -1.0, 1.0)) + 0.6, 1.5);
    vec2 ahead = d.xz / max(length(d.xz), 0.0001) * cos(height);
    return vec3(ahead.x, sin(height), ahead.y);
}

vec4 portal(vec2 at, vec3 beyond, vec3 tint, float day) {
    float r = length(at);
    if (r > 1.0) return vec4(0.0);
    float angle = atan(at.y, at.x) + 1.6 * log(r + 0.2);
    float around = angle - TURN * day * 60.0;
    float back = angle + TURN * day * 35.0;
    float flow = 9.0 * sin(TURN * day * 9.0);
    float shreds = threads(vec3(2.4 * cos(around), 2.4 * sin(around), flow));
    float small = noise(vec3(5.5 * cos(back), 5.5 * sin(back), flow + 4.0 * r));
    float edge = 0.70 + 0.13 * (shreds - 0.5) + 0.10 * (small - 0.5);
    vec3 hot = mix(tint, vec3(1.0), 0.55);
    if (r < edge) {
        float rim = exp((r - edge) * 26.0);
        float smoke = exp((r - edge) * 7.0) * (0.25 + 0.75 * shreds) * small;
        return vec4(beyond * (1.0 - 0.75 * smoke) + tint * smoke * 0.55 + hot * rim * 0.9, 1.0);
    }
    float light = exp((edge - r) * 11.0) * (0.35 + 0.9 * small * shreds);
    float cover = light * smoothstep(1.0, 0.86, r) * 1.25 - 0.12;
    return vec4(mix(tint * 0.8, hot, light * light), cover);
}
