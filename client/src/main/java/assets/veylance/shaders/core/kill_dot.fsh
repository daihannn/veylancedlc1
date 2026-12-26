#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
float aastepw(float edge0, float edge1, float x, float px) {
float mid = 0.5 * (edge0 + edge1);
float halfWidth = max(0.5 * abs(edge1 - edge0), px);
return smoothstep(mid - halfWidth, mid + halfWidth, x);
}
float aastep(float edge0, float edge1, float x) { return aastepw(edge0, edge1, x, fwidth(x)); }
void main() {
float px = 2.0 * length(fwidth(texCoord));
if (texCoord.x >= 10.0) {
vec2 p = vec2(texCoord.x - 10.0, texCoord.y) * 2.0 - 1.0;
float r = length(p);
float glow = exp(-r * r * 2.4) * (1.0 - aastepw(0.82, 1.0, r, px));
float ring = aastepw(0.42, 0.58, r, px) * (1.0 - aastepw(0.78, 0.96, r, px));
float light = max(glow, ring * 0.55);
if (light < 0.003) {
discard;
}
fragColor = vec4(mix(vertexColor.rgb, vec3(1.0), glow * 0.55), vertexColor.a * light) * ColorModulator;
return;
}
if (texCoord.x >= 8.0) {
vec2 p = vec2(texCoord.x - 8.0, texCoord.y);
float across = abs(p.x * 2.0 - 1.0);
float core = 1.0 - aastepw(0.02, 0.11, across, px);
float glow = exp(-across * across * 22.0);
float along = mix(1.0, 0.35, p.y);
float light = max(core, glow * 0.85) * along * (1.0 - smoothstep(0.92, 1.0, p.y));
if (light < 0.003) {
discard;
}
fragColor = vec4(mix(vertexColor.rgb, vec3(1.0), core * 0.7), vertexColor.a * light) * ColorModulator;
return;
}
if (texCoord.x >= 6.0) {
vec2 p = vec2(texCoord.x - 6.0, texCoord.y) * 2.0 - 1.0;
float r = length(p);
if (r > 1.0 + px) {
discard;
}
float top = length(p - vec2(0.0, 0.5)), bottom = length(p - vec2(0.0, -0.5));
float yang = aastepw(0.0, 0.0, p.x, px);
yang = mix(yang, 1.0, 1.0 - aastepw(0.5, 0.5, top, px));
yang = mix(yang, 0.0, 1.0 - aastepw(0.5, 0.5, bottom, px));
yang = mix(yang, 0.0, 1.0 - aastepw(0.125, 0.125, top, px));
yang = mix(yang, 1.0, 1.0 - aastepw(0.125, 0.125, bottom, px));
float rim = aastepw(0.82, 0.96, r, px);
float edge = 1.0 - aastepw(0.97, 1.0, r, px);
float light = mix(0.22 + yang * 0.78, 1.0, rim) * edge;
vec3 rgb = mix(vertexColor.rgb * 0.35, mix(vertexColor.rgb, vec3(1.0), 0.55), yang);
rgb = mix(rgb, vec3(1.0), rim * 0.65);
fragColor = vec4(rgb, vertexColor.a * light) * ColorModulator;
return;
}
if (texCoord.x >= 4.0) {
vec2 p = vec2(texCoord.x - 4.0, texCoord.y) * 2.0 - 1.0;
vec2 q = vec2(p.x, -p.y);
float taper = 1.18 + 0.45 * clamp(-q.y, 0.0, 1.0);
float body = 1.0 - aastepw(0.52, 0.76, length(vec2(q.x * taper, q.y * 0.88 + 0.08)), px);
float notch = 1.0 - smoothstep(0.0, 0.26, length(vec2(q.x, q.y - 0.5)));
float petal = body * (1.0 - 0.75 * notch);
float vein = exp(-abs(q.x) * 14.0) * smoothstep(-0.7, 0.2, q.y) * 0.22 * body;
float light = petal + vein;
if (light < 0.02) {
discard;
}
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), vein + (q.y + 1.0) * 0.09);
fragColor = vec4(rgb, vertexColor.a * light) * ColorModulator;
return;
}
if (texCoord.x >= 2.0) {
vec2 g = (texCoord - vec2(2.0, 0.0)) * 2.0 - 1.0;
float soft = exp(-dot(g, g) * 3.0) * (1.0 - aastepw(0.8, 1.0, length(g), px));
if (soft < 0.003) {
discard;
}
fragColor = vec4(vertexColor.rgb, vertexColor.a * soft) * ColorModulator;
return;
}
vec2 p = texCoord * 2.0 - 1.0;
float core = 1.0 - aastepw(0.34, 0.46, length(p), px);
float glow = exp(-dot(p, p) * 4.0) * 0.55;
float light = max(core, glow);
if (light < 0.003) {
discard;
}
fragColor = vec4(mix(vertexColor.rgb, vec3(1.0), core * 0.45), vertexColor.a * light) * ColorModulator;
}
