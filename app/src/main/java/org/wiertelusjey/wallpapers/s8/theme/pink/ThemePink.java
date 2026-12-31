package org.wiertelusjey.wallpapers.s8.theme.pink;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.s8.theme.Theme;
import org.wiertelusjey.wallpapers.s8.theme.ThemeInterface;

public class ThemePink extends Theme implements ThemeInterface {
    public ThemePink(Context context) {
        super(context);
    }

    @Override
    public TangramSystem getTangramSystem() {
        return new TangramPinkSystem(this.context);
    }

    @Override
    public SmokeSystem getSmokeSystem() {
        return new SmokePinkSystem(this.context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem() {
        return new BackgroundPinkSystem(this.context);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem() {
        return new ParticlePinkSystem(this.context);
    }
}
