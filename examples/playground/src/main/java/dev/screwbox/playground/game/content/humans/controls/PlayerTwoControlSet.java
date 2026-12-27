package dev.screwbox.playground.game.content.humans.controls;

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

    @DefaultKey(Key.NUMPAD_4)
    ATTACK_LEFT,

    @DefaultKey(Key.NUMPAD_6)
    ATTACK_RIGHT,

    @DefaultKey(Key.NUMPAD_8)
    ATTACK_UP,

    @DefaultKey(Key.NUMPAD_5)
    ATTACK_DOWN
}
