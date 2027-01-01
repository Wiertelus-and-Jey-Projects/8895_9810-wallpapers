precision highp float;

uniform sampler2D uColor;
uniform sampler2D uField;
uniform vec2 uFieldSize;
uniform float uTexPerPx;
uniform float uDp;
uniform float uPhase;
uniform float uWave;
uniform float uReveal;
uniform float uHome;
uniform float uAod;
uniform float uAlpha;
uniform vec2 uShift;

varying vec2 vTex;

// Decodes 16-bit field (R hi, G lo) and mask (B) from one texel.
vec2 decodeFieldMask(vec2 uv) {
    vec3 rgb = texture2D(uField, uv).rgb;
    float field = (rgb.r * 255.0 * 256.0 + rgb.g * 255.0) / 65535.0;
    return vec2(field, rgb.b);
}

// Manual bilinear interpolation on the decoded scalar field and mask.
vec2 sampleFieldMask(vec2 uv) {
    vec2 p = uv * uFieldSize - 0.5;
    vec2 i = floor(p);
    vec2 f = p - i;
    vec2 inv = 1.0 / uFieldSize;
    vec2 u00 = (i + vec2(0.5, 0.5)) * inv;
    vec2 u10 = (i + vec2(1.5, 0.5)) * inv;
    vec2 u01 = (i + vec2(0.5, 1.5)) * inv;
    vec2 u11 = (i + vec2(1.5, 1.5)) * inv;
    vec2 a = decodeFieldMask(u00);
    vec2 b = decodeFieldMask(u10);
    vec2 c = decodeFieldMask(u01);
    vec2 d = decodeFieldMask(u11);
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

void main() {
    if (uAlpha <= 0.001) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }

    vec2 uv = clamp(vTex + uShift, 0.0, 1.0);
    vec2 fm = sampleFieldMask(uv);
    float f = fm.x;
    float mask = fm.y;
    vec3 vivid = texture2D(uColor, uv).rgb;

    // Finite-difference gradient in texel space (avoids OES_standard_derivatives).
    vec2 stepUv = 1.0 / uFieldSize;
    float fx = (sampleFieldMask(uv + vec2(stepUv.x, 0.0)).x - sampleFieldMask(uv - vec2(stepUv.x, 0.0)).x) * 0.5;
    float fy = (sampleFieldMask(uv + vec2(0.0, stepUv.y)).x - sampleFieldMask(uv - vec2(0.0, stepUv.y)).x) * 0.5;
    float g = length(vec2(fx, fy)) + 0.0001;

    // Contour density: n=5 on lock/home, sparser (n=3) on AOD.
    float n = mix(5.0, 3.0, uAod);
    float p = f * n + uPhase;
    float dTex = abs(p - floor(p + 0.5)) / (g * n);
    float dPx = dTex / max(uTexPerPx, 0.001);

    // Keep line width constant in screen dp across phones and tablets.
    // Core width stays the same on AOD because the phone dims the panel itself.
    float s = max(uDp * 0.55, 0.9);
    float coreW = 1.15 * s;
    float glowW = mix(5.2, 2.8, uAod) * s;
    float glowAmt = mix(0.28, 0.14, uAod);
    float line = exp(-pow(dPx / coreW, 2.0)) + glowAmt * exp(-dPx / glowW);

    // Fade flat areas so they do not turn into blobs.
    float fade = clamp(g * n * 18.0, 0.0, 1.0);

    // Soft brightness wave traveling along the contours.
    float wave = 0.82 + 0.18 * sin(uWave + f * 12.56637 + (uv.x + uv.y) * 3.14159);

    // Lock-screen draw-in reveal along the field value (edge0 < edge1).
    // Callers sweep uReveal from -0.06 (hidden) to 1.06 (fully shown).
    float rev = 1.0 - smoothstep(uReveal - 0.06, uReveal + 0.06, f);
    if (uReveal >= 1.06) rev = 1.0;

    // Home screen keeps a calm, dim remainder (~25%) so icons stay readable.
    float homeFade = mix(1.0, 0.25, uHome);

    vec3 col = vivid * (line * mask * fade * wave * rev * homeFade * uAlpha);
    col = pow(clamp(col, 0.0, 1.0), vec3(0.9));
    gl_FragColor = vec4(col, 1.0);
}
