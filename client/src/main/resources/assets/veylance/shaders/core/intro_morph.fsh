#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location=0) in vec2 texUv;
layout(location=1) in vec4 tint;
layout(location=2) in vec2 localUv;
layout(location=3) flat in ivec2 shapeData;
layout(location=0) out vec4 fragColor;
float field(vec2 uv, float t) {
    vec2 values = texture(Sampler0, vec2(clamp(uv.x,0.001,0.999), clamp(uv.y,0.001,0.999)*0.5)).rg;
    return mix(values.r,values.g,t)-128.0/255.0;
}
void main() {
    float phase=clamp(float(shapeData.x)/16000.0,0.0,1.0);
    float assembly=smoothstep(0.0,0.25,phase);
    float t=smoothstep(0.2,1.0,phase);
    vec2 cell=floor(texUv*vec2(16.0,8.0));
    float seed=fract(sin(dot(cell,vec2(127.1,311.7)))*43758.5453);
    vec2 direction=vec2(cos(seed*6.2831853),sin(seed*6.2831853));
    vec2 fragmentUv=texUv-direction*(1.0-assembly)*(0.055+seed*0.08);
    float d=field(fragmentUv,t);
    float aa=max(fwidth(d),0.0015);
    float coverage=smoothstep(-aa,aa,d);
    vec2 pixel=vec2(1.0/1024.0,1.0/512.0);
    vec2 gradient=vec2(field(texUv+vec2(pixel.x,0),t)-field(texUv-vec2(pixel.x,0),t),
                       field(texUv+vec2(0,pixel.y),t)-field(texUv-vec2(0,pixel.y),t));
    vec2 normal=normalize(gradient+vec2(0.000001));
    float bevel=exp(-max(d,0.0)*85.0)*coverage;
    float rim=exp(-abs(d)*230.0);
    float light=max(dot(normal,normalize(vec2(-0.65,-0.76))),0.0);
    float backLight=max(dot(normal,normalize(vec2(0.7,0.4))),0.0);
    float cy=540.0-219.0*t;
    vec2 screenUv=vec2((640.0+texUv.x*640.0)/1920.0,(cy-160.0+texUv.y*320.0)/1080.0);
    vec2 refracted=clamp(screenUv+normal*bevel*0.008,vec2(0.001),vec2(0.999));
    vec3 behind=texture(Sampler0,vec2(refracted.x,0.5+refracted.y*0.5)).rgb;
    float sweep=exp(-pow((texUv.x*0.8+texUv.y*0.35-(t*1.5-0.25))*20.0,2.0));
    float sparkle=pow(max(light,backLight*0.9),14.0)*rim;
    vec3 glass=behind*0.96+vec3(0.035,0.018,0.032);
    glass+=bevel*(vec3(0.92,0.76,0.9)*light*0.8+vec3(0.35,0.12,0.25)*backLight*0.25);
    glass+=vec3(1.0,0.87,0.96)*(rim*0.35+sweep*coverage*0.2+sparkle*0.9);
    float solid=smoothstep(0.74,1.0,t);
    vec3 color=mix(glass,vec3(1.0,0.388,0.682),solid);
    float alpha=mix(0.36,1.0,solid)*coverage;
    alpha=max(alpha,rim*(0.75+light*0.25)*(1.0-solid));
    fragColor=vec4(color,clamp(alpha,0.0,1.0)*tint.a);
    if(fragColor.a<0.002)discard;
}
