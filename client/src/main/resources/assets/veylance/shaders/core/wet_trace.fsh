#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform Uniforms {
mat4 uInvProjection;
mat4 uProjection;
mat4 uEyeToWorld;
vec4 uCameraPos;
vec4 uScreen;
vec4 uParams;
vec4 uMarch;
vec4 uMarch2;
vec4 uFog;
vec4 uHorizon;
vec4 uZenith;
vec4 uSun;
vec4 uSunColor;
};
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
float clipZ(float d) {
return uScreen.z > 0.5 ? d : d * 2.0 - 1.0;
}
bool isSky(float d) {
return d <= 0.000001 || d >= 0.99999;
}
vec3 eyePos(vec2 uv, float d) {
vec4 v = uInvProjection * vec4(uv * 2.0 - 1.0, clipZ(d), 1.0);
return v.xyz / v.w;
}
float eyeZ(float d) {
float cz = clipZ(d);
return (uInvProjection[2][2] * cz + uInvProjection[3][2]) / (uInvProjection[2][3] * cz + uInvProjection[3][3]);
}
float depthAt(vec2 uv) {
return texture(Sampler1, clamp(uv, vec2(0.0001), vec2(0.9999))).r;
}
vec3 normalAt(vec2 uv, vec3 pos) {
vec2 texel = 1.0 / uScreen.xy;
vec2 dx = vec2(texel.x, 0.0), dy = vec2(0.0, texel.y);
vec4 base = uInvProjection * vec4(uv * 2.0 - 1.0, 0.0, 1.0);
vec4 stepX = uInvProjection[0] * (2.0 * texel.x), stepY = uInvProjection[1] * (2.0 * texel.y), axisZ = uInvProjection[2];
vec4 l = base - stepX + axisZ * clipZ(depthAt(uv - dx)), r = base + stepX + axisZ * clipZ(depthAt(uv + dx));
vec4 d = base - stepY + axisZ * clipZ(depthAt(uv - dy)), u = base + stepY + axisZ * clipZ(depthAt(uv + dy));
vec3 vL = pos - l.xyz / l.w, vR = r.xyz / r.w - pos, vD = pos - d.xyz / d.w, vU = u.xyz / u.w - pos;
vec3 n = cross(abs(vL.z) < abs(vR.z) ? vL : vR, abs(vD.z) < abs(vU.z) ? vD : vU);
float len = length(n);
n = len > 1e-6 ? n / len : normalize(-pos);
return dot(n, pos) > 0.0 ? -n : n;
}
float dither(vec2 coord) {
return fract(52.9829189 * fract(dot(coord, vec2(0.06711056, 0.00583715))));
}
float hash21(vec2 p) {
p = fract(p * vec2(123.34, 456.21));
p += dot(p, p + 45.32);
return fract(p.x * p.y);
}
vec2 waves(vec2 p) {
float t = uScreen.w * uParams.w;
float w1 = sin(p.x * 2.5 + p.y * 1.8 + t * 3.2);
float w2 = cos(p.x * -2.2 + p.y * 3.1 - t * 2.6);
vec2 tilt = vec2(w1 + w2, -w1 + w2) * 0.025;
vec2 cell = fract(p * 2.5) - 0.5;
float age = fract(t * 1.6 + hash21(floor(p * 2.5)));
float r = length(cell);
float ring = sin(r * 32.0 - age * 16.0) * exp(-r * 4.5) * (1.0 - age);
tilt += (cell / max(r, 0.001)) * ring * 0.030;
if (uMarch2.y > 0.5) {
tilt += vec2(sin(p.x * 6.5 - p.y * 4.8 + t * 4.2), cos(p.x * 5.8 + p.y * 7.2 - t * 3.5)) * 0.012;
}
return tilt;
}
vec3 skyFallback(vec3 dir) {
vec3 sky = mix(uHorizon.rgb, uZenith.rgb, pow(clamp(dir.y, 0.0, 1.0), 0.6));
return sky * mix(0.12, 1.0, uMarch2.z);
}
void main() {
vec2 uv = (floor(gl_FragCoord.xy) * uCameraPos.w + 0.5) / uScreen.xy;
float depth = texture(Sampler1, uv).r;
if (isSky(depth)) discard;
vec3 pos = eyePos(uv, depth);
vec3 normal = normalAt(uv, pos);
mat3 toWorld = mat3(uEyeToWorld);
float ground = smoothstep(0.8, 0.95, (toWorld * normal).y);
if (ground < 0.002) discard;
float dist = length(pos);
float fog = max(clamp((dist - uFog.x) / max(uFog.y - uFog.x, 0.001), 0.0, 1.0),
clamp((dist - uFog.z) / max(uFog.w - uFog.z, 0.001), 0.0, 1.0));
if (fog > 0.999) discard;
vec3 view = pos / dist;
if (-pos.z < 0.35) {
fragColor = vec4(skyFallback(toWorld * reflect(view, normal)), 1.0);
return;
}
vec3 tilted = normal;
if (uParams.z > 0.5 && ground > 0.05) {
vec3 world = uCameraPos.xyz + (uEyeToWorld * vec4(pos, 1.0)).xyz;
vec2 tilt = waves(world.xz) * (ground * 0.45);
tilted = normalize(vec3(-tilt.x, 1.0, -tilt.y)) * toWorld;
if (dot(tilted, pos) > 0.0) tilted = -tilted;
}
vec3 ray = reflect(view, tilted);
vec3 rayWorld = toWorld * ray;
vec3 hitColor = vec3(0.0);
float hitAlpha = 0.0;
float reach = uMarch.z;
vec3 origin = pos + tilted * 0.03;
vec4 clipOrigin = uProjection * vec4(origin, 1.0);
vec4 clipRay = uProjection * vec4(ray, 0.0);
if (ray.z < 0.05) {
int steps = int(uMarch.x), refine = int(uMarch.y);
float first = uMarch.w, growth = uMarch2.x;
float stride = first;
float t = stride * (0.5 + dither(gl_FragCoord.xy));
for (int i = 0; i < steps; i++) {
if (i > 0) {
stride *= growth;
t += stride;
}
vec4 clip = clipOrigin + clipRay * t;
if (clip.w <= 0.001) break;
vec3 ndc = clip.xyz / clip.w;
vec2 at = ndc.xy * 0.5 + 0.5;
if (at.x < 0.001 || at.x > 0.999 || at.y < 0.001 || at.y > 0.999 || ndc.z < -1.0 || ndc.z > 1.0) break;
float seen = texture(Sampler1, at).r;
if (isSky(seen)) continue;
float behind = eyeZ(seen) - (origin.z + ray.z * t);
float thickness = max(stride * 1.5, 0.06 + 0.015 * t);
if (behind < 0.0 || behind >= thickness) continue;
float tMin = max(0.0, t - stride), tMax = t;
vec2 hitUv = at;
float hitDepth = seen;
for (int b = 0; b < refine; b++) {
float tMid = (tMin + tMax) * 0.5;
vec4 mid = clipOrigin + clipRay * tMid;
if (mid.w <= 0.001) break;
vec2 midUv = mid.xy / mid.w * 0.5 + 0.5;
if (midUv.x < 0.001 || midUv.x > 0.999 || midUv.y < 0.001 || midUv.y > 0.999) break;
float midDepth = texture(Sampler1, midUv).r;
if (!isSky(midDepth) && eyeZ(midDepth) - (origin.z + ray.z * tMid) >= 0.0) {
tMax = tMid;
hitUv = midUv;
hitDepth = midDepth;
} else {
tMin = tMid;
}
}
vec3 hitPos = eyePos(hitUv, hitDepth);
float miss = hitPos.z - (origin.z + ray.z * tMax);
if (miss < -0.03 || miss >= thickness) continue;
if (length((hitUv - uv) * uScreen.xy) < 3.5 && tMax < first * 2.5) continue;
if (dot(normalAt(hitUv, hitPos), ray) >= -0.05) continue;
hitColor = texture(Sampler0, hitUv).rgb;
hitAlpha = smoothstep(0.0, 0.10, hitUv.x) * (1.0 - smoothstep(0.90, 1.0, hitUv.x))
* smoothstep(0.0, 0.10, hitUv.y) * (1.0 - smoothstep(0.90, 1.0, hitUv.y))
* (1.0 - smoothstep(reach * 0.65, reach, tMax))
* (1.0 - smoothstep(-0.25, 0.05, ray.z));
break;
}
}
vec3 sky = skyFallback(rayWorld);
if (hitAlpha < 1.0 && clipRay.w > 0.001) {
vec2 away = clipRay.xy / clipRay.w * 0.5 + 0.5;
float onScreen = smoothstep(0.0, 0.08, away.x) * (1.0 - smoothstep(0.92, 1.0, away.x))
* smoothstep(0.0, 0.08, away.y) * (1.0 - smoothstep(0.92, 1.0, away.y));
if (onScreen > 0.0) {
float awayDepth = texture(Sampler1, away).r;
float level = (pos.z - eyeZ(awayDepth)) / max(-ray.z, 0.001);
float beyond = isSky(awayDepth) ? 1.0 : smoothstep(reach * 0.65, reach, level);
sky = mix(sky, texture(Sampler0, away).rgb, onScreen * beyond);
}
}
float gleam = pow(max(dot(rayWorld, uSun.xyz), 0.0), 32.0) * uSun.w;
sky += uSunColor.rgb * (gleam * ground);
fragColor = vec4(mix(sky, hitColor, hitAlpha), 1.0);
}
