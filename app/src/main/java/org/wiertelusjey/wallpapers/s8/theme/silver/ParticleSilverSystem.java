package org.wiertelusjey.wallpapers.s8.theme.silver;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;

public class ParticleSilverSystem extends GalaxyParticleSystem {
    public ParticleSilverSystem(Context context) {
        super(context);
        this.isRight = false;
    }

    @Override
    public void draw(float[] viewProjectionMatrix, float[] viewMatrix, float[] projectionMatrix) {
        super.draw(viewProjectionMatrix, viewMatrix, projectionMatrix);
    }
}
