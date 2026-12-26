// The plague that creeps over the ground, one layer of it. The height is 0 at the bottom and 1 on top, and the spread says how
// far the fog has come. It covers all of the ground up to its front, which reaches out in tongues, and is torn on top.

vec4 plague_fog(vec2 at, float height, float spread, float day) {
    float far = length(at);
    if (far > 1.0) return vec4(0.0);
    float turning = TURN * day;
    // It turns around its middle, faster on top, and rolls while it drifts.
    vec2 place = turned(turning * 10.0 + height * 0.3 + far * 0.35) * at * 7.0;
    float rolling = 0.9 * sin(turning * 70.0) + height * 0.8;
    float thick = clouds(vec3(place, rolling), 4);
    float billow = smoothstep(0.30, 0.68, thick);
    float tongues = noise(vec3(place * 1.4, rolling + 9.0)) - 0.5;
    float front = smoothstep(0.0, 0.14, spread * 1.12 - far - tongues * 0.18) * smoothstep(1.0, 0.92, far);
    // The signs on the ground have to show through, so it is never thick.
    float cover = front * mix(0.32 + 0.16 * billow, 0.24 * billow * billow, smoothstep(0.0, 0.7, height));
    vec3 color = mix(vec3(0.17, 0.05, 0.06), vec3(0.62, 0.36, 0.25), clamp(billow * 0.65 + height * 0.45 - 0.1, 0.0, 1.0));
    // Embers of the plague glow deep in it.
    float ember = pow(threads(vec3(place * 1.6, rolling * 1.3 + 4.0)), 18.0) * smoothstep(0.55, 0.0, height) * billow;
    color += vec3(0.75, 0.26, 0.07) * ember * 0.6;
    // The front itself is brighter, so that one sees it come.
    color += vec3(0.28, 0.10, 0.04) * front * (1.0 - smoothstep(0.0, 0.2, spread * 1.12 - far));
    return vec4(color, cover);
}
