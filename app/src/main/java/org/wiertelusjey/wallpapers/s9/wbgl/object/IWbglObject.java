package org.wiertelusjey.wallpapers.s9.wbgl.object;

import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglWorld;

public interface IWbglObject {
    void clear();

    void drawElements(WbglWorld wbglWorld);

    WbglShader getShader();
}
