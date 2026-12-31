package org.wiertelusjey.wallpapers.n8.theme.blue;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.n8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.n8.theme.Theme;
import org.wiertelusjey.wallpapers.n8.theme.ThemeInterface;

public class ThemeBlue extends Theme implements ThemeInterface {
    public ThemeBlue(Context context) {
        super(context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem(GalaxyRenderer galaxyRenderer) {
        return new BackgroundBlueSystem(this.context, galaxyRenderer);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem(GalaxyRenderer galaxyRenderer) {
        return new ParticleBlueSystem(this.context, galaxyRenderer);
    }

    @Override
    public SmokeSystem getSmokeSystem(GalaxyRenderer galaxyRenderer) {
        return new SmokeBlueSystem(this.context, galaxyRenderer);
    }

    @Override
    public TangramSystem getTangramSystem(GalaxyRenderer galaxyRenderer) {
        return new TangramBlueSystem(this.context, galaxyRenderer);
    }
}
