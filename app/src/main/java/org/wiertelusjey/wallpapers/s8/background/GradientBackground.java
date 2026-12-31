package org.wiertelusjey.wallpapers.s8.background;

import android.opengl.GLES30;
import android.util.Log;
import org.wiertelusjey.wallpapers.s8.common.ColorShaderProgram;
import org.wiertelusjey.wallpapers.s8.common.VertexArray;

public class GradientBackground {
    private static final int COLOR_COMPONENT_COUNT = 3;
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final int STRIDE = 20;
    private float[] gridentData;
    float imageHeight;
    private float[][] inputColor;
    private float[] inputPosition;
    private final VertexArray vertexArray;

    private void transformGrident() {
        this.gridentData = new float[(this.inputPosition.length - 1) * 5 * 6];
        int i = 0;
        for (int i2 = 0; i2 < this.inputPosition.length; i2++) {
            this.inputPosition[i2] = 1.0f - ((this.inputPosition[i2] / this.imageHeight) * 2.0f);
        }
        for (int i3 = 0; i3 < this.inputColor.length; i3++) {
            float[] temp = this.inputColor[i3];
            for (int j = 0; j < temp.length; j++) {
                this.inputColor[i3][j] = this.inputColor[i3][j] / 255.0f;
            }
        }
        int i4 = 0;
        while (i4 < this.inputPosition.length - 1) {
            int j2 = i;
            while (j2 < 6) {
                float positionX = 0.5f;
                float positionY = 0.0f;
                float colorR = 0.0f;
                float colorG = 0.0f;
                float colorB = 0.0f;
                if (j2 == 0) {
                    positionX = 0.0f;
                    positionY = (this.inputPosition[i4 + 1] + this.inputPosition[i4]) / 2.0f;
                    colorR = (this.inputColor[i4][i] + this.inputColor[i4 + 1][i]) / 2.0f;
                    colorG = (this.inputColor[i4][1] + this.inputColor[i4 + 1][1]) / 2.0f;
                    colorB = (this.inputColor[i4][2] + this.inputColor[i4 + 1][2]) / 2.0f;
                } else if (j2 == 1 || j2 == 5) {
                    positionX = -1.0f;
                    positionY = this.inputPosition[i4 + 1];
                    colorR = this.inputColor[i4 + 1][i];
                    colorG = this.inputColor[i4 + 1][1];
                    colorB = this.inputColor[i4 + 1][2];
                } else if (j2 == 2) {
                    positionX = 1.0f;
                    positionY = this.inputPosition[i4 + 1];
                    colorR = this.inputColor[i4 + 1][i];
                    colorG = this.inputColor[i4 + 1][1];
                    colorB = this.inputColor[i4 + 1][2];
                } else if (j2 == 3) {
                    positionX = 1.0f;
                    positionY = this.inputPosition[i4];
                    colorR = this.inputColor[i4][i];
                    colorG = this.inputColor[i4][1];
                    colorB = this.inputColor[i4][2];
                } else if (j2 == 4) {
                    positionX = -1.0f;
                    positionY = this.inputPosition[i4];
                    colorR = this.inputColor[i4][i];
                    colorG = this.inputColor[i4][1];
                    colorB = this.inputColor[i4][2];
                }
                int index = (j2 * 5) + (i4 * 6 * 5);
                this.gridentData[index] = positionX;
                this.gridentData[index + 1] = positionY;
                this.gridentData[index + 2] = colorR;
                this.gridentData[index + 3] = colorG;
                this.gridentData[index + 4] = colorB;
                j2++;
                i = 0;
            }
            i4++;
            i = 0;
        }
    }

    public GradientBackground(float[] inputPosition, float[][] inputColor, float imageHeight) {
        this.imageHeight = 2960.0f;
        this.inputPosition = (float[]) inputPosition.clone();
        this.inputColor = (float[][]) inputColor.clone();
        this.imageHeight = imageHeight;
        transformGrident();
        this.vertexArray = new VertexArray(this.gridentData);
    }

    public void bindData(ColorShaderProgram colorProgram) {
        this.vertexArray.setVertexAttribPointer(0, colorProgram.getPositionAttributeLocation(), 2, 20);
        this.vertexArray.setVertexAttribPointer(2, colorProgram.getColorAttributeLocation(), 3, 20);
    }

    public void draw() {
        int rectCount = (this.gridentData.length / 5) / 6;
        for (int i = 0; i < rectCount; i++) {
            GLES30.glDrawArrays(6, i * 6, 6);
        }
    }
}
