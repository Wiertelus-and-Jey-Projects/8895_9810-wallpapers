precision mediump float;
uniform mediump float uGlobalAlpha;
uniform mediump vec3 uDiffuseColor;

varying mediump vec4 vColor;

void main()
{
    gl_FragColor = vec4(uDiffuseColor.r, uDiffuseColor.g, uDiffuseColor.b, uGlobalAlpha);
}