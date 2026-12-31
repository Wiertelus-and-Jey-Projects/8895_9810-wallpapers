package org.wiertelusjey.wallpapers.s8.theme.black;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.s8.theme.Theme;
import org.wiertelusjey.wallpapers.s8.theme.ThemeInterface;

public class ThemeBlack extends Theme implements ThemeInterface {
    public ThemeBlack(Context context) {
        super(context);
    }

    @Override
    public TangramSystem getTangramSystem() {
        return new TangramBlackSystem(this.context);
    }

    @Override
    public SmokeSystem getSmokeSystem() {
        return new SmokeBlackSystem(this.context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem() {
        return new BackgroundBlackSystem(this.context);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem() {
        return new ParticleBlackSystem(this.context);
    }
}
