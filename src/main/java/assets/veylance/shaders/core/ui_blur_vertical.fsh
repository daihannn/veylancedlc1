#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 extent = vec2(textureSize(Sampler0, 0));
float sigma = max(24.0 * min(extent.x / 240.0, extent.y / 135.0), 0.5);
float falloff = -0.5 / (sigma * sigma);
vec2 texel = vec2(0.0, 1.0 / extent.y);
int radius = int(ceil(sigma * 3.0));
vec3 color = texture(Sampler0, screenUv).rgb;
float total = 1.0;
for (int i = 1; i <= radius; i += 2) {
float near = exp(falloff * float(i * i));
float far = exp(falloff * float((i + 1) * (i + 1)));
float offset = (float(i) * near + float(i + 1) * far) / (near + far);
color += (texture(Sampler0, screenUv + texel * offset).rgb
+ texture(Sampler0, screenUv - texel * offset).rgb) * (near + far);
total += 2.0 * (near + far);
}
fragColor = vec4(color / total, 1.0);
}
