precision mediump float;

// Scales the smaller frame up to the screen.
uniform sampler2D uFrame;
varying vec2 vTex;

void main() {
    gl_FragColor = texture2D(uFrame, vTex);
}
