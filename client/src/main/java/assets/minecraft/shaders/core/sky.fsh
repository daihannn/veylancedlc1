#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:globals.glsl>

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec3 skyDirection;
layout(location = 3) in float skyTop;

layout(location = 0) out vec4 fragColor;

float hash31(vec3 p) {
    p = fract(p * 0.3183099 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise3(vec3 x) {
    vec3 i = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash31(i), hash31(i + vec3(1.0, 0.0, 0.0)), f.x),
                   mix(hash31(i + vec3(0.0, 1.0, 0.0)), hash31(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),
               mix(mix(hash31(i + vec3(0.0, 0.0, 1.0)), hash31(i + vec3(1.0, 0.0, 1.0)), f.x),
                   mix(hash31(i + vec3(0.0, 1.0, 1.0)), hash31(i + vec3(1.0, 1.0, 1.0)), f.x), f.y), f.z);
}

float fbm3(vec3 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += amplitude * noise3(p);
        p = p * 2.02 + vec3(5.2, 1.3, 7.7);
        amplitude *= 0.5;
    }
    return value;
}

const float SKY_TAU = 6.2831853;

float sky_hash21(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float sky_noise2(vec2 x) {
    vec2 i = floor(x);
    vec2 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(sky_hash21(i), sky_hash21(i + vec2(1.0, 0.0)), f.x),
               mix(sky_hash21(i + vec2(0.0, 1.0)), sky_hash21(i + vec2(1.0, 1.0)), f.x), f.y);
}

float sky_fbm2(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    mat2 turn = mat2(0.8, 0.6, -0.6, 0.8);
    for (int i = 0; i < 5; i++) {
        value += amplitude * sky_noise2(p);
        p = turn * p * 2.03 + vec2(11.7, 3.1);
        amplitude *= 0.5;
    }
    return value;
}

// Cube-face parametrisation of a direction: stars live on a per-face grid, so no pole pinching and no seam.
vec2 sky_cubeUv(vec3 d, out vec3 face) {
    vec3 a = abs(d);
    if (a.x >= a.y && a.x >= a.z) { face = vec3(sign(d.x), 0.0, 0.0); return d.yz / a.x; }
    if (a.y >= a.z) { face = vec3(0.0, sign(d.y), 0.0); return d.xz / a.y; }
    face = vec3(0.0, 0.0, sign(d.z));
    return d.xy / a.z;
}

vec3 sky_cubeDir(vec2 uv, vec3 face) {
    if (face.x != 0.0) return normalize(vec3(face.x, uv.x, uv.y));
    if (face.y != 0.0) return normalize(vec3(uv.x, face.y, uv.y));
    return normalize(vec3(uv.x, uv.y, face.z));
}

// One star per cube-face cell at most. Energy-normalised gaussian in screen pixels, so stars stay points at any
// resolution and do not crawl when they move across the pixel grid. magScale < 1 keeps a layer faint.
vec3 sky_starLayer(vec3 d, float cells, float density, float pix, float twinkle, float seed, float magScale) {
    vec3 face;
    vec2 uv = sky_cubeUv(d, face);
    vec2 cell = floor((uv * 0.5 + 0.5) * cells);
    vec3 key = vec3(cell, dot(face, vec3(1.0, 2.0, 3.0)) * 97.0 + seed);
    vec2 jitter = vec2(hash31(key + 13.1), hash31(key + 27.7));
    vec2 starUv = (cell + 0.1 + 0.8 * jitter) / cells * 2.0 - 1.0;
    float solidAngle = pow(1.0 + dot(starUv, starUv), -1.5);
    float pick = hash31(key);
    if (pick > density * solidAngle) return vec3(0.0);
    float dist = length(d - sky_cubeDir(starUv, face)) / pix;
    float magnitude = hash31(key + 51.3) * magScale;
    float energy = 0.42 + 2.8 * pow(magnitude, 4.0) + 16.0 * pow(magnitude, 28.0);
    float sigma = 0.60 + 0.30 * magnitude;
    float core = exp(-0.5 * dist * dist / (sigma * sigma)) / (6.2831853 * sigma * sigma);
    float halo = exp(-dist / 2.4) * 0.03 * pow(magnitude, 12.0);
    float shimmer = 0.76 + 0.24 * sin(twinkle * (1.0 + floor(magnitude * 3.0)) + pick * 400.0);
    vec3 temperature = mix(vec3(0.66, 0.77, 1.0), vec3(1.0, 0.86, 0.66), hash31(key + 71.9));
    return temperature * energy * shimmer * (core + halo);
}

