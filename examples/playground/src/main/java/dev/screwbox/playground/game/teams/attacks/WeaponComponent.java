package dev.screwbox.playground.game.teams.attacks;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.utils.Scheduler;

public class WeaponComponent implements Component {

    public boolean isReady = true;
    public Scheduler reloadScheduler = Scheduler.ofMillis(500);
    public int amuniation = 999999;//TODO Use
}
