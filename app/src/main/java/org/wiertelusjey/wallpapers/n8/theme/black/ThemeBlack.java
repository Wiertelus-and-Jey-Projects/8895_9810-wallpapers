package org.wiertelusjey.wallpapers.n8.theme.black;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.n8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.n8.theme.Theme;
import org.wiertelusjey.wallpapers.n8.theme.ThemeInterface;

public class ThemeBlack extends Theme implements ThemeInterface {
    public ThemeBlack(Context context) {
        super(context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem(GalaxyRenderer galaxyRenderer) {
        return new BackgroundBlackSystem(this.context, galaxyRenderer);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem(GalaxyRenderer galaxyRenderer) {
        return new ParticleBlackSystem(this.context, galaxyRenderer);
    }

    @Override
    public SmokeSystem getSmokeSystem(GalaxyRenderer galaxyRenderer) {
        return new SmokeBlackSystem(this.context, galaxyRenderer);
    }

    @Override
    public TangramSystem getTangramSystem(GalaxyRenderer galaxyRenderer) {
        return new TangramBlackSystem(this.context, galaxyRenderer);
    }
}
