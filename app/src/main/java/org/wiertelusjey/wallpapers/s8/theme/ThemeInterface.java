package org.wiertelusjey.wallpapers.s8.theme;

import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;

public interface ThemeInterface {
    BackgroundSystem getHomeBackgroundSystem();

    GalaxyParticleSystem getParticleSystem();

    SmokeSystem getSmokeSystem();

    TangramSystem getTangramSystem();
}
