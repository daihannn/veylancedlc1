#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};
uniform sampler2D Sampler0;
layout(location=0) in vec2 texUv;
layout(location=1) in vec4 tint;
layout(location=2) in vec2 localUv;
layout(location=3) flat in ivec2 shapeData;
layout(location=0) out vec4 fragColor;
float remap(float position,float extent,float border,float source,float sourceBorder) {
    if(position<border)return position/border*sourceBorder/source;
    if(position>extent-border)return 1.0-(extent-position)/border*sourceBorder/source;
    return (sourceBorder+(position-border)/max(0.001,extent-2.0*border)*(source-2.0*sourceBorder))/source;
}
void main() {
    vec2 extent=1.0/max(fwidth(localUv),vec2(0.00001));
    vec2 source=vec2(textureSize(Sampler0,0))/4.0;
    float border=min(float(shapeData.x)/16.0,min(extent.x,extent.y)*0.5);
    float sourceBorder=min(14.0,min(source.x,source.y)*0.5);
    vec2 position=localUv*extent;
    vec2 uv=vec2(remap(position.x,extent.x,border,source.x,sourceBorder),remap(position.y,extent.y,border,source.y,sourceBorder));
    fragColor=texture(Sampler0,uv)*tint;
    fragColor.a*=ColorModulator.a;
    if(fragColor.a<=0.0)discard;
}
