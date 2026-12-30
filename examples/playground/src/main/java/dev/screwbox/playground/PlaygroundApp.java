package dev.screwbox.playground;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.ScrewBox;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.NameGenerator;
import dev.screwbox.core.utils.Resources;
import dev.screwbox.playground.design.SceneTransitions;
import dev.screwbox.playground.game.GameConfig;
import dev.screwbox.playground.game.GameScene;
import dev.screwbox.tiled.Map;

import java.util.List;
import java.util.stream.IntStream;

public class PlaygroundApp {

    //TODO get inspiration at https://www.youtube.com/watch?v=8DfiTCvncQY
    public static void main(String[] args) {
        Engine screwBox = ScrewBox.createEngine("Playground");

        screwBox.assets()
            .enableLogging()
            .prepareEngineAssetsAsync()
            .prepareClassPackage(PlaygroundApp.class);

        final var names = NameGenerator.spacePreset(3);
        IntStream.range(0, 10).forEach(i -> System.out.println(names.nextName()));
        GameConfig gameConfig = new GameConfig(List.of(
            new GameConfig.TeamConfig("Team-" + names.nextName(4, 8), Color.BLUE, List.of(
                new GameConfig.PlayerConfig(0, false, names.nextName()),
                new GameConfig.PlayerConfig(null, false, names.nextName()),
                new GameConfig.PlayerConfig(null, true, names.nextName()),
                new GameConfig.PlayerConfig(null, true, names.nextName())
            )),
            new GameConfig.TeamConfig("Team-" + names.nextName(4, 8), Color.RED, List.of(
                new GameConfig.PlayerConfig(null, false, names.nextName()),
                new GameConfig.PlayerConfig(null, false, names.nextName()),
                new GameConfig.PlayerConfig(null, true, names.nextName()),
                new GameConfig.PlayerConfig(null, true, names.nextName())
            ))),
            Duration.ofSeconds(2), Asset.asset(() -> Map.fromJson("maps/ctf_turbine.json")));

        screwBox.scenes()
            .add(new GameScene(gameConfig))
            .switchTo(GameScene.class, SceneTransitions.BLEND_IN);

        screwBox.start();
    }

}