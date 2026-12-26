// Noise, stars and pixels. The same numbers come out on every graphics card, because only integers are mixed.

const float TURN = 6.2831853;
const float QUARTER = 0.7853982;

float hash(ivec3 p) {
    uint h = uint(p.x) * 0x9E3779B1u ^ uint(p.y) * 0x85EBCA77u ^ uint(p.z) * 0xC2B2AE3Du;
    h = (h ^ h >> 15) * 0x2C1B3C6Du;
    h = (h ^ h >> 12) * 0x297A2D39u;
    return float((h ^ h >> 15) & 0xFFFFFFu) / 16777215.0;
}

// Smooth noise between 0 and 1.
float noise(vec3 p) {
    vec3 cell = floor(p);
    vec3 f = p - cell;
    f = f * f * (3.0 - 2.0 * f);
    ivec3 c = ivec3(cell);
    vec4 low = vec4(hash(c), hash(c + ivec3(1, 0, 0)), hash(c + ivec3(0, 1, 0)), hash(c + ivec3(1, 1, 0)));
    vec4 high = vec4(hash(c + ivec3(0, 0, 1)), hash(c + ivec3(1, 0, 1)), hash(c + ivec3(0, 1, 1)), hash(c + ivec3(1, 1, 1)));
    vec4 a = mix(low, high, f.z);
    vec2 b = mix(a.xy, a.zw, f.y);
    return mix(b.x, b.y, f.x);
}

const mat3 TILT = mat3(0.00, 1.60, 1.20, -1.60, 0.72, -0.96, -1.20, -0.96, 1.28);

// Clouds: noise in several sizes.
float clouds(vec3 p, int octaves) {
    float sum = 0.0;
    float weight = 0.5;
    for (int i = 0; i < octaves; i++) {
        sum += weight * noise(p);
        p = TILT * p + 17.3;
        weight *= 0.5;
    }
    return sum / (1.0 - 2.0 * weight + weight);
}

// Threads: bright where the noise crosses its middle.
float threads(vec3 p) {
    return 1.0 - abs(2.0 * noise(p) - 1.0);
}

mat2 turned(float angle) {
    float s = sin(angle);
    float c = cos(angle);
    return mat2(c, s, -s, c);
}

// The pixels of the sky lie on the six sides of a cube, bent so that all of them look about as large.
vec3 pixel(vec3 direction, float size, out ivec3 cell) {
    vec3 a = abs(direction);
    vec3 cube = direction / max(a.x, max(a.y, a.z));
    vec3 even = atan(cube) / QUARTER;
    vec3 grid = floor(even * size);
    cell = ivec3(grid);
    vec3 middle = tan((grid + 0.5) / size * QUARTER);
    vec3 main = step(vec3(0.9999), abs(cube));
    return normalize(mix(middle, sign(cube), main));
}

// One star per pixel at most. They twinkle a whole number of times in a day of the game, so that nothing jumps at its end.
vec3 stars(ivec3 cell, float share, float day) {
    float seed = hash(cell);
    if (seed > share) return vec3(0.0);
    float bright = pow(hash(cell + 91), 5.0);
    float twinkle = 0.75 + 0.25 * sin(TURN * (day * floor(150.0 + 350.0 * hash(cell + 37)) + seed / share));
    vec3 tint = mix(vec3(1.0, 0.72, 0.55), vec3(0.65, 0.8, 1.0), hash(cell + 53));
    return tint * twinkle * (0.18 + 0.95 * bright);
}

// Dither, so that dark colours do not form bands.
vec3 stepped(vec3 color, ivec3 cell, float levels) {
    return floor(color * levels + hash(cell + 7)) / levels;
}
