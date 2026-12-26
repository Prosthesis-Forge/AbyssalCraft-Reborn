// Omothol: the open cosmos, a galaxy on its side, and the many globes of the one who is the gate.

vec3 globes(vec3 d, vec3 behind, float day) {
    vec3 heart = normalize(vec3(-0.55, 0.42, -0.72));
    float near = dot(d, heart);
    if (near < 0.7) return behind;
    vec3 side = normalize(cross(heart, vec3(0.0, 1.0, 0.0)));
    vec3 up = cross(side, heart);
    vec2 p = vec2(dot(d, side), dot(d, up)) / near;
    vec3 color = behind;
    for (int i = 0; i < 13; i++) {
        float a = hash(ivec3(i, 3, 5));
        float b = hash(ivec3(i, 7, 11));
        float c = hash(ivec3(i, 13, 17));
        float around = TURN * (a + day * float(1 + i % 3) * (i % 2 == 0 ? 1.0 : -1.0));
        float away = 0.07 + 0.26 * b + 0.05 * sin(TURN * (day * float(3 + i % 5) + c));
        vec2 middle = vec2(cos(around), sin(around) * 0.72) * away;
        float radius = 0.035 + 0.10 * c * c + 0.012 * sin(TURN * (day * float(5 + i % 4) + b));
        float r = length(p - middle) / radius;
        if (r > 1.45) continue;
        vec2 q = (p - middle) / radius;
        float inside = 1.0 - smoothstep(0.95, 1.02, r);
        // A film as thin as light: its colours run with its thickness, which flows.
        float thick = 1.1 * r * r + 0.9 * clouds(vec3(q * 1.7 + 0.8 * noise(vec3(q * 2.0, day * 40.0)), float(i) * 7.0 + 3.0 * sin(TURN * day * 5.0)), 3) + a;
        vec3 film = 0.5 + 0.5 * cos(TURN * (thick * vec3(1.0, 1.25, 1.5) + vec3(0.0, 0.1, 0.25)));
        film = mix(vec3(dot(film, vec3(0.33))), film, 0.62);
        float shell = pow(clamp(r, 0.0, 1.0), 5.0);
        float gleam = exp(-dot(q - vec2(-0.4, 0.45), q - vec2(-0.4, 0.45)) * 30.0) + 0.4 * exp(-dot(q - vec2(0.45, -0.5), q - vec2(0.45, -0.5)) * 60.0);
        color = mix(color, color * 0.55 + film * (0.10 + 0.55 * shell) + vec3(0.8, 0.9, 1.0) * gleam * 0.5, inside);
        color += film * 0.16 * exp(-(r - 1.0) * 8.0) * (1.0 - inside);
    }
    return color;
}

vec3 galaxy(vec3 d, float day) {
    vec3 heart = normalize(vec3(0.62, 0.5, 0.45));
    float near = dot(d, heart);
    if (near < 0.55) return vec3(0.0);
    vec3 side = normalize(cross(heart, vec3(0.3, 1.0, 0.1)));
    vec3 up = cross(side, heart);
    vec2 p = turned(0.55) * (vec2(dot(d, side), dot(d, up)) / near);
    p.y *= 2.3;
    float r = length(p);
    if (r > 0.95) return vec3(0.0);
    float angle = atan(p.y, p.x) - TURN * day;
    float arm = 0.5 + 0.5 * cos(2.0 * (angle + 2.6 * log(r + 0.03)));
    vec2 turning = turned(-TURN * day) * p;
    float dust = clouds(vec3(turning * 9.0, 2.0), 4);
    float disc = exp(-r * 5.2) * (0.25 + 1.5 * pow(arm, 2.5)) * (0.25 + 1.5 * dust * dust);
    float core = exp(-r * r * 150.0);
    vec3 color = mix(vec3(1.0, 0.72, 0.45), vec3(0.42, 0.45, 1.0), smoothstep(0.03, 0.4, r)) * disc * 1.7;
    color += vec3(1.0, 0.45, 0.65) * disc * smoothstep(0.80, 0.98, dust * arm + 0.32) * 0.6;
    return (color + vec3(1.0, 0.86, 0.66) * core * 1.1) * smoothstep(0.95, 0.6, r);
}

vec3 sky(vec3 d, ivec3 cell, float day) {
    vec3 drift = 0.6 * vec3(cos(TURN * day), sin(TURN * day), 0.0);
    vec3 bent = d + 0.55 * vec3(clouds(d * 1.7 + drift, 3), clouds(d * 1.7 + 5.0 - drift, 3), clouds(d * 1.7 + 9.0, 3)) - 0.27;
    float gas = clouds(bent * 2.3 + 3.0, 5);
    float veil = clouds(bent * 3.9 - drift * 0.5, 5);
    float band = exp(-pow(dot(d, normalize(vec3(0.35, 0.8, -0.5))) * 2.6, 2.0));
    float glow = smoothstep(0.42, 0.85, gas) * (0.35 + 0.85 * band);
    float dark = smoothstep(0.50, 0.72, veil);
    float heat = clouds(bent * 1.1 + 31.0, 3);
    vec3 color = vec3(0.012, 0.010, 0.024);
    vec3 cold = mix(vec3(0.07, 0.10, 0.34), vec3(0.02, 0.34, 0.30), smoothstep(0.38, 0.55, heat));
    vec3 warm = mix(vec3(0.34, 0.08, 0.36), vec3(0.62, 0.36, 0.13), smoothstep(0.45, 0.62, heat));
    color += cold * glow * 0.75 + warm * pow(glow, 2.2) * 0.8;
    color += vec3(0.16, 0.13, 0.22) * band * (0.35 + 0.65 * gas);
    // Dust lies before the light, with thin bright edges.
    float crest = exp(-pow((veil - 0.52) * 18.0, 2.0));
    color += (0.4 * cold + 0.5 * warm) * crest * glow * 0.6;
    color *= mix(1.0, 0.18, dark * smoothstep(0.1, 0.7, band + 0.4 * glow));
    color += stars(cell, 0.006 + 0.012 * band * (1.0 - dark), day) * (1.0 - 0.6 * dark * band);
    color += galaxy(d, day);
    color = globes(d, color, day);
    return color / (0.75 + 0.45 * max(color.r, max(color.g, color.b)));
}
