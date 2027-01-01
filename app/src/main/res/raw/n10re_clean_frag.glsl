#version 300 es
// Takes the grain out of a frame from the net: a small edge-keeping blur.
// Neighbours of a very different colour count little, so highlights stay sharp.
precision mediump float;
uniform sampler2D uFrame;
uniform vec2 uStep;     // one texel
in vec2 vTex;
out vec4 fragColor;

void main() {
    vec2 at = gl_FragCoord.xy * uStep;  // same texel as written, no flip
    vec3 c = texture(uFrame, at).rgb;
    vec3 sum = c;
    float weight = 1.0;
    for (int y = -2; y <= 2; y++) {
        for (int x = -2; x <= 2; x++) {
            if (x == 0 && y == 0) continue;
            vec3 n = texture(uFrame, at + vec2(float(x), float(y)) * uStep).rgb;
            vec3 d = n - c;
            float w = exp(-float(x * x + y * y) / 4.5 - dot(d, d) / 0.012);
            sum += n * w;
            weight += w;
        }
    }
    fragColor = vec4(sum / weight, 1.0);
}
