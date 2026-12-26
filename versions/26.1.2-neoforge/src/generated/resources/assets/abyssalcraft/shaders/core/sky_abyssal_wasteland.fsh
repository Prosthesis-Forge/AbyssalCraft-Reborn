#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:globals.glsl>
#moj_import <abyssalcraft:shared.glsl>
#moj_import <abyssalcraft:skies/abyssal_wasteland.glsl>

in vec3 direction;

out vec4 fragColor;

void main() {
    ivec3 cell;
    vec3 middle = pixel(normalize(direction), 256.0, cell);
    fragColor = vec4(stepped(sky(middle, cell, GameTime), cell, 64.0), 1.0) * ColorModulator;
}
