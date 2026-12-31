package org.wiertelusjey.wallpapers.n8.theme.gold;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.n8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.n8.theme.Theme;
import org.wiertelusjey.wallpapers.n8.theme.ThemeInterface;

public class ThemeGold extends Theme implements ThemeInterface {
    public ThemeGold(Context context) {
        super(context);
    }

    @Override
    public BackgroundSystem getHomeBackgroundSystem(GalaxyRenderer galaxyRenderer) {
        return new BackgroundGoldSystem(this.context, galaxyRenderer);
    }

    @Override
    public GalaxyParticleSystem getParticleSystem(GalaxyRenderer galaxyRenderer) {
        return new ParticleGoldSystem(this.context, galaxyRenderer);
    }

    @Override
    public SmokeSystem getSmokeSystem(GalaxyRenderer galaxyRenderer) {
        return new SmokeGoldSystem(this.context, galaxyRenderer);
    }

    @Override
    public TangramSystem getTangramSystem(GalaxyRenderer galaxyRenderer) {
        return new TangramGoldSystem(this.context, galaxyRenderer);
    }
}
