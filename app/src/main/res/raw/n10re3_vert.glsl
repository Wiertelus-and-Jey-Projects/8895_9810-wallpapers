#version 300 es
in vec2 aPos;
in vec2 aTex;
out vec2 vTex;

void main() {
    vTex = aTex;
    gl_Position = vec4(aPos, 0.0, 1.0);
}
