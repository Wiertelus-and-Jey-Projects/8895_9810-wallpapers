package org.wiertelusjey.wallpapers.s8.tangram;

public class TangramData {
    public float currentAlpha;
    public float currentPosition;
    public int index;
    public int maskId;
    public float maxX;
    public float minX;
    public float pivotX;
    public float plusMoveX;
    public float plusMoveY;
    public float rotateY;
    public int textureId;
    public float easing = 0.1f;
    public float targetAlpha = 0.0f;
    public float plusHideMoveX = 0.0f;
    public float plusHideMoveY = 0.0f;
    public float showingProgress = 0.0f;

    public TangramData(int index) {
        this.currentAlpha = 0.0f;
        this.index = index;
        this.currentAlpha = 0.0f;
    }
}
