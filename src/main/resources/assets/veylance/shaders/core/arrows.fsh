#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
layout(location=0) in vec2 localUv;
layout(location=1) in vec4 fillColor;
layout(location=2) flat in ivec2 shapeData;
layout(location=0) out vec4 fragColor;
const float EXTENT = 2.2;
const vec2 APEX = vec2(0.0, 0.42);
const vec2 WING = vec2(0.88, -0.26);
const float RADIUS = 0.23;
const float BEND = 0.2;
const float REACH = 1.0;
vec3 vivid(vec3 color, float amount) {
return clamp(mix(vec3(dot(color, vec3(0.299, 0.587, 0.114))), color, amount), 0.0, 1.0);
}
void main() {
vec2 p = vec2(localUv.x * 2.0 - 1.0, 1.0 - localUv.y * 2.0) * EXTENT;
float pixel = max(length(vec2(dFdx(p.x), dFdy(p.x))), 0.0001);
vec2 q = vec2(abs(p.x), p.y + BEND * p.x * p.x);
vec2 arm = WING - APEX;
float along = clamp(dot(q - APEX, arm) / dot(arm, arm), 0.0, 1.0);
float spine = length(q - APEX - arm * along);
float edge = spine - RADIUS;
float body = clamp(0.5 - edge / pixel, 0.0, 1.0);
vec3 tint = vivid(fillColor.rgb / max(max(fillColor.r, fillColor.g), max(fillColor.b, 0.001)), 1.5);
float phase = float(shapeData.x) / 1000.0;
float gain = float(shapeData.y) / 1000.0;
float sweep = (along - (phase * 1.7 - 0.35)) * 4.5;
float flare = exp(-sweep * sweep);
float hot = pow(clamp(1.0 - spine / RADIUS, 0.0, 1.0), 2.2);
vec3 surface = mix(tint * (1.0 - 0.15 * along), vec3(1.0), clamp(hot * 0.95 + flare * 0.3, 0.0, 1.0));
float halo = 1.2 * exp(-spine * 6.0) + 0.75 * exp(-spine * 2.4);
halo *= (1.0 - smoothstep(REACH * 0.4, REACH, max(edge, 0.0))) * gain * (1.0 + 0.5 * flare);
halo *= 1.0 - 0.7 * body;
float alpha = fillColor.a * ColorModulator.a;
vec3 light = (surface * body + vivid(tint, 1.6) * halo) * alpha;
fragColor = vec4(light * ColorModulator.rgb, body * 0.85 * alpha);
if (fragColor.a <= 0.0 && max(light.r, max(light.g, light.b)) <= 0.001) discard;
}
