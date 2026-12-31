package org.wiertelusjey.wallpapers.n8.tangram;

public interface TangramObjectInterface {
    void changeSize(float f, float f2);

    void createProgram();

    void destroyProgram();

    void draw(float[] fArr);

    void setAlpha(float f);

    void setScale(float f, float f2);

    void setTranslation(float f, float f2, float f3);
}
