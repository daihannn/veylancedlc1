#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
uniform sampler2D Sampler0;
layout(location = 0) in vec2 localUv;
layout(location = 1) in vec4 params;
layout(location = 2) in vec2 backdropUv;
layout(location = 0) out vec4 fragColor;
float softLight(float baseColor, float blend) {
if (blend <= 0.5) {
return baseColor - (1.0 - 2.0 * blend) * baseColor * (1.0 - baseColor);
}
float dodge = baseColor <= 0.25
? ((16.0 * baseColor - 12.0) * baseColor + 4.0) * baseColor
: sqrt(baseColor);
return baseColor + (2.0 * blend - 1.0) * (dodge - baseColor);
}
void main() {
vec2 pixelSize = max(fwidth(localUv), vec2(0.00001));
vec2 extent = 1.0 / pixelSize;
vec2 p = localUv * extent;
float radius = min(floor(params.g * 255.0 + 0.5), min(extent.x, extent.y) * 0.5);
vec2 q = abs(p - extent * 0.5) - (extent * 0.5 - radius);
float edge = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
float coverage = clamp(0.5 - edge, 0.0, 1.0);
if (coverage <= 0.0) discard;
int style = int(floor(params.r * 255.0 + 0.5));
if (style == 20 || style == 21 || style == 22) {
vec2 screenSpan = vec2(dFdx(backdropUv.x) / dFdx(localUv.x),
dFdy(backdropUv.y) / dFdy(localUv.y));
vec2 centerUv = backdropUv + (vec2(0.5) - localUv) * screenSpan;
float blurred = dot(texture(Sampler0, backdropUv).rgb, vec3(0.2126, 0.7152, 0.0722));
float reference = dot(texture(Sampler0, centerUv).rgb, vec3(0.2126, 0.7152, 0.0722));
float contrast = clamp((blurred - reference) / max(reference, 0.003) * 2.0, -1.0, 1.0);
float vertical = smoothstep(0.0, 1.0, localUv.y);
float base = style == 22 ? mix(8.0, 5.0, vertical)
: style == 21 ? mix(22.0, 16.0, vertical) : mix(30.0, 21.0, vertical);
float gray = (base + contrast * (style == 22 ? 1.1 : 2.0)) / 255.0;
if (style == 21) {
float innerCoverage = clamp(-0.5 - edge, 0.0, 1.0);
float strokeCoverage = max(coverage - innerCoverage, 0.0) / max(coverage, 0.0001);
gray = mix(gray, 1.0, strokeCoverage * (26.0 / 255.0));
}
fragColor = vec4(vec3(gray), coverage * params.a * ColorModulator.a * (style==22 ? 0.96 : 1.0));
return;
}
if (style == 14) {
float headerHeight = floor(params.b * 255.0 + 0.5);
bool body = headerHeight > 0.0 && p.y >= headerHeight;
vec3 fill = body ? vec3(31.0 / 255.0) : vec3(24.0 / 255.0);
float innerCoverage = clamp(-0.5 - edge, 0.0, 1.0);
float strokeCoverage = max(coverage - innerCoverage, 0.0) / max(coverage, 0.0001);
fill = mix(fill, vec3(1.0), strokeCoverage * (26.0 / 255.0));
fragColor = vec4(fill, coverage * params.a * ColorModulator.a);
return;
}
vec3 top = vec3(0.071, 0.075, 0.090);
vec3 bottom = vec3(0.055, 0.059, 0.071);
if (style == 1) {
top = vec3(0.100, 0.130, 0.155); bottom = vec3(0.063, 0.075, 0.090);
} else if (style == 2) {
top = vec3(0.122, 0.145, 0.175); bottom = vec3(0.075, 0.085, 0.105);
} else if (style == 3) {
top = vec3(0.125, 0.145, 0.165); bottom = vec3(0.087, 0.100, 0.115);
} else if (style == 4) {
top = vec3(0.175, 0.205, 0.245); bottom = vec3(0.120, 0.145, 0.175);
} else if (style == 8) {
top = vec3(0.105, 0.125, 0.165); bottom = vec3(0.070, 0.080, 0.110);
} else if (style == 14) {
top = vec3(0.0157); bottom = top;
} else if (style == 12) {
top = vec3(0.055, 0.065, 0.085); bottom = vec3(0.045, 0.050, 0.068);
}
vec3 base = mix(top, bottom, clamp(localUv.y, 0.0, 1.0));
if (style == 14 || style == 19) {
float detail = floor(params.b * 255.0 + 0.5);
float pad = style == 19 ? detail : 0.0;
float headerHeight = style == 14 ? detail : 0.0;
float panelEdge = edge + pad;
float fade = params.a * ColorModulator.a;
if (panelEdge >= 0.5) discard;
float glassCoverage = clamp(0.5 - panelEdge, 0.0, 1.0);
vec3 blurred = texture(Sampler0, backdropUv).rgb;
float headerTint = style == 14 ? 0.74 : 0.8;
float tint = headerHeight > 0.0 && p.y >= headerHeight ? 0.68 : headerTint;
vec3 fill = mix(blurred, vec3(4.0 / 255.0), tint);
float inside = max(-panelEdge, 0.0);
float rim = smoothstep(1.35, 0.35, inside);
vec3 stroke = vec3(softLight(fill.r, 1.0), softLight(fill.g, 1.0), softLight(fill.b, 1.0));
if (style == 14) fill = mix(fill, stroke, rim * 0.75);
fragColor = vec4(fill, glassCoverage * fade);
return;
}
float borderWidth = floor(params.b * 255.0 + 0.5);
vec3 blurred = texture(Sampler0, backdropUv).rgb;
if (borderWidth > 0.0) {
float border = clamp(edge + borderWidth + 0.5, 0.0, 1.0);
base = mix(base, vec3(0.48, 0.69, 0.91), border * 0.12);
}
fragColor = vec4(mix(blurred, base, 0.90), coverage * params.a) * ColorModulator;
}