vec3 sky_stars(vec3 d, float pix, float cycle) {
    float twinkle = cycle * 300.0;
    float clump = 0.30 + 1.40 * smoothstep(0.30, 0.75, noise3(d * 5.0 + 3.0));
    return sky_starLayer(d, 46.0, 0.30, pix, twinkle, 0.0, 1.0)
         + sky_starLayer(d, 110.0, 0.24 * clump, pix, twinkle, 7.0, 0.86)
         + sky_starLayer(d, 240.0, 0.18 * clump, pix, twinkle, 13.0, 0.72) * 0.8;
}

vec3 sky_night(float h, vec3 horizon, vec3 zenith) {
    return mix(horizon, zenith, pow(smoothstep(-0.06, 1.0, h), 0.55));
}

float sky_auroraField(vec2 p, vec2 flow) {
    vec2 q = p * 0.55 + flow;
    q += (vec2(sky_noise2(q * 0.35 + 3.7), sky_noise2(q * 0.35 + 9.1)) - 0.5) * 2.6;
    float sheet = pow(1.0 - abs(2.0 * sky_noise2(vec2(q.x * 0.30, q.y * 0.85)) - 1.0), 12.0);
    float second = pow(1.0 - abs(2.0 * sky_noise2(vec2(q.x * 0.22, q.y * 0.60) + 17.0) - 1.0), 14.0) * 0.6;
    float rays = 0.40 + 0.60 * sky_noise2(vec2(q.x * 3.2, q.y * 1.2) + flow * 2.0);
    return (sheet + second) * rays;
}

vec3 sky_aurora(vec3 d, float pix, float cycle, float spd, float k) {
    float h = d.y;
    vec3 col = sky_night(h, vec3(0.040, 0.078, 0.110), vec3(0.004, 0.008, 0.030));
    col += sky_stars(d, pix, cycle) * smoothstep(-0.02, 0.30, h) * 0.85;
    if (h > 0.012) {
        vec2 flow = vec2(cos(cycle * spd), sin(cycle * spd)) * 1.7
                  + vec2(sin(cycle * spd * 3.0), cos(cycle * spd * 2.0)) * 0.35;
        vec3 glow = vec3(0.0);
        float jitter = sky_hash21(gl_FragCoord.xy * 1.37 + 0.5);
        for (int i = 0; i < 34; i++) {
            float f = (float(i) + jitter) / 34.0;
            float layer = 1.0 + 2.3 * pow(f, 1.35);
            float reach = layer / h;
            float a = sky_auroraField(d.xz * reach * 1.1 / k, flow);
            vec3 tint = mix(vec3(0.10, 1.00, 0.55), vec3(0.16, 0.78, 0.95), smoothstep(0.12, 0.55, f));
            tint = mix(tint, vec3(0.75, 0.25, 0.95), smoothstep(0.50, 1.0, f));
            glow += tint * a * exp(-2.4 * f - 0.010 * reach);
        }
        glow *= smoothstep(0.012, 0.20, h) * 0.26;
        col += (1.0 - exp(-glow * 1.6)) * 0.95;
        col += vec3(0.02, 0.09, 0.06) * (1.0 - smoothstep(0.0, 0.35, h)) * smoothstep(0.0, 0.03, h);
    }
    return col;
}

