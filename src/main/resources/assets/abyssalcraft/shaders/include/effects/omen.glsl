// A sign on the ground. A ring of marks stands around it, and cracks of light spread from its middle until the blow comes.

vec4 omen(vec2 at, vec3 tint, float filled, float day) {
    float r = length(at);
    if (r > 1.0) return vec4(0.0);
    float angle = atan(at.y, at.x);
    float flow = 9.0 * sin(TURN * day * 30.0);
    float crack = pow(threads(vec3(at * 5.0, flow * 0.3)), 6.0);
    float small = noise(vec3(at * 11.0, flow));
    float rim = smoothstep(0.88, 0.92, r) * (0.75 + 0.25 * small);
    // The marks turn against the clock while the area fills.
    float around = angle / TURN * 14.0 + filled * 1.5;
    float mark = step(0.30, fract(around)) * step(0.70, r) * step(r, 0.82) * step(0.35, noise(vec3(floor(around) * 7.0, r * 22.0, 4.0)));
    float front = exp(-abs(r - filled * 0.88) * 22.0);
    float inside = step(r, filled * 0.88);
    float cover = max(max(rim, mark * 0.9), max(front, inside * (0.16 + 0.84 * crack)));
    vec3 hot = mix(tint, vec3(1.0), 0.6);
    vec3 color = mix(tint * 0.75, hot, max(front, crack * inside) * (0.4 + 0.6 * filled));
    return vec4(color, cover * (0.55 + 0.45 * filled));
}
