package dev.screwbox.playground.game.content.humans.controls;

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

    @DefaultKey(Key.J)
    ATTACK_LEFT,

    @DefaultKey(Key.L)
    ATTACK_RIGHT,

    @DefaultKey(Key.I)
    ATTACK_UP,

    @DefaultKey(Key.K)
    ATTACK_DOWN
}
