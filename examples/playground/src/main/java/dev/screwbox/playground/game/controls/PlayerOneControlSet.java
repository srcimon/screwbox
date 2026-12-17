package dev.screwbox.playground.game.controls;

import dev.screwbox.core.keyboard.DefaultKey;
import dev.screwbox.core.keyboard.Key;

public enum PlayerOneControlSet {

    @DefaultKey(Key.A)
    LEFT,

    @DefaultKey(Key.D)
    RIGHT,

    @DefaultKey(Key.W)
    UP,

    @DefaultKey(Key.S)
    DOWN,

    ATTACK,
}
