// The Abyssal Wasteland: a dry sea floor that still sees the surface of its sea. Behind it stand stars that nobody has named.

// Lines of light, as waves throw them.
float ripples(vec2 p, float day) {
    float a = 3.0 * sin(TURN * day * 9.0);
    float b = 3.0 * cos(TURN * day * 9.0);
    vec2 bend = vec2(noise(vec3(p * 0.9, a)), noise(vec3(p * 0.9 + 9.0, b))) * 1.8;
    float one = threads(vec3(p + bend, a));
    float two = threads(vec3(turned(0.9) * p * 1.3 - bend, b + 20.0));
    return pow(max(one, two), 14.0) * 0.45 + pow(one * two, 6.0) * 1.3;
}

// Something swims above. It is longer than the sky is high, and what trails behind it is longer still.
float shadow(vec2 p, float day) {
    vec2 q = turned(0.7) * p;
    float way = fract(day * 3.0 + 0.5) * 2.0 - 1.0;
    q -= vec2(way * 9.0, 0.35 * sin(way * 5.0));
    float beat = TURN * day * 90.0;
    float body = 0.72 * (length(vec2(q.x * 0.5, q.y)) - 0.40) + 0.07 * (noise(vec3(q * 4.0, 1.0)) - 0.5);
    for (int i = 0; i < 7; i++) {
        float back = -q.x - 0.35;
        float reach = 2.2 + 1.3 * hash(ivec3(i, 1, 2));
        if (back < 0.0 || back > reach) continue;
        float lane = (float(i) - 3.0) * (0.10 + 0.13 * back);
        float wave = lane + 0.12 * back * sin(back * 2.8 - beat + float(i) * 2.1);
        body = min(body, abs(q.y - wave) - 0.085 * (1.0 - back / reach));
    }
    return 1.0 - smoothstep(-0.02, 0.07, body);
}

vec3 sky(vec3 d, ivec3 cell, float day) {
    vec2 p = d.xz / max(d.y, 0.06);
    float r = length(p);
    float light = ripples(p * 2.0, day) * exp(-0.10 * r * r);
    vec3 color = mix(vec3(0.008, 0.045, 0.034), vec3(0.010, 0.100, 0.072), smoothstep(-0.05, 0.6, d.y));
    color += vec3(0.05, 0.46, 0.31) * light * 0.42 * smoothstep(0.05, 0.35, d.y);
    // Rays fall from the window.
    vec2 around = normalize(d.xz + 0.0001);
    float ray = noise(vec3(around * 7.0, 2.0 * sin(TURN * day * 4.0))) * noise(vec3(around * 17.0, 2.0 * cos(TURN * day * 5.0)));
    color += vec3(0.02, 0.17, 0.12) * smoothstep(0.20, 0.70, ray) * smoothstep(0.02, 0.45, d.y);
    // Looking up through water, all that lies above it is squeezed into one round window.
    float edge = r + 0.22 * (noise(vec3(p * 2.6, 3.0 * sin(TURN * day * 8.0))) - 0.5);
    float window = 1.0 - smoothstep(1.02, 1.12, edge);
    float rim = exp(-pow((edge - 1.06) * 7.0, 2.0));
    vec2 sway = 0.03 * vec2(sin(TURN * day * 40.0 + p.y * 5.0), cos(TURN * day * 40.0 + p.x * 5.0));
    float haze = clouds(vec3((p + sway) * 1.5, 4.0), 5);
    float lane = threads(vec3((p + sway) * 0.8, 9.0));
    vec3 above = vec3(0.010, 0.060, 0.070) + vec3(0.05, 0.36, 0.30) * smoothstep(0.38, 0.80, haze) * (0.35 + 0.8 * lane * lane);
    above += stars(cell, 0.020, day) * vec3(0.65, 1.0, 0.85) * 1.1;
    above += vec3(0.10, 0.62, 0.45) * light * 0.25;
    color = mix(color, above, window);
    color += vec3(0.08, 0.50, 0.35) * rim * (0.30 + 0.6 * noise(vec3(p * 5.0, 5.0 * sin(TURN * day * 9.0))));
    return mix(color, vec3(0.002, 0.014, 0.012), shadow(p, day) * smoothstep(0.10, 0.35, d.y) * 0.92);
}
