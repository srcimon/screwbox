package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.graphics.Sprite;

public class DynamicSpriteComponent implements Component {

    public Vector velocity = Vector.y(1);
    public Sprite standingFront;
    public Sprite standingRight;
    public Sprite standingLeft;
    public Sprite standingBack;
}
