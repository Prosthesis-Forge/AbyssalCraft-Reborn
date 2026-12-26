#version 150

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;

in vec3 Position;
in vec2 UV0;
in vec4 Color;

out vec3 direction;
out vec2 at;
out vec4 tint;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    direction = IViewRotMat * Position;
    at = UV0 * vec2(2.0, -2.0) + vec2(-1.0, 1.0);
    tint = Color;
}
