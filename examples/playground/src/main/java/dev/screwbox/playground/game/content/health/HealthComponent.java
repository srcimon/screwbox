package dev.screwbox.playground.game.content.health;

import dev.screwbox.core.Percent;
import dev.screwbox.core.Time;
import dev.screwbox.core.environment.Component;

public class HealthComponent implements Component {

    public Percent health = Percent.max();
    public Time lastHit = Time.unset();
    public DamageType damageType;
}
