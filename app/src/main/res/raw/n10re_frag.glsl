precision highp float;

// Note 10 Reimagined: Samsung's Note 10 glass bubble, drawn live.
// 2.5D: a morphing rounded slab of clear glass. Its thick rounded edge bends
// the light, which gives the colour wash, the white glints and the dark rim.

uniform vec2 uRes;      // surface size in px
uniform float uDp;      // px per dp
uniform float uTime;    // seconds of motion, wraps at 1000
uniform vec3 uBg1;      // background, top right
uniform vec3 uBg2;      // background, bottom left
uniform vec3 uBody;     // the clear inside
uniform vec3 uC1;       // thin-film colours along the edge
uniform vec3 uC2;
uniform vec3 uC3;
uniform vec3 uDeep;     // saturated colour right at the rim
uniform float uIn;      // 0..1 entry on the lock screen
uniform float uZoom;
uniform float uBoost;
uniform float uHome;
uniform float uAod;     // 1 = always-on display: black, edge only
uniform float uAlpha;
uniform vec2 uShift;

varying vec2 vTex;

const float TAU = 6.2831853;
// All speeds are whole turns per 1000 s, so uTime can wrap without a jump.
const float W = TAU / 1000.0;

// Distance from the centre to the rim at angle a: a rounded square that
// turns, with bulges wandering around it.
float rimAt(float a, float t) {
    float turn = 0.35 * sin(t * W * 23.0) + 0.2 * sin(t * W * 37.0 + 1.0);
    float b = a - turn;
    float n = 4.2 + 1.2 * sin(t * W * 29.0 + 2.0);          // squareness
    float c = abs(cos(b)), s = abs(sin(b));
    float r = pow(pow(c, n) + pow(s, n), -1.0 / n);
    r += 0.05 * sin(2.0 * a + t * W * 41.0 + 0.5);
    r += 0.045 * sin(3.0 * a - t * W * 53.0 + 2.0);
    r += 0.025 * sin(5.0 * a + t * W * 67.0 + 4.0);
    return r;
}

vec3 film(float x) {
    x = fract(x) * 3.0;
    vec3 c = mix(uC1, uC2, smoothstep(0.0, 1.0, x));
    c = mix(c, uC3, smoothstep(1.0, 2.0, x));
    return mix(c, uC1, smoothstep(2.0, 3.0, x));
}

// Smooth value noise for the wisps inside the glass.
float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

// Signed distance to the rim of a blob (centre c, size R), and the outward
// direction. Corrected by the slope of rimAt, so the edge band stays even.
float blob(vec2 p, vec2 c, float R, float t, out vec2 outward, out float ang) {
    vec2 d = p - c;
    float len = length(d);
    ang = atan(d.y, d.x);
    float r = R * rimAt(ang, t);
    float dr = R * (rimAt(ang + 0.01, t) - rimAt(ang - 0.01, t)) / 0.02;
    vec2 radial = d / max(len, 1e-4);
    vec2 tangent = vec2(-radial.y, radial.x);
    // Normal of the curve r(a): radial minus the slope along the tangent.
    outward = normalize(radial * r - tangent * dr);
    return (len - r) * r / sqrt(r * r + dr * dr);
}

