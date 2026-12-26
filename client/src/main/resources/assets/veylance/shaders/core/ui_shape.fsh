#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
layout(location = 0) in vec2 localUv;
layout(location = 1) in vec4 params;
layout(location = 0) out vec4 fragColor;
vec4 ringSample(vec2 p, float outerRadius, float thickness, float progress, vec3 accent) {
float radialDistance = length(p);
float middleRadius = outerRadius - thickness * 0.5;
float band = clamp(0.5 - (abs(radialDistance - middleRadius) - thickness * 0.5), 0.0, 1.0);
float angle = atan(p.x, -p.y);
float halfSweep = progress * 3.14159265;
float relativeAngle = mod(angle - halfSweep + 3.14159265, 6.2831853) - 3.14159265;
float filled = progress <= 0.0 ? 0.0 : progress >= 1.0 ? 1.0
: clamp(0.5 + (halfSweep - abs(relativeAngle)) * radialDistance, 0.0, 1.0);
float accentAlpha = filled * 0.95;
float restAlpha = (1.0 - filled) * 0.2;
return vec4(accent * accentAlpha + vec3(restAlpha), accentAlpha + restAlpha) * band;
}
void main() {
int styleId = int(floor(params.r * 255.0 + 0.5));
if (styleId == 13) discard;
if (styleId == 17) {
vec2 extent = 1.0 / max(fwidth(localUv), vec2(0.00001));
vec2 p = (localUv - vec2(0.5)) * extent;
float diameter = min(extent.x, extent.y);
float outerRadius = max(diameter * 0.5 - 0.75, 0.5);
float thickness = min(max(diameter * 0.17, 0.75), outerRadius);
vec4 ring = (ringSample(p + vec2(-0.25, -0.25), outerRadius, thickness, params.b, vec3(0.518, 0.545, 1.0))
+ ringSample(p + vec2(0.25, -0.25), outerRadius, thickness, params.b, vec3(0.518, 0.545, 1.0))
+ ringSample(p + vec2(-0.25, 0.25), outerRadius, thickness, params.b, vec3(0.518, 0.545, 1.0))
+ ringSample(p + vec2(0.25, 0.25), outerRadius, thickness, params.b, vec3(0.518, 0.545, 1.0))) * 0.25;
float alpha = ring.a * params.a * ColorModulator.a;
if (alpha <= 0.004) discard;
fragColor = vec4(ring.rgb / max(ring.a, 0.00001), alpha);
return;
}
vec2 pixelSize = max(fwidth(localUv), vec2(0.00001));
vec2 extent = 1.0 / pixelSize;
vec2 p = localUv * extent;
float radius = min(floor(params.g * 255.0 + 0.5), min(extent.x, extent.y) * 0.5);
vec2 q = abs(p - extent * 0.5) - (extent * 0.5 - radius);
float distanceToEdge = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
float coverage = clamp(0.5 - distanceToEdge, 0.0, 1.0);
int style = int(floor(params.r * 255.0 + 0.5));
if (coverage <= 0.0) discard;
if (styleId == 20 || styleId == 21 || styleId == 22) {
float vertical = smoothstep(0.0, 1.0, localUv.y);
float base = styleId == 22 ? mix(8.0, 5.0, vertical)
: styleId == 21 ? mix(22.0, 16.0, vertical) : mix(30.0, 21.0, vertical);
float gray = (base) / 255.0;
if (styleId == 21) {
float innerCoverage = clamp(-0.5 - distanceToEdge, 0.0, 1.0);
float strokeCoverage = max(coverage - innerCoverage, 0.0) / max(coverage, 0.0001);
gray = mix(gray, 1.0, strokeCoverage * (26.0 / 255.0));
}
fragColor = vec4(vec3(gray), coverage * params.a * ColorModulator.a * (styleId==22 ? 0.96 : 1.0));
return;
}
if (styleId == 18) {
float strokeWidth = max(1.0, floor(params.b * 255.0 + 0.5));
float inner = clamp(0.5 - (distanceToEdge + strokeWidth), 0.0, 1.0);
float alpha = max(0.0, coverage - inner) * params.a * ColorModulator.a;
if (alpha <= 0.0) discard;
fragColor = vec4(0.518, 0.545, 1.0, alpha);
return;
}
vec3 top = vec3(0.016, 0.016, 0.016);
vec3 bottom = top;
vec3 borderColor = vec3(0.52, 0.55, 1.0);
if (style == 1) {
top = vec3(1.0); bottom = top;
} else if (style == 2) {
top = vec3(0.102, 0.106, 0.125); bottom = vec3(0.086, 0.090, 0.106);
} else if (style == 3) {
top = vec3(0.133, 0.137, 0.157); bottom = vec3(0.110, 0.114, 0.133);
} else if (style == 4) {
top = vec3(0.176, 0.184, 0.208); bottom = vec3(0.149, 0.157, 0.180);
} else if (style == 5) {
top = vec3(0.518, 0.545, 1.00); bottom = vec3(0.518, 0.545, 1.00);
} else if (style == 6) {
top = vec3(0.227, 0.247, 0.420); bottom = vec3(0.165, 0.180, 0.310);
} else if (style == 7) {
top = vec3(0.052, 0.055, 0.083); bottom = vec3(0.065, 0.068, 0.100);
} else if (style == 8) {
top = vec3(0.105, 0.125, 0.165); bottom = vec3(0.070, 0.080, 0.110);
} else if (style == 9) {
top = vec3(0.23, 0.47, 0.71); bottom = vec3(0.14, 0.33, 0.55);
} else if (style == 10) {
top = vec3(0.055, 0.095, 0.145);
bottom = vec3(0.045, 0.075, 0.115);
} else if (style == 11) {
top = vec3(0.110, 0.130, 0.165); bottom = vec3(0.070, 0.085, 0.120);
} else if (style == 12) {
top = vec3(0.067, 0.071, 0.086); bottom = vec3(0.055, 0.059, 0.071);
} else if (style == 14) {
top = vec3(0.0157); bottom = top;
} else if (style == 15) {
top = vec3(1.0); bottom = top;
} else if (style == 16) {
top = vec3(0.0); bottom = top;
}
vec3 color = mix(top, bottom, clamp(localUv.y, 0.0, 1.0));
if (style == 7) {
vec2 fromCenter = (localUv - vec2(0.5, 0.46)) * vec2(1.15, 1.55);
float glow = exp(-dot(fromCenter, fromCenter) * 3.0);
color = mix(vec3(0.039, 0.041, 0.063), vec3(0.106, 0.107, 0.165), glow);
}
float surfaceAlpha = style == 1 ? (1.0 - 0.8 * localUv.y) : 1.0;
float borderWidth = floor(params.b * 255.0 + 0.5);
if (style == 14) {
bool body = borderWidth > 0.0 && p.y >= borderWidth;
color = body ? vec3(31.0 / 255.0) : vec3(24.0 / 255.0);
surfaceAlpha = 1.0;
float innerCoverage = clamp(-0.5 - distanceToEdge, 0.0, 1.0);
float strokeCoverage = max(coverage - innerCoverage, 0.0) / max(coverage, 0.0001);
color = mix(color, vec3(1.0), strokeCoverage * (26.0 / 255.0));
} else if (borderWidth > 0.0) {
float border = clamp(distanceToEdge + borderWidth + 0.5, 0.0, 1.0);
color = mix(color, borderColor, border * 0.12);
}
fragColor = vec4(color, coverage * params.a * surfaceAlpha);
fragColor.a *= ColorModulator.a;
}
