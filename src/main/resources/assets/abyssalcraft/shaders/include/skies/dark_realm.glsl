// The Dark Realm: almost nothing. High above, the court of the mindless one turns around its middle; far away, things look and look away.

vec3 whirl(vec3 d, float day) {
    if (d.y < 0.05) return vec3(0.0);
    vec2 p = d.xz / d.y;
    float r = length(p);
    float fall = log(r + 0.02);
    // Both ends of a turn meet, since the noise is read on a circle.
    float angle = atan(p.y, p.x) + 2.4 * fall + TURN * day * 8.0;
    vec2 ring = vec2(cos(angle), sin(angle));
    float arms = clouds(vec3(ring * 1.6, fall * 1.7 + 4.0), 5);
    float fine = threads(vec3(ring * 4.0, fall * 5.0 - 2.0 * sin(TURN * day * 6.0)));
    float light = smoothstep(0.42, 0.80, arms) * (0.55 + 0.6 * pow(fine, 4.0));
    float mouth = smoothstep(0.10, 0.34, r + 0.05 * noise(vec3(ring * 3.0, 9.0)));
    float reach = exp(-r * 0.85);
    vec3 color = mix(vec3(0.52, 0.40, 0.72), vec3(0.16, 0.10, 0.30), smoothstep(0.15, 1.6, r)) * light * reach * 1.15;
    color += vec3(0.80, 0.62, 0.95) * exp(-pow((r - 0.27) * 11.0, 2.0)) * (0.22 + 0.5 * light);
    return color * mouth;
}

// Pairs of eyes. Every one of them opens at a time of its own.
vec3 eyes(vec3 d, float day) {
    if (abs(d.y - 0.16) > 0.2) return vec3(0.0);
    vec2 p = vec2(atan(d.z, d.x) / TURN * 46.0, d.y * 9.0);
    vec2 field = floor(p);
    float seed = hash(ivec3(mod(field.x, 46.0), field.y, 3));
    if (seed > 0.34) return vec3(0.0);
    float moment = fract(day * floor(9.0 + 14.0 * hash(ivec3(field, 8))) + seed * 9.0);
    float open = smoothstep(0.30, 0.33, moment) * (1.0 - smoothstep(0.62, 0.64, moment)) * step(0.03, abs(moment - 0.47));
    vec2 q = p - field - 0.5 - 0.22 * vec2(hash(ivec3(field, 1)) - 0.5, hash(ivec3(field, 2)) - 0.5);
    float size = 0.055 + 0.05 * hash(ivec3(field, 4));
    q.x = abs(q.x) - size * 1.9;
    float shape = length(vec2(q.x, (q.y + q.x * 0.25) / (0.05 + 0.6 * open))) - size;
    return mix(vec3(0.95, 0.85, 0.55), vec3(0.85, 0.12, 0.12), step(0.24, seed)) * (1.0 - smoothstep(-0.02, 0.02, shape)) * open;
}

vec3 sky(vec3 d, ivec3 cell, float day) {
    float smoke = clouds(d * 2.6 + vec3(0.0, 0.8 * sin(TURN * day), 0.8 * cos(TURN * day)), 4);
    vec3 color = vec3(0.012, 0.009, 0.016) + vec3(0.050, 0.036, 0.070) * smoothstep(0.42, 0.85, smoke);
    color = mix(vec3(0.045, 0.036, 0.048), color, smoothstep(-0.1, 0.3, d.y));
    return color + whirl(d, day) + eyes(d, day) * (0.6 + 0.4 * smoke);
}
