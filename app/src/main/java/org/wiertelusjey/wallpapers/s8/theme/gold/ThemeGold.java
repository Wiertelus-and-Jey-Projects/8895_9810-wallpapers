package org.wiertelusjey.wallpapers.s8.theme.gold;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.s8.theme.Theme;
import org.wiertelusjey.wallpapers.s8.theme.ThemeInterface;

public class ThemeGold extends Theme implements ThemeInterface {
    public ThemeGold(Context context) {
        super(context);
    }

    @Override
    public TangramSystem getTangramSystem() {
        return new TangramGoldSystem(this.context);
    }

    @Override
    public SmokeSystem getSmokeSystem() {
        return new SmokeGoldSystem(this.context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem() {
        return new BackgroundGoldSystem(this.context);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem() {
        return new ParticleGoldSystem(this.context);
    }
}
