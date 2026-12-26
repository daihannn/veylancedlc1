#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D DepthSampler;
layout(std140) uniform TargetScanData {
mat4 invViewMat;
mat4 invProjMat;
vec4 cameraData;
vec4 target;
vec4 colorA;
vec4 colorB;
vec4 params;
};
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
float clipZ(float d) { return cameraData.x > 0.5 ? d : d * 2.0 - 1.0; }
vec3 viewAt(vec2 uv, float depth) {
vec4 view = invProjMat * vec4(uv * 2.0 - 1.0, clipZ(depth), 1.0);
view /= view.w;
return (invViewMat * vec4(view.xyz, 0.0)).xyz;
}
float hash(vec3 p) { return fract(sin(dot(p, vec3(127.1, 311.7, 74.7))) * 43758.5453); }
void main() {
float depth = texture(DepthSampler, screenUv).r;
if (depth <= 0.000001 || depth >= 1.0) discard;
vec3 p = viewAt(screenUv, depth);
vec3 rel = p - target.xyz;
float height = max(target.w, 0.3), width = max(colorA.w, 0.3), time = colorB.w;
float alpha = params.x, strength = params.y;
bool glowPass = params.z > 0.5;
float phase = time * 0.9;
float sweep = 0.5 - 0.5 * cos(phase);
float dir = sin(phase) >= 0.0 ? 1.0 : -1.0;
float bandY = mix(-0.04, 1.04, sweep) * height;
vec3 bandCenter = vec3(0.0, bandY, 0.0);
float v = rel.y / height;
float radial = length(rel.xz);
float reach = width * 0.5 * 1.5 + 0.12;
float body = (1.0 - smoothstep(reach * 0.75, reach, radial))
* smoothstep(-0.05, 0.02, v) * (1.0 - smoothstep(1.0, 1.08, v));
float off = rel.y - bandY;
float k = off / 0.045;
float core = exp(-k * k);
float halo = exp(-abs(off) / 0.32);
float behind = -off * dir;
float wake = behind > 0.0 ? exp(-behind / 0.55) : 0.0;
float lines = smoothstep(0.55, 1.0, sin(rel.y * 120.0 - time * 10.0 * dir) * 0.5 + 0.5);
vec3 tint = mix(colorA.rgb, colorB.rgb, clamp(v, 0.0, 1.0));
tint = mix(tint, vec3(1.0, 0.35, 0.35), params.w * 0.6);
vec3 hot = mix(tint, vec3(1.0), 0.65);
if (!glowPass) {
vec3 n = normalize(cross(dFdx(p), dFdy(p)));
if (dot(n, -p) < 0.0) n = -n;
vec3 toLight = bandCenter - rel;
float dist = length(toLight);
float lambert = clamp(dot(n, toLight / max(dist, 0.001)), 0.0, 1.0);
float falloff = pow(clamp(1.0 - dist / 7.0, 0.0, 1.0), 2.0) / (1.0 + dist * dist * 0.9);
float world = falloff * (0.25 + 0.75 * lambert) * (1.0 - body * 0.6);
float self = body * (0.22 + halo * 0.9 + core * 1.6 + wake * 0.35);
vec3 light = tint * (world * 2.4 + self) * strength * alpha;
fragColor = vec4(light, 0.0);
return;
}
if (body <= 0.001) discard;
vec3 cell = floor(rel * 16.0);
float seed = hash(cell);
float twinkle = step(0.965, seed) * pow(max(0.0, sin(time * 5.0 + seed * 60.0)), 16.0);
float sparkle = twinkle * (0.35 + halo * 1.4 + wake);
float edge = smoothstep(reach * 0.55, reach * 0.95, radial) * halo;
vec3 glow = hot * core * 1.25 + tint * (halo * 0.22 + wake * lines * 0.35 + edge * 0.4) + vec3(1.0) * sparkle;
fragColor = vec4(glow * body * strength * alpha, 0.0);
}
