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
float depthAt(vec2 uv) {
return texture(Sampler1, clamp(uv, vec2(0.0001), vec2(0.9999))).r;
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
float depth = texture(Sampler1, screenUv).r;
if (isSky(depth)) discard;
vec2 texel = 1.0 / uScreen.xy;
vec2 dx = vec2(texel.x, 0.0), dy = vec2(0.0, texel.y);
vec4 base = uInvProjection * vec4(screenUv * 2.0 - 1.0, 0.0, 1.0);
vec4 stepX = uInvProjection[0] * (2.0 * texel.x), stepY = uInvProjection[1] * (2.0 * texel.y), axisZ = uInvProjection[2];
vec4 c = base + axisZ * clipZ(depth);
vec4 l = base - stepX + axisZ * clipZ(depthAt(screenUv - dx)), r = base + stepX + axisZ * clipZ(depthAt(screenUv + dx));
vec4 d = base - stepY + axisZ * clipZ(depthAt(screenUv - dy)), u = base + stepY + axisZ * clipZ(depthAt(screenUv + dy));
vec3 pos = c.xyz / c.w;
vec3 pL = l.xyz / l.w, pR = r.xyz / r.w, pD = d.xyz / d.w, pU = u.xyz / u.w;
vec3 vL = pos - pL, vR = pR - pos, vD = pos - pD, vU = pU - pos;
vec3 normal = cross(abs(vL.z) < abs(vR.z) ? vL : vR, abs(vD.z) < abs(vU.z) ? vD : vU);
float len = length(normal);
normal = len > 1e-6 ? normal / len : normalize(-pos);
if (dot(normal, pos) > 0.0) normal = -normal;
mat3 toWorld = mat3(uEyeToWorld);
float ground = smoothstep(0.8, 0.95, (toWorld * normal).y);
if (ground < 0.002) discard;
float wetness = 0.45 + 0.55 * ground;
float dist = length(pos);
float fog = max(clamp((dist - uFog.x) / max(uFog.y - uFog.x, 0.001), 0.0, 1.0),
clamp((dist - uFog.z) / max(uFog.w - uFog.z, 0.001), 0.0, 1.0));
if (fog > 0.999) discard;
fog = fog * fog * (3.0 - 2.0 * fog);
float nearFade = smoothstep(0.35, 0.70, -pos.z);
float strength = uParams.x * wetness * nearFade * (1.0 - fog);
float darken = clamp(uParams.y * wetness * (1.0 - fog), 0.0, 1.0) * ground;
if (1.0 - (1.0 - darken) * (1.0 - clamp(0.95 * strength, 0.0, 1.0) * ground) < 0.002) discard;
vec3 view = pos / dist;
vec3 tilted = normal;
if (uParams.z > 0.5 && ground > 0.05 && strength > 0.0) {
vec3 world = uCameraPos.xyz + (uEyeToWorld * vec4(pos, 1.0)).xyz;
vec2 tilt = waves(world.xz) * (ground * 0.45);
tilted = normalize(vec3(-tilt.x, 1.0, -tilt.y)) * toWorld;
if (dot(tilted, pos) > 0.0) tilted = -tilted;
}
float facing = clamp(dot(-view, tilted), 0.0, 1.0);
float f0 = mix(0.04, 0.16, ground);
float fresnel = clamp(f0 + (1.0 - f0) * pow(1.0 - facing, 3.5), 0.03, 0.95);
float weight = clamp(fresnel * strength, 0.0, 1.0) * ground;
float cover = 1.0 - (1.0 - darken) * (1.0 - weight);
if (cover < 0.002) discard;
vec3 reflection = vec3(0.0);
if (weight > 0.0) {
float scale = uCameraPos.w;
vec2 traceSize = vec2(textureSize(Sampler0, 0));
vec2 at = (gl_FragCoord.xy - 0.5) / scale;
vec2 base = floor(at), f = at - base;
float tolerance = 0.04 + 0.004 * dist;
vec2 sameX = vec2(abs(dot(normal, pL - pos)) < tolerance ? 1.0 : 0.0, abs(dot(normal, pR - pos)) < tolerance ? 1.0 : 0.0);
vec2 sameY = vec2(abs(dot(normal, pD - pos)) < tolerance ? 1.0 : 0.0, abs(dot(normal, pU - pos)) < tolerance ? 1.0 : 0.0);
vec2 wx = f.x > 0.001 ? vec2(1.0 - f.x, f.x) : vec2(1.0, 0.0);
vec2 wy = f.y > 0.001 ? vec2(1.0 - f.y, f.y) : vec2(1.0, 0.0);
vec2 keepX = f.x > 0.001 ? sameX : vec2(1.0);
vec2 keepY = f.y > 0.001 ? sameY : vec2(1.0);
vec4 sum = vec4(0.0), loose = vec4(0.0);
for (int j = 0; j < 2; j++) {
if (wy[j] <= 0.0) continue;
for (int i = 0; i < 2; i++) {
if (wx[i] <= 0.0) continue;
vec4 traced = texture(Sampler0, (base + vec2(float(i), float(j)) + 0.5) / traceSize);
float w = wx[i] * wy[j] * traced.a;
loose += vec4(traced.rgb, 1.0) * w;
sum += vec4(traced.rgb, 1.0) * (w * keepX[i] * keepY[j]);
}
}
if (sum.a > 0.001) reflection = sum.rgb / sum.a;
else if (loose.a > 0.001) reflection = loose.rgb / loose.a;
else reflection = skyFallback(toWorld * reflect(view, tilted));
}
fragColor = vec4(reflection * weight, cover);
}
