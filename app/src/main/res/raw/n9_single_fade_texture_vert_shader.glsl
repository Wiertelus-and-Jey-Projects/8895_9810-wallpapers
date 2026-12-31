uniform mat4 uWorldMatrix;
uniform mat4 uModelMatrix;
uniform vec3 uLightPos;

attribute vec4 aPosition;
attribute vec3 aNormal;
attribute vec2 aTextureCoordOrig;

varying vec2 vTextureCoordOrig;
varying float vDepth;
varying vec3 vNormal;
varying vec3 vLightDirection;

void main()
{
    gl_Position = uWorldMatrix * aPosition;
    vTextureCoordOrig = aTextureCoordOrig;

    vDepth = aPosition.z;
//    vNormal = normalize(vec3(uModelMatrix * vec4(aNormal, 0.0)));
//
//    vec3 modelPosition = vec3(uModelMatrix * aPosition);
//    vLightDirection = normalize(uLightPos - modelPosition);
}
