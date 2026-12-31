uniform mat4 uWorldMatrix;

attribute vec4 aPosition;

void main()
{
    gl_Position = uWorldMatrix * aPosition;
}