void main() {
    if (uAlpha <= 0.001) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    float shortSide = min(uRes.x, uRes.y);
    vec2 p = (vTex - 0.5) * uRes / shortSide;   // short side spans -0.5..0.5
    p.y = -p.y;
    p = p / uZoom + uShift;
    float t = uTime;
    float px = 1.0 / shortSide;

    // Background: soft gradient, lighter at the top right.
    vec2 uvS = vTex;
    vec3 bg = mix(uBg2, uBg1, clamp(0.5 + 0.6 * (uvS.x - uvS.y), 0.0, 1.0));

    // The bubble: big, right of centre, running off the right edge.
    float grow = mix(0.9, 1.0, uIn);
    vec2 c = vec2(0.5 + 0.06 * sin(t * W * 17.0), 0.08 + 0.06 * sin(t * W * 13.0 + 1.0));
    float R = 0.86 * grow;
    vec2 nOut; float ang;
    float sd = blob(p, c, R, t, nOut, ang);

    // Edge profile: a rounded edge of width B. e = 0 at the rim, 1 where it is flat.
    float B = 0.11 + 0.04 * sin(ang * 2.0 + t * W * 31.0);
    float e = clamp(-sd / B, 0.0, 1.0);
    float tilt = 1.0 - e;                          // 1 at the rim
    vec3 n = normalize(vec3(nOut * tilt, sqrt(max(1.0 - tilt * tilt, 0.0)) + 0.05));

    // Light: a big soft box at the top left, seen in the glass.
    vec3 L = normalize(vec3(-0.55, 0.6, 0.6));
    vec3 V = vec3(0.0, 0.0, 1.0);
    vec3 H = normalize(L + V);
    float spec = pow(max(dot(n, H), 0.0), 180.0);
    // A second, thin line light low on the right makes the streaks below.
    vec3 L2 = normalize(vec3(0.35, -0.75, 0.35));
    float spec2 = pow(max(dot(n, normalize(L2 + V)), 0.0), 400.0);

    // Colour of the glass: clear and bright inside, thin-film colours in a
    // wide soft zone along the edge, saturated right at the rim.
    float fres = pow(tilt, 1.6);
    // Colour gathers on the left and lower left, the top right stays clear.
    float side = smoothstep(-0.35, 0.85, dot(nOut, normalize(vec2(-1.0, -0.35))));
    float wash = exp(sd / (0.04 + 0.13 * side)) * (0.3 + 0.7 * side);
    float filmX = ang / TAU + 0.35 * wash + t * W * 7.0;
    vec3 tint = film(filmX);
    // Wisps: slow streaks of colour inside.
    vec2 q = (p - c) * vec2(1.6, 2.8);
    float wisp = noise(q + vec2(t * W * 40.0, -t * W * 30.0)) * 0.6
               + noise(q * 2.3 - vec2(t * W * 60.0, 0.0)) * 0.4;
    vec3 glass = uBody;
    glass = mix(glass, film(filmX + 0.3 + wisp), 0.05 + 0.12 * smoothstep(0.45, 0.85, wisp) * (0.3 + side));
    glass = mix(glass, tint, smoothstep(0.05, 0.85, wash) * 0.85);
    glass = mix(glass, uDeep, smoothstep(0.55, 1.0, fres) * 0.5);

    // The back edge seen through the glass: a second, smaller outline in the
    // lower left, where the original shows its folds.
    vec2 n2; float a2;
    vec2 c2 = c + vec2(0.06 + 0.05 * sin(t * W * 19.0), -0.09 + 0.04 * sin(t * W * 11.0));
    float sd2 = blob(p, c2, R * 0.93, t + 83.0, n2, a2);
    float lowLeft = smoothstep(0.55, 0.95, dot(normalize(p - c), normalize(vec2(-0.55, -0.83))));
    // Only near the front rim: the fold is where both edges come close.
    float near = exp(sd / 0.06);
    float back = exp(-pow(sd2 / 0.025, 2.0)) * lowLeft * near * step(sd, 0.0);
    float backGlint = exp(-pow((sd2 + 0.012) / 0.005, 2.0)) * lowLeft * near * step(sd, 0.0);
    glass = mix(glass, uDeep, back * 0.5);
    glass += vec3(backGlint * 0.85);

    glass += vec3(spec * 0.9 + spec2 * 0.8);
    // The inner end of the rounded edge catches a thin bright line.
    // Only in a few patches that wander slowly along the rim.
    float patches = smoothstep(0.55, 0.8, noise(vec2(ang * 2.4 + t * W * 20.0, 3.7)))
                  * smoothstep(0.62, 0.85, noise(vec2(ang * 1.1 - t * W * 13.0, 9.1)) + 0.25 * side);
    float innerEdge = exp(-pow((sd + B * 0.92) / 0.005, 2.0));
    glass += vec3(innerEdge * 0.7 * patches);
    // and just outside it the thick glass looks a bit deeper.
    glass = mix(glass, tint * 0.92, exp(-pow((sd + B * 0.6) / (B * 0.35), 2.0)) * 0.35 * side);
    // A fine darker line right at the rim, strongest low left.
    float rimLine = exp(-pow(sd / (max(uDp * 0.8, 1.2) * px), 2.0));
    glass = mix(glass, uDeep * 0.6, rimLine * (0.15 + 0.5 * lowLeft));

    // Antialiased silhouette.
    float cover = 1.0 - smoothstep(-px, px, sd);
    vec3 col = mix(bg, glass, cover);

    // Always-on display: black, only the colours of the rounded edge.
    vec3 aodCol = (tint * smoothstep(0.35, 1.0, fres) * 0.9 + vec3(spec + spec2) * 0.6) * cover;
    col = mix(col, aodCol, uAod);

    // Entry fades up from black, home a little dimmer, unlock flashes.
    col *= uIn * uAlpha * mix(1.0, 0.85, uHome) * uBoost;
    gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
