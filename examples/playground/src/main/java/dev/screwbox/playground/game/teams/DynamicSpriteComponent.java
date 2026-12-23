package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Vector;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.graphics.Sprite;

public class DynamicSpriteComponent implements Component {

    public Vector velocity;
    public Sprite standingFront;
    public Sprite standingRight;
}
