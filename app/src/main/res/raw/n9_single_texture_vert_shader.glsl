uniform mat4 uWorldMatrix;

attribute vec4 aPosition;
attribute vec2 aTextureCoordOrig;

varying vec2 vTextureCoordOrig;

void main()
{
    gl_Position = uWorldMatrix * aPosition;
    vTextureCoordOrig = aTextureCoordOrig;
}
