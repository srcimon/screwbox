package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.graphics.Sprite;

public class DynamicSpriteComponent implements Component {

    public Vector velocity = Vector.y(1);
    public Sprite standingFront;
    public Sprite standingLeftFront;
    public Sprite standingRightFront;
    public Sprite standingLeft;
    public Sprite standingRight;
    public Sprite standingBack;
    public Sprite standingLeftBack;
    public Sprite standingRightBack;
    public Sprite walkingRight;
    public Sprite walkingLeft;
}
