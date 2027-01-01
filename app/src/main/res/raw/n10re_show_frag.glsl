#version 300 es
// Shows the animation at the screen's full rate: blends the two frames from
// the net around the current moment and scales them up. Zoom, AOD drift and
// the fade and flash happen here, so they stay smooth too.
precision mediump float;
uniform sampler2D uA;
uniform sampler2D uB;
uniform float uMix;     // 0 = A, 1 = B
uniform float uZoom;
uniform vec2 uShift;
uniform float uLevel;   // entry fade, flash, home dimming
in vec2 vTex;
out vec4 fragColor;

void main() {
    vec2 uv = 0.5 + (vTex - 0.5) / uZoom + uShift;
    if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) {
        fragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    uv.y = 1.0 - uv.y;  // the frames are stored upside down
    vec3 c = mix(texture(uA, uv).rgb, texture(uB, uv).rgb, uMix);
    fragColor = vec4(clamp(c * uLevel, 0.0, 1.0), 1.0);
}
