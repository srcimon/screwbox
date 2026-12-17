package dev.screwbox.playground.game.controls;

import dev.screwbox.core.keyboard.DefaultKey;
import dev.screwbox.core.keyboard.Key;

public enum PlayerTwoControlSet {

    @DefaultKey(Key.ARROW_LEFT)
    LEFT,

    @DefaultKey(Key.ARROW_RIGHT)
    RIGHT,

    @DefaultKey(Key.ARROW_UP)
    UP,

    @DefaultKey(Key.ARROW_DOWN)
    DOWN,

    ATTACK,
}
