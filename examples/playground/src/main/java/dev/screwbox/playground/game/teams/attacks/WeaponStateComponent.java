package dev.screwbox.playground.game.teams.attacks;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.utils.Scheduler;

public class WeaponStateComponent implements Component {

    public double range = 140;
    public Scheduler reloadScheduler = Scheduler.ofMillis(500);//TODO move out of this component
}
