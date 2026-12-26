// The Dreadlands: a sky that is the inside of something. Its veins beat, and now and then it looks down.

float heartbeat(float day) {
    float beat = fract(day * 480.0);
    return exp(-beat * 9.0) + 0.65 * exp(-abs(beat - 0.28) * 14.0);
}

float veins(vec3 p) {
    vec3 bend = vec3(noise(p * 1.3), noise(p * 1.3 + 7.0), noise(p * 1.3 + 13.0)) * 1.4;
    float large = pow(threads(p * 1.25 + bend), 14.0);
    float small = pow(threads(p * 3.1 + bend * 1.6), 11.0);
    float fine = pow(threads(p * 7.0 + bend * 2.2), 8.0);
    return large + 0.55 * small * (0.35 + large) + 0.22 * fine * (0.2 + small);
}

// How far the lids are apart, from 0 to 1.
float opening(float day) {
    float part = fract(day * 3.0 + 0.5);
    return smoothstep(0.42, 0.47, part) * (1.0 - smoothstep(0.55, 0.575, part));
}

vec3 eye(vec3 d, vec3 around, float day) {
    float turn = TURN * hash(ivec3(int(floor(day * 3.0 + 0.5)), 5, 9));
    vec3 heart = normalize(vec3(cos(turn), 0.62, sin(turn)));
    float near = dot(d, heart);
    if (near < 0.6) return around;
    vec3 side = normalize(cross(heart, vec3(0.0, 1.0, 0.0)));
    vec3 up = cross(side, heart);
    vec2 p = vec2(dot(d, side), dot(d, up)) / near / 0.52;
    float open = opening(day);
    float lid = (1.0 - p.x * p.x) * 0.62 * open;
    float rough = 0.05 * (clouds(vec3(p * 5.0, 2.0), 3) - 0.5);
    float inside = lid - abs(p.y) + rough * step(0.01, open);
    float folds = exp(-abs(inside) * 9.0) * smoothstep(1.15, 0.7, abs(p.x)) * open;
    vec3 color = around * (1.0 - 0.6 * folds) + vec3(0.35, 0.03, 0.03) * exp(-abs(inside) * 28.0) * smoothstep(1.05, 0.8, abs(p.x)) * open;
    if (inside <= 0.0 || abs(p.x) > 1.0) return color;
    // The ball, dark and wet. The pupil lies on its side, as in goats.
    float net = pow(threads(vec3(p * 4.5 + noise(vec3(p * 3.0, 1.0)), 3.0)), 7.0);
    vec3 ball = vec3(0.17, 0.045, 0.035) * (1.15 - 0.8 * dot(p, p)) + vec3(0.30, 0.02, 0.02) * net * (0.5 + heartbeat(day));
    vec2 look = vec2(0.20 * sin(TURN * day * 31.0), 0.06 * sin(TURN * day * 47.0));
    vec2 q = p - look;
    float r = length(q);
    vec2 way = q / (r + 0.0001);
    float fibre = 0.6 * noise(vec3(way * 11.0, r * 2.0)) + 0.4 * noise(vec3(way * 27.0, r * 5.0));
    vec3 iris = mix(vec3(0.95, 0.66, 0.16), vec3(0.50, 0.10, 0.02), smoothstep(0.10, 0.44, r + 0.10 * fibre)) * (0.30 + 1.0 * fibre * fibre + 0.25 * fibre);
    ball = mix(ball, iris, 1.0 - smoothstep(0.41, 0.45, r));
    ball *= 1.0 - 0.85 * exp(-pow((r - 0.45) * 14.0, 2.0));
    float wide = 0.055 + 0.03 * heartbeat(day);
    vec2 slot = vec2(max(abs(q.x + 0.05 * q.y) - 0.20, 0.0), q.y * (1.0 + 0.4 * noise(vec3(q.x * 9.0, 3.0, 5.0))));
    ball *= smoothstep(wide, wide + 0.035, length(slot));
    ball += vec3(1.0, 0.80, 0.65) * exp(-dot(q - vec2(-0.16, 0.20), q - vec2(-0.16, 0.20)) * 500.0) * 0.55;
    return mix(color, ball * smoothstep(0.0, 0.26, inside), smoothstep(0.0, 0.03, inside));
}

vec3 sky(vec3 d, ivec3 cell, float day) {
    vec3 drift = vec3(0.35 * cos(TURN * day), 0.0, 0.35 * sin(TURN * day));
    float gas = clouds(d * 2.1 + drift + clouds(d * 1.6 - drift, 3) * 1.5, 5);
    float beat = heartbeat(day);
    vec3 color = mix(vec3(0.055, 0.006, 0.010), vec3(0.30, 0.030, 0.026), smoothstep(0.35, 0.78, gas));
    color += vec3(0.42, 0.12, 0.05) * pow(smoothstep(0.52, 0.92, gas), 2.0);
    float vein = veins(d * 2.0 + drift * 0.4);
    color = mix(color, color * 0.35 + vec3(0.40, 0.025, 0.03) * (0.55 + 0.9 * beat), clamp(vein, 0.0, 1.0) * 0.85);
    color += stars(cell, 0.0025, day) * vec3(1.0, 0.45, 0.3) * 0.7 * (1.0 - smoothstep(0.45, 0.6, gas));
    color = mix(vec3(0.20, 0.032, 0.032), color, smoothstep(-0.12, 0.30, d.y));
    return eye(d, color, day);
}
