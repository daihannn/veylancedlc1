#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:texture_sampling.glsl>
#include <minecraft:oit.glsl>
#include <minecraft:terrainglobals.glsl>
#ifndef MULTIDRAW_TERRAIN
    #include <minecraft:chunksection.glsl>
#endif

uniform sampler2D Sampler0;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 texCoord0;
layout(location = 4) in float chunkVisibility;

#ifndef OIT_ALPHA_ONLY
layout(location = 5) in vec3 snowPosition;
layout(location = 6) in vec3 snowLighting;
layout(location = 7) flat in int snowSurface;
layout(location = 0) out vec4 fragColor;

float snowHash(vec2 cell, vec2 period) {
    vec3 p = fract(mod(cell, period).xyx * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

vec3 snowDrift(vec2 worldXZ) {
    vec2 p = vec2(worldXZ.x + worldXZ.y, worldXZ.y - worldXZ.x) * vec2(0.25, 0.625);
    vec2 cell = floor(p), f = fract(p);
    vec2 blend = f * f * (3.0 - 2.0 * f);
    vec2 slope = 6.0 * f * (1.0 - f);
    vec2 period = vec2(64.0, 160.0);
    float a = snowHash(cell, period), b = snowHash(cell + vec2(1.0, 0.0), period);
    float c = snowHash(cell + vec2(0.0, 1.0), period), d = snowHash(cell + vec2(1.0), period);
    return vec3(mix(mix(a, b, blend.x), mix(c, d, blend.x), blend.y),
                mix(b - a, d - c, blend.y) * slope.x, mix(c - a, d - b, blend.x) * slope.y);
}

vec3 applySnow(vec3 terrainColor) {
    bool rim = snowSurface == 2;
    float belowTop = 1.0 - fract(snowPosition.y);
    if (rim && belowTop > 0.16) return terrainColor;

    vec2 worldXZ = snowPosition.xz;
    vec3 drift = snowDrift(worldXZ);
    float coverage = mix(0.83, 0.97, smoothstep(0.08, 0.92, drift.x));
    float grain = snowHash(floor(worldXZ * 23.0), vec2(5888.0));
    grain = mix(grain, 0.5, smoothstep(4.0, 22.0, sphericalVertexDistance));
    float powder = mix(0.92, 1.02, grain) + dot(drift.yz, vec2(0.044, -0.052));

    float blueCast = max(0.0, snowLighting.b - max(snowLighting.r, snowLighting.g));
    vec3 light = snowLighting + blueCast * vec3(0.34, 0.29, -0.48);
    vec3 snow = vec3(0.985, 0.991, 1.0) * light * powder;
    if (rim) {
        float depth = mix(0.035, 0.14, drift.x);
        coverage *= (1.0 - smoothstep(depth * 0.38, depth, belowTop))
                  * (1.0 - smoothstep(22.0, 52.0, sphericalVertexDistance));
        snow *= 0.83;
    }
    return mix(terrainColor, snow, coverage);
}
#endif

vec4 calculateFinalColor(vec4 color) {
    #ifdef OIT_ACCUMULATE
    color = sampleColorForAccumulation(color);
    vec4 fogColor = vec4(FogColor.rgb * color.a, FogColor.a);
    #else
    vec4 fogColor = FogColor;
    #endif
    return apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, fogColor);
}

void main() {
    vec4 color = ((UseRgss & 1) == 1 ? sampleRGSS(Sampler0, texCoord0, 1.0f / TextureSize) : sampleNearest(Sampler0, texCoord0, 1.0f / TextureSize)) * vertexColor;
    #ifndef OIT_ALPHA_ONLY
    if (UseRgss < 0 && snowSurface != 0) {
        color.rgb = applySnow(color.rgb);
    }
    color = mix(FogColor * vec4(1, 1, 1, color.a), color, chunkVisibility);
    #endif
    #ifdef ALPHA_CUTOUT
    if (color.a < ALPHA_CUTOUT) {
        discard;
    }
    #endif

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
    fragColor = calculateFinalColor(color);
    #endif
}
