package dev.screwbox.playground.game.teams.combat;

import dev.screwbox.core.Percent;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.audio.Sound;
import dev.screwbox.core.environment.Component;

public class ShotComponent implements Component {

    public int teamId;
    public Percent damage = Percent.of(0.1);
    public Asset<Sound> dissolveSound;
}
