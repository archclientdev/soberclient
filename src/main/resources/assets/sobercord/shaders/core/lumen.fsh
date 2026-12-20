#version 330
in vec2 texCoord;
layout(location=0) out vec4 fragColor;
uniform sampler2D Scene;
uniform sampler2D Depth;
layout(std140) uniform Projection { mat4 ProjMat; };
const vec3 weights = vec3(.2126,.7152,.0722);
#if LOOK == 1
const vec3 sunTint = vec3(1.105,1.017,.922);
const float saturation = 1.13, contrast = 1.105, haze = .13, radiance = .24;
#elif LOOK == 2
const vec3 sunTint = vec3(.99,1.024,1.05);
const float saturation = 1.065, contrast = 1.065, haze = .068, radiance = .09;
#else
const vec3 sunTint = vec3(1.045,1.018,.99);
const float saturation = 1.12, contrast = 1.085, haze = .095, radiance = .16;
#endif
float linearDepth(vec2 p) {
    float d = texture(Depth,p).r;
    return abs(ProjMat[3][2]) / max(.00001, -ProjMat[2][2] - (2.*d-1.));
}
vec3 sampleColor(vec2 p) { return texture(Scene,clamp(p,vec2(.0001),vec2(.9999))).rgb; }
vec3 bright(vec3 c) {
    return c * smoothstep(.68,.98,dot(c,weights)) * (.45+.55*max(0.,c.r-c.b));
}
void main() {
    vec2 uv=texCoord;
    vec2 size=vec2(textureSize(Scene,0));
    float viewHeight=size.y;
    float far=abs(ProjMat[3][2])/max(.00001,-ProjMat[2][2]-1.);
    vec2 px=1./size;
    vec3 base = sampleColor(uv);
    float z = linearDepth(uv);
    float scene = smoothstep(.6,1.5,z)*(1.-smoothstep(.86, .995,z/far));
    float lum = dot(base,weights);
    float radius = clamp(.105*viewHeight/max(z,1.),1.5,10.);
    float occlusion = 0.;
    vec3 soft = vec3(0.), bloom = vec3(0.);
    // Paired depths cancel the slope of a flat block face.
    for(int i=0;i<4;i++) {
        float a = float(i)*.78539816;
        vec2 axis = vec2(cos(a),sin(a))*px;
        vec2 q = axis*radius;
        float l = z-linearDepth(clamp(uv+q,vec2(0.),vec2(1.)));
        float r = z-linearDepth(clamp(uv-q,vec2(0.),vec2(1.)));
        float band = max(.12,z*.012);
        float local = 1.-smoothstep(2.*band,6.*band,max(abs(l),abs(r)));
        occlusion += smoothstep(.035*band,.85*band,l+r)*local;
        soft += sampleColor(uv+axis)+sampleColor(uv-axis);
        vec2 halo = axis*clamp(viewHeight/180.,3.,12.);
        bloom += bright(sampleColor(uv+halo))+bright(sampleColor(uv-halo));
    }
    vec3 color = base + clamp((base-soft*.125)*.33,vec3(-.043),vec3(.043))*scene;
    color *= 1.-.087*occlusion*scene;
    float daylight = smoothstep(.19,.88,lum);
    color *= mix(vec3(.965,1.,1.052),sunTint,daylight);
    color = mix(vec3(dot(color,weights)),color,saturation);
    color += (contrast-1.)*(color-.44)*4.*color*(1.-color);
    color += bloom*(.125*radiance)*(1.-clamp(color,0.,1.));
    float mist = smoothstep(22.,max(60.,far*.82),z)*haze*scene;
    color = mix(color,vec3(.59,.72,.82)*(.28+.72*lum),mist);
    if (SUBMERGED==1) {
        color = mix(color,vec3(.055,.36,.41)*(.38+lum),.28*smoothstep(1.,28.,z));
    }
    // Roll off highlights while preserving white and black endpoints.
    vec3 over = max(color-.86,vec3(0.));
    color = min(color,vec3(.86))+over/(1.+over*2.1);
    fragColor = vec4(clamp(color,0.,1.),1.);
}
