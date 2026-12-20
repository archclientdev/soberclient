#version 330

// SoberClient GUI shapes drawn as signed distance fields: every edge is anti-aliased per screen pixel.
// The quad's UV carries the data: floor(uv / 4) = (radius px, mode + 4 * param px), the rest is the 0..1 local position.
// mode 0 = fill, 1 = outline, 2 = soft shadow (quad padded by param), 3 = glass rim (bright top, soft sides)

#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float roundedBox(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - (halfSize - radius);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
}

void main() {
    vec2 code = floor(texCoord0 / 4.0);
    vec2 local = texCoord0 - code * 4.0 - 1.5;
    vec2 size = 1.0 / max(abs(vec2(dFdx(local.x), dFdy(local.y))), vec2(0.00001));
    vec2 halfSize = size * 0.5;
    vec2 p = (local - 0.5) * size;
    float mode = mod(code.y, 4.0);
    float param = floor(code.y / 4.0);
    float alpha;

    if (mode < 0.5) {
        float r = min(code.x, min(halfSize.x, halfSize.y));
        alpha = clamp(0.5 - roundedBox(p, halfSize, r), 0.0, 1.0);
    } else if (mode < 1.5) {
        float t = max(param, 1.0);
        float r = min(code.x, min(halfSize.x, halfSize.y));
        float d = roundedBox(p, halfSize, r);
        alpha = clamp(0.5 - (abs(d + t * 0.5) - t * 0.5), 0.0, 1.0);
    } else if (mode < 2.5) {
        float blur = max(param, 1.0);
        vec2 inner = max(halfSize - blur, vec2(1.0));
        float r = min(code.x, min(inner.x, inner.y));
        float d = roundedBox(p, inner, r);
        alpha = 1.0 - smoothstep(-blur * 0.5, blur, d);
        alpha *= alpha;
    } else {
        float t = max(param, 1.0);
        float r = min(code.x, min(halfSize.x, halfSize.y));
        float d = roundedBox(p, halfSize, r);
        float edge = clamp(0.5 - (abs(d + t * 0.5) - t * 0.5), 0.0, 1.0);
        float top = clamp(0.5 - p.y / halfSize.y * 0.5, 0.0, 1.0);
        float sides = 1.0 - 0.55 * pow(clamp(abs(p.x) / halfSize.x, 0.0, 1.0), 6.0);
        alpha = edge * mix(0.28, 1.0, top * top) * sides;
    }

    if (alpha <= 0.002) {
        discard;
    }

    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha) * ColorModulator;
}
