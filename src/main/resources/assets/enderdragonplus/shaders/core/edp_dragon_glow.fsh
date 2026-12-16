#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 6) in vec2 texCoord0;

layout(location = 0) out vec4 fragColor;

float glow_fog_fade(float distance, float start, float end) {
    if (distance <= start) {
        return 1.0;
    }
    if (distance >= end) {
        return 0.0;
    }
    return 1.0 - smoothstep(start, end, distance);
}

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    float fade = min(
        glow_fog_fade(sphericalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd),
        glow_fog_fade(cylindricalVertexDistance, FogRenderDistanceStart, FogRenderDistanceEnd)
    );
    fragColor = color * fade;
}