// Milky Way band in a frame r that turns with the stars; band receives the star-cloud density for extra star layers.
vec3 sky_milkyway(vec3 r, float ks, out float band) {
    vec3 pole = normalize(vec3(0.25, 0.42, 0.87));
    vec3 e1 = normalize(cross(pole, vec3(0.0, 1.0, 0.0)));
    vec3 e2 = cross(pole, e1);
    float b = dot(r, pole);
    vec2 ring = vec2(dot(r, e1), dot(r, e2));
    float width = 0.12 + 0.06 * fbm3(vec3(ring * 2.2, 0.0) + 4.0);
    band = exp(-b * b / (width * width));
    band *= 0.30 + 1.10 * fbm3(vec3(ring * 6.5 * ks, b * 20.0 * ks)) + 0.35 * noise3(vec3(ring * 40.0, b * 90.0));
    float lane = smoothstep(0.40, 0.68, fbm3(vec3(ring * 4.5 * ks, b * 16.0 * ks) + 9.0));
    band *= 1.0 - 0.75 * lane * exp(-b * b / (0.075 * 0.075));
    vec3 coreDir = normalize(e1 * 0.777 - e2 * 0.634);
    float coreDist = length(r - coreDir);
    float bulge = exp(-coreDist * coreDist / 0.20);
    float core = exp(-coreDist * coreDist / 0.012) * exp(-b * b / 0.004);
    vec3 col = mix(vec3(0.50, 0.60, 0.95), vec3(1.0, 0.82, 0.62), bulge) * band * (0.30 + 0.45 * bulge);
    col += vec3(1.0, 0.80, 0.56) * (bulge * 0.10 * exp(-b * b / 0.02) + core * 0.55);
    float nebula = fbm3(r * 3.0 * ks + 21.0);
    col += vec3(0.85, 0.22, 0.55) * smoothstep(0.44, 0.68, nebula) * exp(-b * b / 0.06) * 0.30;
    col += vec3(0.12, 0.52, 0.78) * smoothstep(0.46, 0.70, fbm3(r * 4.2 * ks + 40.0)) * exp(-b * b / 0.09) * 0.20;
    return col;
}

vec3 sky_turn(vec3 d, float angle) {
    float c = cos(angle);
    float s = sin(angle);
    return vec3(c * d.x - s * d.z, d.y, s * d.x + c * d.z);
}

vec3 sky_galaxy(vec3 d, float pix, float cycle, float spd, float k) {
    vec3 r = sky_turn(d, cycle * max(1.0, floor((spd + 2.0) / 3.0)));
    float band;
    vec3 col = sky_night(d.y, vec3(0.024, 0.030, 0.060), vec3(0.006, 0.008, 0.022));
    col += sky_milkyway(r, sqrt(k), band);
    col += sky_stars(r, pix, cycle) * 0.9;
    col += sky_starLayer(r, 320.0, 0.55 * band, pix, cycle * 300.0, 3.0, 0.75) * 0.6;
    return col * smoothstep(-0.12, 0.05, d.y) + col * 0.25 * (1.0 - smoothstep(-0.12, 0.05, d.y));
}

vec3 sky_sunset(vec3 d, float pix, float cycle, float spd, float k) {
    vec3 sun = normalize(vec3(-0.75, 0.045, 0.66));
    float h = d.y;
    float mu = dot(d, sun);
    float sunSide = pow(0.5 + 0.5 * dot(normalize(d.xz + vec2(1.0e-4)), normalize(sun.xz)), 2.0);
    vec3 horizon = mix(vec3(0.62, 0.34, 0.46), vec3(1.0, 0.50, 0.26), sunSide);
    vec3 col = mix(horizon, vec3(0.50, 0.30, 0.52), smoothstep(0.0, 0.28, h));
    col = mix(col, vec3(0.10, 0.12, 0.33), smoothstep(0.18, 0.90, h));
    col = mix(col, vec3(0.80, 0.44, 0.38), 1.0 - smoothstep(-0.12, 0.0, h));
    col += vec3(1.0, 0.52, 0.22) * pow(max(mu, 0.0), 7.0) * 0.55;
    col += vec3(1.0, 0.74, 0.42) * pow(max(mu, 0.0), 90.0) * 0.9;
    float sunDist = length(d - sun);
    float disk = 1.0 - smoothstep(0.034 - pix, 0.034 + pix, sunDist);
    col = mix(col, vec3(1.0, 0.86, 0.60) * 1.5, disk * smoothstep(-0.01, 0.01, h));

    if (h > 0.0) {
        vec2 drift = vec2(cos(cycle * spd), sin(cycle * spd)) * 0.8;
        vec2 uv = d.xz / (h + 0.10) / k;
        uv = vec2(uv.x * 0.55 + uv.y * 0.25, uv.y * 1.35 - uv.x * 0.1) + drift;
        float shape = sky_fbm2(uv * 0.75);
        float cover = smoothstep(0.50, 0.70, shape);
        vec2 toSun = normalize(sun.xz) * 0.18;
        float lit = clamp((shape - sky_fbm2(uv * 0.75 + toSun)) * 7.0 + 0.45, 0.0, 1.0);
        vec3 shade = mix(vec3(0.27, 0.15, 0.30), vec3(0.45, 0.22, 0.32), sunSide);
        vec3 rim = mix(vec3(1.0, 0.56, 0.45), vec3(1.0, 0.80, 0.52), pow(sunSide, 3.0));
        vec3 cloud = mix(shade, rim, lit * (0.30 + 0.70 * sunSide));
        cloud += vec3(1.0, 0.6, 0.3) * pow(max(mu, 0.0), 24.0) * 0.6 * (1.0 - cover);
        float fade = smoothstep(0.015, 0.16, h) * (1.0 - 0.6 * smoothstep(0.55, 1.0, h));
        col = mix(col, cloud, cover * fade * 0.94);
    }
    return col;
}

