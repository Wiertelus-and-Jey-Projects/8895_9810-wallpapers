package org.wiertelusjey.wallpapers.s8.theme.silver;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.s8.theme.Theme;
import org.wiertelusjey.wallpapers.s8.theme.ThemeInterface;

public class ThemeSilver extends Theme implements ThemeInterface {
    public ThemeSilver(Context context) {
        super(context);
    }

    @Override
    public TangramSystem getTangramSystem() {
        return new TangramSilverSystem(this.context);
    }

    @Override
    public SmokeSystem getSmokeSystem() {
        return new SmokeSilverSystem(this.context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem() {
        return new BackgroundSilverSystem(this.context);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem() {
        return new ParticleSilverSystem(this.context);
    }
}
