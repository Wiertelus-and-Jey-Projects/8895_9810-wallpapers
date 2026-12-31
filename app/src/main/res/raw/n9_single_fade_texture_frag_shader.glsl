precision mediump float;
uniform mediump sampler2D uTextureOrig;
uniform mediump float uGlobalAlpha;
uniform mediump float uFadeInFeather;
uniform mediump float uFadeInZ;
uniform mediump float uFadeInStartZ;
uniform mediump float uLightFeather;
uniform mediump float uLightCenterWidth;
uniform mediump float uLightMaxRatio;
uniform mediump float uOverBrightnessZ;
uniform mediump float uOverBrightnessAlpha;
uniform mediump int uWithBlending;

varying mediump vec2 vTextureCoordOrig;
varying mediump float vDepth;
varying mediump vec3 vNormal;
varying mediump vec3 vLightDirection;

void main()
{
//    mediump float overBrightness = max(0.0, dot(vLightDirection, vNormal));
    mediump float distance = abs(uOverBrightnessZ - vDepth);
    distance -= uLightCenterWidth;
    mediump float overBrightness = (uLightFeather - distance) / uLightFeather;
    if (overBrightness > 1.0) overBrightness = 1.0;
    overBrightness *= uLightMaxRatio;
    if (overBrightness < 0.0) overBrightness = 0.0;
    overBrightness *= uOverBrightnessAlpha;
    overBrightness += 1.0;

    mediump vec4 baseColor;
    baseColor = texture2D(uTextureOrig, vTextureCoordOrig);
    if (baseColor.r > 0.0) baseColor.r *= overBrightness;
    if (baseColor.g > 0.0) baseColor.g *= overBrightness;
    if (baseColor.b > 0.0) baseColor.b *= overBrightness;

    mediump float fadeInAmount = vDepth - uFadeInZ;
    if (fadeInAmount > 0.0) {
        fadeInAmount /= uFadeInFeather;
        if (fadeInAmount > 1.0) fadeInAmount = 1.0;
        baseColor.a *= fadeInAmount;
    } else {
        baseColor.a = 0.0;
    }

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