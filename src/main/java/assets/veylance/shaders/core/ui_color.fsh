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
float segmentDistance(vec2 p, vec2 start, vec2 end) {
vec2 segment = end - start;
float along = clamp(dot(p - start, segment) / dot(segment, segment), 0.0, 1.0);
return length(p - (start + along * segment));
}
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
vec2 extent = 1.0 / max(fwidth(localUv), vec2(0.00001));
if (shapeData.y >= 20000) {
vec2 p = localUv * extent;
int code = shapeData.y - 20000;
float tw = min(float(shapeData.x) / 8.0, extent.x);
float th = float(code / 10);
bool line = code % 10 == 1;
float rb = min(th * 0.65, min(extent.x, extent.y - th) * 0.5), rt = min(th * 0.42, tw * 0.5);
vec2 bodyHalf = vec2(extent.x * 0.5, (extent.y - th) * 0.5);
vec2 qb = abs(p - vec2(extent.x * 0.5, th + bodyHalf.y)) - (bodyHalf - rb);
float db = length(max(qb, 0.0)) + min(max(qb.x, qb.y), 0.0) - rb;
vec2 tabHalf = vec2(tw * 0.5, (th + rb) * 0.5);
vec2 qt = abs(p - tabHalf) - (tabHalf - rt);
float dt = length(max(qt, 0.0)) + min(max(qt.x, qt.y), 0.0) - rt;
float d = min(db, dt);
float shape = clamp(0.5 - d, 0.0, 1.0);
if (line) shape = max(0.0, shape - clamp(0.5 - (d + 1.25), 0.0, 1.0));
fragColor = vec4(fillColor.rgb, fillColor.a * shape) * ColorModulator;
if (fragColor.a <= 0.0) discard;
return;
}
float radius = min(float(shapeData.x) / 16.0, min(extent.x, extent.y) * 0.5);
vec2 q = abs(localUv * extent - extent * 0.5) - (extent * 0.5 - radius);
float edge = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
float coverage = clamp(0.5 - edge, 0.0, 1.0);
float fade = 1.0;
vec3 rgb = fillColor.rgb;
if (shapeData.y == 4000 || shapeData.y == 4001) {
vec2 cornerUv = shapeData.y == 4001 ? vec2(1.0) - localUv : localUv;
vec2 p = cornerUv * 8.0;
float distanceToPath = min(segmentDistance(p, vec2(1.0, 1.0), vec2(4.0, 1.0)),
segmentDistance(p, vec2(7.0, 4.0), vec2(7.0, 7.0)));
if (p.x >= 4.0 && p.y <= 4.0) {
distanceToPath = min(distanceToPath, abs(length(p - vec2(4.0)) - 3.0));
}
float pixelWidth = max(max(fwidth(localUv).x, fwidth(localUv).y) * 8.0, 0.00001);
coverage = min(coverage, clamp(0.5 + (1.0 - distanceToPath) / pixelWidth, 0.0, 1.0));
}
if (shapeData.y == 1) fade = 1.0 - localUv.y;
else if (shapeData.y == 2) fade = 1.0 - localUv.x;
else if (shapeData.y == 3) {
vec2 p = (localUv - vec2(0.5)) * 4.0;
fade = exp(-dot(p, p) * 0.5);
} else if (shapeData.y == 4) {
rgb = mix(vec3(1.0), rgb, localUv.x) * (1.0 - localUv.y);
} else if (shapeData.y == 5) {
vec3 p = abs(fract(vec3(localUv.x) + vec3(0.0, 2.0/3.0, 1.0/3.0)) * 6.0 - 3.0);
rgb = clamp(p - 1.0, 0.0, 1.0);
} else if (shapeData.y == 6) {
float tile = mod(floor(localUv.x * extent.x / 4.0)
+ floor(localUv.y * extent.y / 4.0), 2.0);
rgb = mix(vec3(mix(0.18, 0.35, tile)), rgb, localUv.x);
}
if (shapeData.y >= 700 && shapeData.y < 1000) {
float stroke = float(shapeData.y - 700) / 16.0;
float inner = clamp(0.5 - (edge + stroke), 0.0, 1.0);
coverage = max(0.0, coverage - inner);
}
if (shapeData.y >= 6000 && shapeData.y < 7000) {
float across = abs((localUv.y - 0.5) * extent.y);
float core = clamp(1.1 - across, 0.0, 1.0);
float shoulder = exp(-across * across / max(1.0, extent.y * extent.y * 0.045));
float ends = smoothstep(0.0, 0.04, localUv.x) * smoothstep(0.0, 0.04, 1.0 - localUv.x);
float phase = float(shapeData.y - 6000) / 1000.0;
float highlight = 0.72 + 0.28 * pow(0.5 + 0.5 * cos((localUv.x - phase) * 6.2831853), 3.0);
fade = (core * 0.65 + shoulder * 0.35) * ends * highlight;
}
if (shapeData.y >= 7000 && shapeData.y < 8000) {
float padding = max(float(shapeData.x) / 16.0, 1.0);
float pixelScale = padding / 32.0;
vec2 halfSize = max(extent * 0.5 - vec2(padding), vec2(0.5));
float cornerRadius = min(pixelScale * 12.0, min(halfSize.x, halfSize.y));
vec2 footprint = abs((localUv - vec2(0.5)) * extent)
- (halfSize - vec2(cornerRadius));
float distanceToFootprint = length(max(footprint, vec2(0.0)))
+ min(max(footprint.x, footprint.y), 0.0) - cornerRadius;
float antialias = max(fwidth(distanceToFootprint), pixelScale * 1.8);
float inside = 1.0 - smoothstep(-antialias, antialias, distanceToFootprint);
float coreWidth = max(pixelScale * 2.0, 0.85);
float coreDistance = distanceToFootprint / coreWidth;
float core = exp(-0.5 * coreDistance * coreDistance);
float shoulderDistance = distanceToFootprint / (padding * 0.25);
float shoulder = exp(-0.5 * shoulderDistance * shoulderDistance);
float exterior = max(distanceToFootprint, 0.0);
float haloDistance = exterior / (padding * 0.47);
float halo = exp(-0.5 * haloDistance * haloDistance);
float reach = 1.0 - smoothstep(padding * 0.66, max(padding - 0.75, padding * 0.67), exterior);
float phase = float(shapeData.y - 7000) / 1000.0;
float breathing = 0.94 + 0.06 * sin(phase * 6.2831853);
coverage = clamp(0.18 * inside + 0.25 * shoulder
+ 0.40 * halo * (1.0 - inside) + 0.45 * core, 0.0, 1.0) * reach;
fade = breathing;
rgb = mix(fillColor.rgb, vec3(1.0), core * 0.30);
}
if (shapeData.y >= 8000 && shapeData.y < 9000) {
float phase = float(shapeData.y - 8000) / 1000.0;
vec2 px = localUv * extent;
float slant = 0.55;
float span = extent.x + extent.y * slant;
float along = (px.x + (extent.y - px.y) * slant) / span;
float centre = phase * 1.7 - 0.35;
float d = (along - centre) * span / max(extent.y, 1.0);
float sheen = exp(-d * d * 1.6) * 0.55;
float core = exp(-d * d * 22.0);
float trail = exp(-pow(d + 0.55, 2.0) * 14.0) * 0.35;
float top = 0.75 + 0.25 * (1.0 - localUv.y);
fade = (sheen + core + trail) * top;
rgb = vec3(1.0);
}
if(shapeData.y>=10000){
int orientation=shapeData.y/10000;
float sigma=max(float(shapeData.y-orientation*10000)/16.0,1.0);
vec2 center=orientation==2?vec2(extent.x*0.5,0.0):orientation==3?vec2(extent.x,extent.y*0.5):vec2(0.0,extent.y*0.5);
vec2 p=localUv*extent-center;
fade=exp(-0.5*dot(p,p)/(sigma*sigma));
}
if(shapeData.y>=1000&&shapeData.y<=2000){
vec2 p=(localUv-vec2(0.5))*extent;
float diameter=min(extent.x,extent.y);
float outerRadius=max(diameter*0.5-0.75,0.5);
float thickness=min(max(diameter*0.17,0.75),outerRadius);
float progress=float(shapeData.y-1000)/1000.0;
vec4 ring=(ringSample(p+vec2(-0.25,-0.25),outerRadius,thickness,progress,fillColor.rgb)
+ringSample(p+vec2(0.25,-0.25),outerRadius,thickness,progress,fillColor.rgb)
+ringSample(p+vec2(-0.25,0.25),outerRadius,thickness,progress,fillColor.rgb)
+ringSample(p+vec2(0.25,0.25),outerRadius,thickness,progress,fillColor.rgb))*0.25;
rgb=ring.rgb/max(ring.a,0.00001);
coverage=ring.a;
}
if (shapeData.y < 0) {
int code = -shapeData.y - 1;
int index = code % 16;
int count = max((code % 512) / 16, 1);
bool stroke = code >= 512;
vec2 p = (localUv - vec2(0.5)) * extent;
float diameter = min(extent.x, extent.y);
float outer = diameter * 0.5 - 1.0;
float inner = outer * float(shapeData.x % 1000) / 1000.0;
float gap = diameter * float(shapeData.x / 1000) / 1000.0;
float thickness = max(outer - inner, 1.0);
float corner = min(thickness * 0.22, diameter * 0.03);
vec3 s = vec3(abs(length(p) - (outer + inner) * 0.5) - thickness * 0.5, -1e5, -1e5);
if (count > 1) {
float stepAngle = 6.2831853 / float(count);
float a1 = -1.5707963 - stepAngle * 0.5 + stepAngle * float(index);
float a2 = a1 + stepAngle;
s.y = -dot(p, vec2(-sin(a1), cos(a1))) + gap * 0.5;
s.z = -dot(p, vec2(sin(a2), -cos(a2))) + gap * 0.5;
}
s += corner;
float distanceToShape = length(max(s, 0.0)) + min(max(s.x, max(s.y, s.z)), 0.0) - corner;
coverage = clamp(0.5 - distanceToShape, 0.0, 1.0);
if (stroke) coverage = max(0.0, coverage - clamp(0.5 - (distanceToShape + 1.25), 0.0, 1.0));
rgb = fillColor.rgb;
fade = 1.0;
}
fragColor = vec4(rgb, fillColor.a * coverage * fade) * ColorModulator;
if (fragColor.a <= 0.0) discard;
}
