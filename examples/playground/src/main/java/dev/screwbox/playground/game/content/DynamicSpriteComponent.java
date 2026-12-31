package dev.screwbox.playground.game.content;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Component;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.tiled.Tileset;

//TODO directly store Tileset here?
public class DynamicSpriteComponent implements Component {

    public Vector velocity;

    public Tileset tileset;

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
    public Sprite walkingFront;
    public Sprite walkingLeftFront;
    public Sprite walkingRightFront;
    public Sprite walkingBack;
    public Sprite walkingLeftBack;
    public Sprite walkingRightBack;
}