// Meteor shower: every streak flies straight away from one radiant; one in ten is a slower green fireball.
vec3 sky_meteors(vec3 d, float pix, float cycle, float spd) {
    vec3 radiant = normalize(vec3(-0.35, 0.80, 0.48));
    vec3 a1 = normalize(cross(radiant, vec3(0.0, 0.0, 1.0)));
    vec3 a2 = cross(radiant, a1);
    vec3 sum = vec3(0.0);
    for (int i = 0; i < 8; i++) {
        float perCycle = max(1.0, floor(float(110 + 13 * i) * spd / 5.0));
        float x = cycle / SKY_TAU * perCycle;
        float index = floor(x);
        float seed = index * 7.13 + float(i) * 31.7;
        if (sky_hash21(vec2(seed, 1.7)) > 0.8) continue;
        float fireball = step(0.9, sky_hash21(vec2(seed, 2.3)));
        float life = (0.7 + 0.6 * sky_hash21(vec2(seed, 6.1)) + 0.7 * fireball) * perCycle / 1200.0;
        float u = (x - index) / life;
        if (u > 1.0) continue;
        float around = sky_hash21(vec2(seed, 3.1)) * SKY_TAU;
        float from = 0.20 + 1.0 * sky_hash21(vec2(seed, 5.9));
        vec3 outward = cos(around) * a1 + sin(around) * a2;
        vec3 start = radiant * cos(from) + outward * sin(from);
        if (start.y < 0.08 || dot(d, start) < 0.45) continue;
        vec3 path = normalize(outward * cos(from) - radiant * sin(from));
        vec3 side = cross(start, path);
        float span = (0.22 + 0.28 * sky_hash21(vec2(seed, 9.7))) * (1.0 + 0.5 * fireball);
        float head = span * u;
        float behind = head - atan(dot(d, path), dot(d, start));
        float tail = min(0.12 + 0.12 * sky_hash21(vec2(seed, 4.4)) + 0.10 * fireball, head + 0.015);
        float t = clamp(behind / tail, 0.0, 1.0);
        float trail = behind >= 0.0 && behind <= tail ? pow(1.0 - t, 1.6) : 0.0;
        float across = dot(d, side);
        float width = pix * (0.55 + 0.75 * (1.0 - t)) * (1.0 + 0.6 * fireball);
        float line = exp(-0.5 * across * across / (width * width));
        float glowR = pix * (2.0 + 2.5 * fireball);
        float glow = exp(-(behind * behind + across * across) / (glowR * glowR));
        float envelope = smoothstep(0.0, 0.15, u) * (1.0 - smoothstep(0.70, 1.0, u));
        vec3 headTint = mix(vec3(1.0, 0.96, 0.88), vec3(0.65, 1.0, 0.75), fireball);
        vec3 trailTint = mix(vec3(0.70, 0.82, 1.0), vec3(1.0, 0.70, 0.45), fireball);
        sum += (trailTint * trail * line * (1.2 + 1.5 * fireball) + headTint * glow * (1.4 + 2.0 * fireball)) * envelope;
    }
    return sum;
}

