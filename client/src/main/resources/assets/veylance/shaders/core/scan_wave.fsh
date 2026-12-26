#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D DepthSampler;
layout(std140) uniform ScanData {
mat4 invViewMat;
mat4 invProjMat;
vec4 cameraPos;
vec4 centerRadius;
vec4 color;
vec4 screenData;
vec4 fadeData;
};
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
float clipZ(float d) {
return fadeData.y > 0.5 ? d : d * 2.0 - 1.0;
}
bool isSky(float d) {
return d <= 0.000001 || d >= 1.0;
}
vec3 worldAt(vec2 uv, float depth) {
vec4 view = invProjMat * vec4(uv * 2.0 - 1.0, clipZ(depth), 1.0);
view /= view.w;
return cameraPos.xyz + (invViewMat * vec4(view.xyz, 0.0)).xyz;
}
float hash(vec3 p) {
return fract(sin(dot(p, vec3(127.1, 311.7, 74.7))) * 43758.5453);
}
float gridLines(vec3 world) {
vec3 f = abs(fract(world + 0.5) - 0.5);
vec3 w = fwidth(world) * 1.5;
vec3 lines = 1.0 - smoothstep(vec3(0.0), w, f);
return clamp(max(max(lines.x * lines.y, lines.y * lines.z), lines.x * lines.z) * 1.0
+ max(max(lines.x, lines.y), lines.z) * 0.35, 0.0, 1.0);
}
void main() {
float depth = texture(DepthSampler, screenUv).r;
if (isSky(depth)) discard;
vec3 world = worldAt(screenUv, depth);
float radius = centerRadius.w, band = max(screenData.z, 0.5), time = screenData.w;
float dist = distance(world, centerRadius.xyz);
float behind = (radius - dist) / band;
int mode = int(fadeData.z + 0.5);
vec3 rgb = color.rgb;
float light = 0.0;
vec3 tint = rgb;
if (mode == 0) {
if (behind < -0.05 || behind > 1.0) discard;
float front = exp(-abs(behind) * 40.0);
float trail = behind > 0.0 ? pow(1.0 - behind, 2.0) : 0.0;
float grid = gridLines(world) * trail;
light = front * 1.4 + trail * 0.25 + grid * 0.9;
tint = mix(rgb, vec3(1.0), front * 0.6);
} else if (mode == 1) {
if (behind < -0.02 || behind > 1.0) discard;
float trail = behind > 0.0 ? 1.0 - behind : 0.0;
float scan = 0.55 + 0.45 * sin(world.y * 40.0 - time * 12.0);
vec2 texel = 1.0 / screenData.xy;
float dl = distance(worldAt(screenUv - vec2(texel.x, 0.0), texture(DepthSampler, screenUv - vec2(texel.x, 0.0)).r), world);
float dr = distance(worldAt(screenUv + vec2(texel.x, 0.0), texture(DepthSampler, screenUv + vec2(texel.x, 0.0)).r), world);
float du = distance(worldAt(screenUv + vec2(0.0, texel.y), texture(DepthSampler, screenUv + vec2(0.0, texel.y)).r), world);
float dd = distance(worldAt(screenUv - vec2(0.0, texel.y), texture(DepthSampler, screenUv - vec2(0.0, texel.y)).r), world);
float edge = smoothstep(0.15, 0.6, max(max(dl, dr), max(du, dd)) / max(1.0, length(world - cameraPos.xyz) * 0.04));
float flicker = 0.85 + 0.15 * step(0.5, fract(sin(floor(time * 18.0)) * 43758.5));
float front = exp(-abs(behind) * 30.0);
light = (trail * (0.18 + 0.3 * scan) + edge * trail * 1.2 + front) * flicker;
tint = mix(rgb, vec3(1.0), edge * 0.4 + front * 0.5);
} else if (mode == 2) {
if (behind < -0.05 || behind > 3.0) discard;
float rings = 0.0;
for (int i = 0; i < 4; i++) {
float at = behind - float(i) * 0.7;
rings += exp(-abs(at) * (30.0 + float(i) * 10.0)) * pow(0.55, float(i));
}
float wash = behind > 0.0 ? exp(-behind * 2.0) * 0.12 : 0.0;
light = rings * 1.3 + wash;
tint = mix(rgb, vec3(1.0), clamp(rings - 0.6, 0.0, 1.0) * 0.5);
} else {
vec3 cell = floor(world - 0.001 * sign(world - cameraPos.xyz));
float delay = hash(cell) * 0.6;
float local = behind - delay;
if (local < 0.0 || local > 1.2) discard;
float pop = exp(-local * 3.5) * smoothstep(0.0, 0.08, local);
float grid = gridLines(world);
light = pop * (0.25 + grid * 1.2);
tint = mix(rgb, vec3(1.0), grid * pop * 0.4);
}
light *= fadeData.x;
if (light < 0.003) discard;
fragColor = vec4(tint * light, 0.0);
}
