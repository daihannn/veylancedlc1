#ifndef VEYLANCE_TORCH_GLSL
#define VEYLANCE_TORCH_GLSL

#include <minecraft:globals.glsl>

vec3 veylance_torch_light(float distanceToCamera) {
    float strength = float((UseRgss >> 24) & 0x7F) / 127.0;
    if (strength == 0.0) return vec3(0.0);
    float radius = float((UseRgss >> 16) & 0xFF) * 0.25;
    float falloff = 1.0 - smoothstep(0.0, radius, distanceToCamera);
    return vec3(1.0, 0.88, 0.68) * (strength * falloff * falloff);
}

vec3 veylance_apply_torch_light(vec3 ambient, vec3 torchLight) {
    return max(ambient, torchLight) + ambient * torchLight * 0.35;
}

#endif