vec3 sky_starfall(vec3 d, float pix, float cycle, float spd, float k) {
    float h = d.y;
    vec3 moon = normalize(vec3(0.55, 0.36, -0.74));
    vec2 horiz = normalize(d.xz + vec2(1.0e-4));
    float towardMoon = dot(horiz, normalize(moon.xz));
    float e = clamp(h, 0.0, 1.0);
    vec3 col = mix(vec3(0.13, 0.11, 0.24), vec3(0.035, 0.050, 0.130), smoothstep(0.0, 0.35, e));
    col = mix(col, vec3(0.008, 0.012, 0.040), smoothstep(0.25, 1.0, e));
    float afterglow = pow(max(-towardMoon, 0.0), 2.0) * exp(-max(h, 0.0) * 9.0);
    col += vec3(0.50, 0.20, 0.22) * afterglow * 0.55;
    col += vec3(0.03, 0.10, 0.07) * exp(-abs(h - 0.12) * 18.0) * 0.35;
    float mu = dot(d, moon);
    col += vec3(0.30, 0.38, 0.62) * (pow(max(mu, 0.0), 12.0) * 0.20 + pow(max(mu, 0.0), 60.0) * 0.16
            + pow(max(mu, 0.0), 260.0) * 0.30);

    vec3 r = sky_turn(d, cycle);
    float band;
    float starSight = smoothstep(-0.02, 0.28, h);
    col += sky_milkyway(r, 1.0, band) * 0.45 * starSight;
    vec3 stars = sky_stars(r, pix, cycle) + sky_starLayer(r, 320.0, 0.4 * band, pix, cycle * 300.0, 3.0, 0.7) * 0.5;
    stars *= starSight;

    if (h > 0.0) {
        vec2 drift = vec2(cos(cycle * spd), sin(cycle * spd)) * 0.6;
        vec2 uv = d.xz / (h + 0.06) / k;
        uv = vec2(uv.x * 0.45 + uv.y * 0.2, uv.y * 1.6) + drift + 30.0;
        float shape = sky_fbm2(uv * 0.55);
        float cover = smoothstep(0.52, 0.72, shape) * (1.0 - smoothstep(0.08, 0.40, h)) * smoothstep(0.0, 0.05, h);
        float lining = pow(max(mu, 0.0), 6.0);
        vec3 cloud = mix(vec3(0.05, 0.05, 0.11), vec3(0.55, 0.60, 0.78), lining * 0.8) + vec3(0.25, 0.12, 0.14) * afterglow;
        stars *= 1.0 - cover;
        col = mix(col, cloud, cover * 0.85);
    }

    // The moon is a lit sphere: crescent from the light direction, maria from noise, earthshine on the night side.
    // Sky glow lies in front of it, so the dark side is never darker than the sky around it.
    float radius = 0.075;
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), moon));
    vec3 up = cross(moon, right);
    vec2 q = vec2(dot(d, right), dot(d, up)) / radius;
    float rim = sqrt(dot(q, q));
    float edge = pix / radius;
    float disk = mu > 0.0 ? 1.0 - smoothstep(1.0 - edge, 1.0 + edge, rim) : 0.0;
    if (disk > 0.0) {
        vec3 n = vec3(q, sqrt(max(1.0 - dot(q, q), 0.0)));
        float lit = smoothstep(-0.05, 0.12, dot(n, normalize(vec3(-0.90, 0.22, -0.30))));
        float maria = 0.70 + 0.30 * sky_fbm2(q * 2.6 + 5.0);
        float craters = 0.90 + 0.10 * sky_noise2(q * 15.0 + 2.0);
        vec3 surface = vec3(1.0, 0.96, 0.86) * maria * craters * (0.72 + 0.28 * n.z);
        col += surface * (lit * 1.25 + 0.05) * disk;
    }
    col += stars * (1.0 - disk);
    col += sky_meteors(d, pix, cycle, spd) * smoothstep(0.0, 0.08, h);
    return col;
}

vec3 sky_scene(int scene, vec3 d, float scale, float spd) {
    float pix = clamp(0.5 * (length(dFdx(d)) + length(dFdy(d))), 5.0e-5, 0.02);
    float cycle = GameTime * SKY_TAU;
    float k = clamp(scale / 5.0, 0.5, 2.0);
    vec3 col;
    if (scene == 5) col = sky_aurora(d, pix, cycle, spd, k);
    else if (scene == 6) col = sky_galaxy(d, pix, cycle, spd, k);
    else if (scene == 7) col = sky_sunset(d, pix, cycle, spd, k);
    else col = sky_starfall(d, pix, cycle, spd, k);
    return max(col, vec3(0.0)) + (sky_hash21(gl_FragCoord.xy) - 0.5) / 255.0;
}

