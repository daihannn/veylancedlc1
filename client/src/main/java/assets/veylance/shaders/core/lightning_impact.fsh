#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D DepthSampler;
struct Impact {
vec4 centerRadius;
vec4 colorStrength;
};
layout(std140) uniform ImpactData {
mat4 inverseCamera;
vec4 eye;
vec4 fogRange;
vec4 sceneData;
Impact impacts[4];
};
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
vec3 unproject(vec2 uv, float depth) {
float clipZ = eye.w > 0.5 ? depth : depth * 2.0 - 1.0;
vec4 p = inverseCamera * vec4(uv * 2.0 - 1.0, clipZ, 1.0);
return p.xyz / p.w;
}
vec3 neighbour(vec2 uv) {
return unproject(uv, max(texture(DepthSampler, uv).r, 0.000001));
}
vec3 surfaceNormal(vec3 surface, vec3 ray) {
vec2 pixel = 1.0 / vec2(textureSize(DepthSampler, 0));
vec3 x0 = surface - neighbour(screenUv - vec2(pixel.x, 0.0));
vec3 x1 = neighbour(screenUv + vec2(pixel.x, 0.0)) - surface;
vec3 y0 = surface - neighbour(screenUv - vec2(0.0, pixel.y));
vec3 y1 = neighbour(screenUv + vec2(0.0, pixel.y)) - surface;
vec3 dx = dot(x0, x0) < dot(x1, x1) ? x0 : x1;
vec3 dy = dot(y0, y0) < dot(y1, y1) ? y0 : y1;
vec3 n = cross(dx, dy);
float squaredLength = dot(n, n);
if (squaredLength < 1e-16) return -ray;
return n * inversesqrt(squaredLength) * (dot(n, ray) > 0.0 ? -1.0 : 1.0);
}
float integratedDensity(float x) {
float x2 = x * x;
return x * (1.0 - x2 * (0.6666667 - x2 * 0.2));
}
float airGlow(vec3 center, vec3 ray, float stop, float radius) {
vec3 toCenter = center - eye.xyz;
float along = dot(toCenter, ray);
float acrossSquared = max(0.0, dot(toCenter, toCenter) - along * along);
float falloff = 1.0 - acrossSquared / (radius * radius);
if (falloff <= 0.0) return 0.0;
float chord = sqrt(falloff);
float halfLength = radius * chord;
float from = max(-1.0, -along / halfLength);
float to = min(1.0, (stop - along) / halfLength);
if (to <= from) return 0.0;
return (integratedDensity(to) - integratedDensity(from)) * 0.9375 * chord * falloff * falloff;
}
float visibility(vec3 point) {
float env = (length(point) - fogRange.x) / max(fogRange.y - fogRange.x, 0.01);
float render = (max(length(point.xz), abs(point.y)) - fogRange.z) / max(fogRange.w - fogRange.z, 0.01);
return 1.0 - clamp(max(env, render), 0.0, 1.0);
}
void main() {
float depth = texture(DepthSampler, screenUv).r;
bool onSurface = depth > 0.000001;
vec3 surface = unproject(screenUv, onSurface ? depth : 0.5);
vec3 eyeToSurface = surface - eye.xyz;
float sceneDistance = length(eyeToSurface);
vec3 ray = eyeToSurface / max(sceneDistance, 0.0001);
float stop = onSurface ? sceneDistance : 100000.0;
vec3 normal = vec3(0.0);
bool normalReady = false;
vec3 illumination = vec3(0.0);
float daylight = smoothstep(0.30, 0.85, sceneData.y);
for (int i = 0; i < int(sceneData.x); i++) {
Impact impact = impacts[i];
vec3 point = impact.centerRadius.xyz;
float strength = impact.colorStrength.a * visibility(point);
if (strength < 0.005) continue;
float glow = airGlow(point + vec3(0.0, 0.52, 0.0), ray, stop, impact.centerRadius.w);
vec3 glowColor = mix(impact.colorStrength.rgb, vec3(1.0), 0.42 * glow);
illumination += glowColor * (strength * 0.46 * glow);
vec3 toLight = point + vec3(0.0, 1.45, 0.0) - surface;
float squaredDistance = dot(toLight, toLight);
float reach = 1.0 - squaredDistance / 144.0;
if (onSurface && reach > 0.0) {
if (!normalReady) {
normal = surfaceNormal(surface, ray);
normalReady = true;
}
float facing = dot(normal, toLight * inversesqrt(max(squaredDistance, 0.0001)));
float scattered = 0.16 + 0.28 * (1.0 - smoothstep(10.0, 49.0, squaredDistance));
float diffuse = mix(scattered, 1.0, max(facing, 0.0));
float direct = 0.58 * diffuse / (1.0 + squaredDistance * 0.045);
float sunlitFill = daylight * (0.22 + 0.22 * diffuse) / (1.0 + squaredDistance * 0.024);
float light = strength * reach * reach * (direct + sunlitFill);
illumination += mix(impact.colorStrength.rgb, vec3(1.0), 0.20) * light;
}
}
if (max(illumination.r, max(illumination.g, illumination.b)) < 0.002) discard;
fragColor = vec4(illumination, 0.0);
}
