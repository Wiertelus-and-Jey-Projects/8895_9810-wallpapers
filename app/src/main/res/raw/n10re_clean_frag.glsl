#version 300 es
// Polishes a frame from the net into one of twice the size. Along an edge it
// averages far, across it hardly at all, so lines come out smooth and sharp
// instead of stairs and specks. Flat areas just lose their grain.
precision highp float;
uniform sampler2D uFrame;   // the raw frame, linear filtering
uniform vec2 uStep;         // one texel of it
uniform vec2 uOut;          // size of this frame in px
out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
vec3 at(vec2 p) { return texture(uFrame, p).rgb; }

void main() {
    vec2 p = gl_FragCoord.xy / uOut;   // same orientation as the raw frame
    vec2 s = uStep;

    // Which way does the edge run here? Structure tensor from a 4 x 4 grid of
    // samples, 3 x 3 gradients of 2 x 2 each.
    float g[16];
    for (int j = 0; j < 4; j++) {
        for (int i = 0; i < 4; i++) g[j * 4 + i] = luma(at(p + (vec2(float(i), float(j)) - 1.5) * s));
    }
    float xx = 0.0, yy = 0.0, xy = 0.0;
    for (int j = 0; j < 3; j++) {
        for (int i = 0; i < 3; i++) {
            float a = g[j * 4 + i], b = g[j * 4 + i + 1], c = g[j * 4 + i + 4], e = g[j * 4 + i + 5];
            float gx = (b + e - a - c), gy = (c + e - a - b);
            float w = (i == 1 && j == 1) ? 2.0 : 1.0;
            xx += gx * gx * w; yy += gy * gy * w; xy += gx * gy * w;
        }
    }
    float d = sqrt((xx - yy) * (xx - yy) + 4.0 * xy * xy);
    float l1 = 0.5 * (xx + yy + d), l2 = 0.5 * (xx + yy - d);
    vec2 across = d > 1e-8 ? normalize(vec2(2.0 * xy, yy - xx + d)) : vec2(1.0, 0.0);
    across = xx >= yy && d > 1e-8 ? normalize(vec2(xx - yy + d, 2.0 * xy)) : across;
    vec2 along = vec2(-across.y, across.x);
    float edge = l1 + l2 > 1e-6 ? pow((l1 - l2) / (l1 + l2), 2.0) : 0.0;
    edge *= smoothstep(0.0002, 0.002, l1);           // weak gradients are grain, not edges

    // Long thin kernel along the edge, round in flat areas.
    float sAlong = mix(1.1, 2.2, edge);
    float sAcross = mix(1.1, 0.45, edge);
    vec3 c = at(p);
    vec3 sum = vec3(0.0);
    float total = 0.0;
    float stepAcross = mix(1.0, 0.4, edge);
    for (int j = -1; j <= 1; j++) {
        for (int i = -3; i <= 3; i++) {
            float a = float(i) * 0.9, b = float(j) * stepAcross;
            vec3 n = at(p + (along * a + across * b) * s);
            vec3 dc = n - c;
            float w = exp(-a * a / (2.0 * sAlong * sAlong) - b * b / (2.0 * sAcross * sAcross)
                          - dot(dc, dc) / mix(0.02, 0.2, edge));
            sum += n * w;
            total += w;
        }
    }
    fragColor = vec4(sum / total, 1.0);
}
