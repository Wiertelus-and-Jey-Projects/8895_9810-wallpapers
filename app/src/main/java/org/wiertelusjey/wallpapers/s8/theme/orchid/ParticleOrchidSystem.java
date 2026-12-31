package org.wiertelusjey.wallpapers.s8.theme.orchid;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;

public class ParticleOrchidSystem extends GalaxyParticleSystem {
    public ParticleOrchidSystem(Context context) {
        super(context);
        this.isRight = false;
    }

    @Override
    public void draw(float[] viewProjectionMatrix, float[] viewMatrix, float[] projectionMatrix) {
        super.draw(viewProjectionMatrix, viewMatrix, projectionMatrix);
    }
}
