// A hole that bends the light around itself. Rays run past it, fall in, or meet the glowing disc once or several times.

const float INNER = 2.4;
const float OUTER = 5.6;

vec4 disc(vec3 p, vec3 across, vec3 along, vec3 tint, float day) {
    float r = length(p);
    float width = (r - INNER) / (OUTER - INNER);
    if (width < 0.0 || width > 1.0) return vec4(0.0);
    float angle = atan(dot(p, along), dot(p, across));
    float around = angle - TURN * day * 80.0 + 5.0 * log(r);
    float wisps = clouds(vec3(2.2 * cos(around), 2.2 * sin(around), r * 2.6), 4);
    float rings = 0.55 + 0.45 * noise(vec3(r * 6.0, 3.0, 8.0));
    float body = smoothstep(0.0, 0.08, width) * pow(1.0 - width, 0.7) * rings * smoothstep(0.05, 0.50, wisps);
    // The side that comes closer shines brighter.
    float toward = 1.0 - 0.55 * cos(angle);
    vec3 heat = mix(vec3(1.0, 0.93, 0.78), vec3(0.66, 0.32, 0.92), smoothstep(0.05, 0.60, width));
    heat = mix(heat, vec3(0.16, 0.05, 0.36), smoothstep(0.45, 1.0, width));
    return vec4(heat * tint * toward * (0.25 + 2.6 * rings * wisps * wisps), clamp(body * 2.6, 0.0, 1.0));
}

vec4 black_hole(vec2 at, vec3 tint, float day) {
    vec2 screen = turned(0.35) * at * 6.4;
    if (dot(at, at) > 1.0) return vec4(0.0);
    vec3 normal = normalize(vec3(0.0, 1.0, -0.30));
    vec3 across = vec3(1.0, 0.0, 0.0);
    vec3 along = cross(normal, across);
    vec3 p = vec3(screen, -9.0);
    vec3 v = vec3(0.0, 0.0, 1.0);
    vec3 turn = cross(p, v);
    float bend = 1.5 * dot(turn, turn);
    vec3 color = vec3(0.0);
    float clear = 1.0;
    float nearest = 99.0;
    float side = dot(p, normal);
    for (int i = 0; i < 56; i++) {
        float r = length(p);
        nearest = min(nearest, r);
        if (r < 1.0) return vec4(color, 1.0);
        if (p.z > 9.0 || r > 14.0) break;
        float stride = clamp(0.16 * r, 0.08, 0.9);
        v -= p * (bend / (r * r * r * r * r)) * stride;
        vec3 next = p + v * stride;
        float other = dot(next, normal);
        if (side * other < 0.0) {
            vec4 met = disc(mix(p, next, side / (side - other)), across, along, tint, day);
            color += clear * met.a * met.rgb;
            clear *= 1.0 - met.a;
        }
        side = other;
        p = next;
    }
    float ring = exp(-abs(nearest - 1.55) * 9.0);
    color += clear * ring * mix(tint, vec3(1.0, 0.9, 0.8), 0.6) * 0.8;
    clear *= 1.0 - 0.9 * ring;
    // Close to the hole hardly any light gets past.
    float cover = 1.0 - clear * (1.0 - smoothstep(2.9, 2.1, nearest));
    color /= max(cover, 0.2);
    return vec4(1.0 - exp(-1.9 * color), cover);
}
