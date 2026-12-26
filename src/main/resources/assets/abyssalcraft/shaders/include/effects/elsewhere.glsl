// What lies behind a portal to a place without a sky of its own: lights and shadows that drift past each other.

vec3 sky(vec3 d, ivec3 cell, float day) {
    vec3 drift = vec3(12.0 * cos(TURN * day), 12.0 * sin(TURN * day), 0.0);
    float low = clouds(d * 3.0 + drift, 4);
    float high = threads(d * 5.0 - drift + 2.0 * low);
    return vec3(0.05 + 0.55 * low * low + 0.45 * pow(high, 7.0)) + stars(cell, 0.01, day);
}
