package dev.screwbox.playground.game.attacks;

import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Component;

public class ShotComponent implements Component {

    public int teamId;
    public Percent damage = Percent.of(0.1);
}
