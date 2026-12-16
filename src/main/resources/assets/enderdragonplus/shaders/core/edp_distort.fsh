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


uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;
layout(location = 2) in vec3 viewNormal;
layout(location = 3) in vec3 viewDir;

layout(location = 0) out vec4 fragColor;

void main() {
    float t = GameTime * 1200.0;
    vec2 screenUv = gl_FragCoord.xy / ScreenSize;
    float strength = EdpParams.x * vertexColor.a;
    float mode = EdpParams.y;
    vec2 offset = vec2(0.0);
    float mask = 1.0;
    if (mode < 0.5) {
        vec3 nrm = normalize(viewNormal);
        float facing = abs(dot(nrm, normalize(viewDir)));
        mask = smoothstep(0.0, 0.5, facing);
        vec2 swirl = vec2(-nrm.y, nrm.x);
        offset = (nrm.xy * 0.6 + swirl * 0.8) * facing * strength;
    } else {
        vec2 p = texCoord0 * 2.0 - 1.0;
        float n1 = texture(Sampler1, texCoord0 * EdpParams.z + vec2(t * EdpParams.w, -t * EdpParams.w * 0.7)).r;
        float n2 = texture(Sampler1, texCoord0 * EdpParams.z * 1.3 - vec2(0.0, t * EdpParams.w)).g;
        if (mode < 1.5) {
            float w = 0.38 * (1.0 - p.y * p.y);
            mask = smoothstep(w + 0.25, w * 0.4, abs(p.x)) * smoothstep(1.0, 0.85, abs(p.y));
        } else {
            mask = exp(-abs(p.y) * 3.0);
        }
        offset = (vec2(n1, n2) - 0.5) * strength * 2.0;
    }
    if (mask < 0.004) {
        discard;
    }
    vec3 col = texture(Sampler0, clamp(screenUv + offset * mask, vec2(0.001), vec2(0.999))).rgb;
    col = mix(col, col * vertexColor.rgb * 1.5, 0.25 * mask);
    fragColor = vec4(col * ColorModulator.rgb, mask);
}
