package dev.screwbox.playground;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.ScrewBox;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.keyboard.DefaultControlSet;
import dev.screwbox.core.keyboard.Key;
import dev.screwbox.playground.design.SceneTransitions;
import dev.screwbox.playground.game.setup.GameConfig;
import dev.screwbox.playground.game.setup.GameScene;
import dev.screwbox.tiled.Map;

import java.util.List;

public class PlaygroundApp {

    public static void main(String[] args) {
        Engine screwBox = ScrewBox.createEngine("Playground");

        GameConfig gameConfig = new GameConfig(List.of(
            new GameConfig.TeamConfig("Blue Team", Color.BLUE, List.of(
                new GameConfig.PlayerConfig(0, false, "Player"),
                new GameConfig.PlayerConfig(null, false, "Bert"),
                new GameConfig.PlayerConfig(null, false, "Ernest"),
                new GameConfig.PlayerConfig(null, true, "Jenny"),
                new GameConfig.PlayerConfig(null, true, "Blake"),
                new GameConfig.PlayerConfig(null, true, "Piper")
            )),
            new GameConfig.TeamConfig("Red Team", Color.RED, List.of(
                new GameConfig.PlayerConfig(null, false, "Gwendel"),
                new GameConfig.PlayerConfig(null, false, "Ramone"),
                new GameConfig.PlayerConfig(null, false, "Jerma"),
                new GameConfig.PlayerConfig(null, true, "Jil"),
                new GameConfig.PlayerConfig(null, true, "Egon"),
                new GameConfig.PlayerConfig(null, true, "Helena")
            ))),
            Duration.ofSeconds(2), Asset.asset(() -> Map.fromJson("maps/ctf_turbine.json")));

        screwBox.keyboard()
            .bindAlias(DefaultControlSet.UP, Key.W)
            .bindAlias(DefaultControlSet.DOWN, Key.S)
            .bindAlias(DefaultControlSet.LEFT, Key.A)
            .bindAlias(DefaultControlSet.RIGHT, Key.D);

        screwBox.assets()
            .enableLogging()
            .prepareEngineAssetsAsync();

        screwBox.scenes()
            .add(new GameScene(gameConfig))
            .switchTo(GameScene.class, SceneTransitions.BLEND_IN);

        screwBox.start();
    }

}