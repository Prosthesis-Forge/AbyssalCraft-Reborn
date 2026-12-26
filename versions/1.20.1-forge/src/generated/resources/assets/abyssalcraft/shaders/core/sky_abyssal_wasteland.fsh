#version 150

uniform vec4 ColorModulator;
uniform float GameTime;
#moj_import <abyssalcraft:shared.glsl>
#moj_import <abyssalcraft:skies/abyssal_wasteland.glsl>

in vec3 direction;

out vec4 fragColor;

void main() {
    ivec3 cell;
    vec3 middle = pixel(normalize(direction), 256.0, cell);
    fragColor = vec4(stepped(sky(middle, cell, GameTime), cell, 64.0), 1.0) * ColorModulator;
}
