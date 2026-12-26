#version 150

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
#moj_import <light.glsl>
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

out vec2 at;
out vec4 tint;
out vec4 lit;
out vec4 wound;
out vec3 normal;
out vec3 direction;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    at = UV0;
    tint = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
    lit = texelFetch(Sampler2, UV2 / 16, 0);
    wound = texelFetch(Sampler1, UV1, 0);
    normal = Normal;
    direction = Position;
}