void main() {
    vec4 vanilla = apply_fog(ColorModulator, sphericalVertexDistance, cylindricalVertexDistance,
            0.0, FogSkyEnd, FogSkyEnd, FogSkyEnd, FogColor);
    int mode = (UseRgss >> 4) & 15;
    float amount = float((UseRgss >> 8) & 15) / 10.0;
    if (mode == 0 || amount <= 0.0 || skyTop < 0.5) {
        fragColor = vanilla;
        return;
    }

    vec3 d = normalize(skyDirection);
    float scale = 1.0 + 2.0 * float((UseRgss >> 1) & 7);
    float speedMul = float(max((UseRgss >> 12) & 15, 1));
    if (mode >= 5) {
        vec3 scene = sky_scene(mode, d, scale, speedMul);
        vec3 fogged = apply_fog(vec4(scene, 1.0), sphericalVertexDistance, cylindricalVertexDistance,
                0.0, FogSkyEnd, FogSkyEnd, FogSkyEnd, FogColor).rgb;
        vec3 blended = mix(vanilla.rgb, fogged, clamp(amount, 0.0, 1.0));
        fragColor = vec4(blended * (1.0 + max(amount - 1.0, 0.0) * 0.5), 1.0);
        return;
    }

    float phase = GameTime * 6.2831853 * 40.0 * speedMul;
    vec3 tint = ColorModulator.rgb;
    vec3 col;

    if (mode == 1) {
        vec3 p = d * scale;
        float v = sin(p.x * 1.5 + phase) + sin(p.y * 1.7 + phase * 0.5) + sin(p.z * 1.3 - phase * 2.0);
        v += sin((p.x + p.y) * 1.1 + phase * 3.0) + sin(length(p) * 2.0 - phase) + sin(length(p.xz) * 2.3 + phase);
        v *= 0.1667;
        float g = 0.5 + 0.5 * sin(v * 12.5664);
        col = tint * (0.10 + 0.95 * g * g) + vec3(0.35) * pow(g, 12.0);
    } else if (mode == 2) {
        vec3 p = d * scale * 0.5;
        vec3 w = vec3(sin(phase), cos(phase), sin(phase * 2.0)) * 0.5;
        float a = fbm3(p + w);
        float b = fbm3(p * 1.7 + vec3(a * 2.0) - w.zxy);
        float f = fbm3(p * 1.3 + vec3(a, b, a * b) * 2.2 + w.yzx * 0.7);
        col = mix(tint * 0.18, tint * 1.25, smoothstep(0.25, 0.80, f));
        col += tint.brg * 0.55 * smoothstep(0.55, 0.95, b);
    } else if (mode == 3) {
        vec3 p = d * scale * 0.6;
        float energy = 0.0;
        float amplitude = 1.0;
        for (int i = 0; i < 4; i++) {
            float k = float(i + 1);
            float n = noise3(p + vec3(sin(phase * k), cos(phase * k), sin(phase * k * 2.0)) * 0.6);
            float ridge = 1.0 - abs(2.0 * n - 1.0);
            energy += pow(ridge, 7.0) * amplitude;
            p *= 2.1;
            amplitude *= 0.62;
        }
        col = tint * (0.05 + 1.25 * energy) + vec3(0.45) * pow(energy, 3.0) * 0.4;
    } else {
        vec3 c1 = vec3(0.0, 1.0, 0.0);
        vec3 c2 = normalize(vec3(0.8, -0.2, 0.5));
        vec3 c3 = normalize(vec3(-0.6, -0.1, -0.8));
        float freq = 2.0 + scale * 1.6;
        float w = sin(acos(clamp(dot(d, c1), -1.0, 1.0)) * freq - phase * 2.0)
                + sin(acos(clamp(dot(d, c2), -1.0, 1.0)) * freq - phase * 2.0 + 1.0)
                + sin(acos(clamp(dot(d, c3), -1.0, 1.0)) * freq - phase * 2.0 + 2.0);
        float g = 0.5 + 0.5 * w / 3.0;
        col = tint * (0.08 + 1.3 * g * g * g) + vec3(0.3) * pow(g, 9.0);
    }

    col = max(col, vec3(0.0));
    vec4 fogged = apply_fog(vec4(col, 1.0), sphericalVertexDistance, cylindricalVertexDistance,
            0.0, FogSkyEnd, FogSkyEnd, FogSkyEnd, FogColor);
    vec3 shaded = mix(col, fogged.rgb, 0.3);
    vec3 result = mix(vanilla.rgb, shaded, clamp(amount, 0.0, 1.0));
    fragColor = vec4(result * (1.0 + max(amount - 1.0, 0.0) * 0.5), 1.0);
}
