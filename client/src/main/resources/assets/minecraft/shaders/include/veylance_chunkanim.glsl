#ifndef VEYLANCE_CHUNKANIM_GLSL
#define VEYLANCE_CHUNKANIM_GLSL

// ChunkAnimation: offset of a vertex of a freshly loaded section.
// local: vertex position inside the section, origin: section origin relative to the camera,
// shape: style in bits 0-1, fade in bit 2, height step in bits 3-7, nearby in bit 8, progress: 0..1 since the section appeared.
// Without nearby, sections closer than 24 blocks stay in place and the effect ramps in up to 40 blocks (ChunkAnimation.NEAR_START).
vec3 veylance_chunk_offset(vec3 local, vec3 origin, int shape, float progress, out float fade) {
    vec3 center = origin + vec3(8.0);
    float amount = (shape & 256) != 0 ? 1.0 : smoothstep(24.0, 40.0, length(center));
    float p = clamp(progress, 0.0, 1.0);
    float rest = 1.0 - p;
    float height = float(((shape >> 3) & 31) + 1) * 2.0;
    int style = shape & 3;
    fade = (shape & 4) != 0 ? mix(1.0, smoothstep(0.0, 0.65, p), amount) : 1.0;

    vec3 offset;
    if (style == 0) {
        offset = vec3(0.0, -height * rest * rest * rest, 0.0);
    } else if (style == 1) {
        offset = vec3(0.0, height * rest * rest * abs(cos(4.712389 * p)), 0.0);
    } else if (style == 2) {
        vec2 away = length(center.xz) > 1.0e-3 ? normalize(center.xz) : vec2(0.0);
        offset = vec3(away.x, 0.0, away.y) * height * rest * rest * rest;
    } else {
        float grow = 1.0 - rest * rest * rest;
        offset = (local - vec3(8.0)) * (grow - 1.0);
    }
    return offset * amount;
}

#endif
