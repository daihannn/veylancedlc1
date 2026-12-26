#ifndef VEYLANCE_FOGBLUR_GLSL
#define VEYLANCE_FOGBLUR_GLSL

#include <minecraft:globals.glsl>

float fogBlurStart() { return float((MenuBlurRadius >> 4) & 0x7F) * 2.0; }
float fogBlurEnd() { return max(float((MenuBlurRadius >> 11) & 0x7F) * 2.0, fogBlurStart() + 2.0); }
float fogBlurStrength() { return float((MenuBlurRadius >> 18) & 0xF); }

float fogBlurDistance(float depth, vec2 uv, float aspect) {
    float farPlane = float((MenuBlurRadius >> 22) & 0x1F) * 64.0;
    if (farPlane < 64.0) farPlane = 2048.0;
    float nearPlane = 0.05;
    bool zeroToOne = ((MenuBlurRadius >> 31) & 1) == 1;
    float m22 = zeroToOne ? nearPlane / (farPlane - nearPlane) : (nearPlane + farPlane) / (farPlane - nearPlane);
    float m32 = (zeroToOne ? nearPlane * farPlane : 2.0 * nearPlane * farPlane) / (farPlane - nearPlane);
    float ndc = zeroToOne ? depth : 2.0 * depth - 1.0;
    float z = m32 / max(ndc + m22, 1.0e-6);
    float tanHalf = tan(radians(20.0 + float((MenuBlurRadius >> 27) & 0xF) * 8.0) * 0.5);
    vec2 ray = (uv * 2.0 - 1.0) * vec2(tanHalf * aspect, tanHalf);
    return z * length(vec3(ray, 1.0));
}

float fogBlurFactor(float depth, vec2 uv, float aspect) {
    return smoothstep(fogBlurStart(), fogBlurEnd(), fogBlurDistance(depth, uv, aspect));
}

#endif
