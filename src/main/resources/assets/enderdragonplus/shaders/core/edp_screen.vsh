#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
layout(std140) uniform EdpUniforms {
    vec4 EdpParams;
    vec4 EdpTint;
    vec2 ScreenSize;
    float GameTime;
};


layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;


layout(location = 0) out vec2 texCoord0;

void main() {
    gl_Position = vec4(Position, 1.0);
    texCoord0 = UV0;
}
