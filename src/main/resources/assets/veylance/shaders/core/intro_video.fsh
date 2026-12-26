#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location=0) in vec2 texUv;
layout(location=1) in vec4 tint;
layout(location=0) out vec4 fragColor;
void main() {
    vec3 c = texture(Sampler0, texUv).rgb;
    // Retain neutral glass highlights; grade saturated video light to the menu rose.
    float hi = max(c.r, max(c.g, c.b));
    float lo = min(c.r, min(c.g, c.b));
    float chroma = hi - lo;
    vec3 rose = vec3(1.0, 0.14, 0.47);
    vec3 graded = vec3(lo) + rose * chroma;
    graded = pow(graded, vec3(1.18));
    fragColor = vec4(graded, 1.0) * tint;
}
