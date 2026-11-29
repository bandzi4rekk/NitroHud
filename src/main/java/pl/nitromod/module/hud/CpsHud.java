package pl.nitromod.module.hud;

import pl.nitromod.module.HudModule;
import pl.nitromod.util.ClickTracker;

import java.util.List;

public class CpsHud extends HudModule {
    public CpsHud() { super("CPS HUD", "Clicks per second", 4, 36, true); }

    @Override
    protected List<String> lines() {
        return List.of("CPS: " + ClickTracker.leftCps() + " | " + ClickTracker.rightCps());
    }
}
