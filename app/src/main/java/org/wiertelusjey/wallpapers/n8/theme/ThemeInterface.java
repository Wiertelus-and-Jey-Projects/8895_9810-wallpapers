package org.wiertelusjey.wallpapers.n8.theme;

import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.n8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;

public interface ThemeInterface {
    BackgroundSystem getHomeBackgroundSystem(GalaxyRenderer galaxyRenderer);

    GalaxyParticleSystem getParticleSystem(GalaxyRenderer galaxyRenderer);

    SmokeSystem getSmokeSystem(GalaxyRenderer galaxyRenderer);

    TangramSystem getTangramSystem(GalaxyRenderer galaxyRenderer);
}
