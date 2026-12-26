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
// Scan band, angular wave, glow and trail adapted from Recoin core/target_scan.fsh.
// Reconstruction retains the destination's reversed-Z projection convention.
void main() {
    if(params.z<.5)discard;
    float depth=texture(DepthSampler,screenUv).r;
    if(depth<=.000001 || depth>=1.0)discard;
    vec3 pos=viewAt(screenUv,depth);
    vec3 rel=pos-target.xyz;
    float radius=max(.1,colorA.w*.75+.2);
    if(dot(rel.xz,rel.xz)>radius*radius || rel.y<-.05 || rel.y>target.w+.2)discard;
    float time=colorB.w;
    float phase=mod(time,2.2)/2.2*6.28318530718;
    float speed=abs(cos(phase));
    float direction=cos(phase)>=0?1:-1;
    float band=.12+(target.w-.25)*(.5+.5*sin(phase));
    float theta=atan(rel.z,rel.x);
    float wave=.03*speed*speed*(sin(theta*3+time*2.6)+.45*sin(theta*5-time*3.4));
    float d=rel.y-(band+wave);
    float dist=abs(d);
    float core=1-smoothstep(.06*.7,.06,dist);
    float hot=1-smoothstep(.06*.25,.06*.45,dist);
    float glow=exp(-dist/.12)*.6;
    float ambient=exp(-dist/.55)*.12;
    float behind=-d*direction-.06;
    float trail=0;
    if(behind>0)trail=(1-clamp(behind/(.5*(.25+.75*speed)),0,1))*.5*smoothstep(0,.25,speed);
    vec3 tint=mix(colorA.rgb,colorB.rgb,.5+.5*sin(time/.7));
    tint=mix(tint,vec3(1,.25,.38),clamp(params.w,0,1));
    vec3 hotColor=mix(tint,vec3(1),.7);
    vec3 result=tint*(core+glow+ambient+trail)+hotColor*hot;
    fragColor=vec4(result*params.x*params.y,0);
}
