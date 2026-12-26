#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
uniform sampler2D Sampler0;
layout(location=0) in vec2 texUv;
layout(location=1) in vec4 tint;
layout(location=2) in vec2 localUv;
layout(location=3) flat in ivec2 shapeData;
layout(location=0) out vec4 fragColor;
// Catmull-Rom reconstruction for enlarged album artwork; texelFetch avoids double filtering.
vec4 cubicWeights(float t) {
    float t2 = t * t, t3 = t2 * t;
    return vec4(-0.5 * t + t2 - 0.5 * t3,
                1.0 - 2.5 * t2 + 1.5 * t3,
                0.5 * t + 2.0 * t2 - 1.5 * t3,
                -0.5 * t2 + 0.5 * t3);
}
vec4 cubicArtwork(vec2 uv) {
    ivec2 dimensions = textureSize(Sampler0, 0);
    vec2 pixel = uv * vec2(dimensions) - 0.5;
    ivec2 origin = ivec2(floor(pixel));
    vec2 part = fract(pixel);
    vec4 wx = cubicWeights(part.x), wy = cubicWeights(part.y);
    vec4 total = vec4(0.0);
    vec4 lower = vec4(1.0), upper = vec4(0.0);
    for (int y = 0; y < 4; ++y) {
        for (int x = 0; x < 4; ++x) {
            ivec2 at = clamp(origin + ivec2(x - 1, y - 1), ivec2(0), dimensions - 1);
            vec4 c = texelFetch(Sampler0, at, 0);
            c.rgb *= c.a;
            total += c * wx[x] * wy[y];
            if (x >= 1 && x <= 2 && y >= 1 && y <= 2) {
                lower = min(lower, c);
                upper = max(upper, c);
            }
        }
    }
    // Prevent ringing on high-contrast edges and transparent cover borders.
    return clamp(total, lower, upper);
}
void main() {
vec2 extent = 1.0 / max(fwidth(localUv), vec2(0.00001));
float radius = min(float(shapeData.x) / 16.0, min(extent.x, extent.y) * 0.5);
vec2 q = abs(localUv * extent - extent * 0.5) - (extent * 0.5 - radius);
float edge = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
float coverage = clamp(0.5 - edge, 0.0, 1.0);
vec2 dx = dFdx(texUv), dy = dFdy(texUv);
vec2 size = vec2(textureSize(Sampler0, 0));
vec2 footprint = vec2(length(dx * size), length(dy * size));
ivec2 taps = ivec2(clamp(ceil(footprint), vec2(1.0), vec2(8.0)));
vec4 accum = vec4(0.0);
bool cubic = (shapeData.y & 4) != 0 && max(footprint.x, footprint.y) <= 1.0;
if (cubic) {
    accum = cubicArtwork(texUv);
} else {
for (int y = 0; y < taps.y; ++y) {
    for (int x = 0; x < taps.x; ++x) {
        vec2 offset = (vec2(x, y) + 0.5) / vec2(taps) - 0.5;
        vec4 sampleColor = texture(Sampler0, texUv + dx * offset.x + dy * offset.y);
        accum += vec4(sampleColor.rgb * sampleColor.a, sampleColor.a);
    }
}
accum /= float(taps.x * taps.y);
}
vec4 filtered = accum.a > 0.00001 ? vec4(accum.rgb / accum.a, accum.a) : vec4(0.0);
fragColor = filtered * tint;
fragColor.a *= coverage * ColorModulator.a;
if (fragColor.a <= 0.0) discard;
}
