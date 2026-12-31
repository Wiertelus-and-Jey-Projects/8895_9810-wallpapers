package org.wiertelusjey.wallpapers.s8.theme.blue;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.s8.theme.Theme;
import org.wiertelusjey.wallpapers.s8.theme.ThemeInterface;

public class ThemeBlue extends Theme implements ThemeInterface {
    public ThemeBlue(Context context) {
        super(context);
    }

    @Override
    public TangramSystem getTangramSystem() {
        return new TangramBlueSystem(this.context);
    }

    @Override
    public SmokeSystem getSmokeSystem() {
        return new SmokeBlueSystem(this.context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem() {
        return new BackgroundBlueSystem(this.context);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem() {
        return new ParticleBlueSystem(this.context);
    }
}
