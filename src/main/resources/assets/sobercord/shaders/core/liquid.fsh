#version 330
uniform sampler2D Sampler0;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

float edge(vec2 p, vec2 halfSize,float r) {
    vec2 q=abs(p)-halfSize+r;
    return length(max(q,0.))+min(max(q.x,q.y),0.)-r;
}
void main() {
    vec2 size=round(vertexColor.rg*255.);
    vec2 p=(texCoord0-.5)*size;
    vec2 halfSize=size*.5-1.;
    float r=min(11.,halfSize.y);
    float dist=edge(p,halfSize,r);
    float mask=1.-smoothstep(-.42,.42,dist);
    if(mask<.001)discard;
    vec2 q=p-clamp(p,-halfSize+r,halfSize-r);
    vec2 n=q/max(length(q),.0001);
    float bevel=exp(min(0.,dist)*.32);
    vec2 pixel=1./vec2(textureSize(Sampler0,0));
    vec2 uv=gl_FragCoord.xy*pixel;
    vec2 bend=vec2(n.x,-n.y)*pixel*bevel*12.;
    uv-=bend;
    vec2 d=pixel*(1.75+3.*bevel);
    vec3 c=texture(Sampler0,uv).rgb*.28;
    c+=texture(Sampler0,uv+d).rgb*.12;
    c+=texture(Sampler0,uv-d).rgb*.12;
    c+=texture(Sampler0,uv+vec2(d.x,-d.y)).rgb*.12;
    c+=texture(Sampler0,uv+vec2(-d.x,d.y)).rgb*.12;
    c+=texture(Sampler0,uv+vec2(d.x*2.,0.)).rgb*.06;
    c+=texture(Sampler0,uv-vec2(d.x*2.,0.)).rgb*.06;
    c+=texture(Sampler0,uv+vec2(0.,d.y*2.)).rgb*.06;
    c+=texture(Sampler0,uv-vec2(0.,d.y*2.)).rgb*.06;
    float glint=pow(abs(dot(n,normalize(vec2(.54,.84)))),5.);
    c+=vec3(.76,.9,1.)*(bevel*(.08+.68*glint)+.09*exp(-abs(p.y+halfSize.y*.58+p.x*.05)*.56));
    c.r+=.08*bevel*(texture(Sampler0,uv+bend*.22).r-c.r);
    fragColor=vec4(c,mask*vertexColor.a);
}
