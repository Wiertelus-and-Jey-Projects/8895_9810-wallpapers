precision mediump float;
uniform mediump sampler2D uTextureOrig;
uniform mediump float uGlobalAlpha;
uniform mediump int uWithBlending;

varying mediump vec2 vTextureCoordOrig;

void main()
{
    mediump vec4 baseColor = texture2D(uTextureOrig, vTextureCoordOrig);
    mediump float alpha = baseColor.a * uGlobalAlpha;
    if (uWithBlending == 1) {
        baseColor.a = alpha;
    } else {
        baseColor.r *= alpha;
        baseColor.g *= alpha;
        baseColor.b *= alpha;
        baseColor.a = 1.0;
    }
    gl_FragColor = baseColor;
}