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

        final var teamNames = NameGenerator.creativityLevel(2)
            .learnSpaceNames();

        final var playerNames = NameGenerator.creativityLevel(1)
            .learnSpaceNames()
            .learnBritishModernNames();

        GameConfig gameConfig = new GameConfig(List.of(
            new GameConfig.TeamConfig("Team-" + teamNames.nextName(4, 8), Color.BLUE, List.of(
                new GameConfig.PlayerConfig(0, false, playerNames.nextName()),
                new GameConfig.PlayerConfig(null, false, playerNames.nextName()),
                new GameConfig.PlayerConfig(null, true, playerNames.nextName()),
                new GameConfig.PlayerConfig(null, true, playerNames.nextName())
            )),
            new GameConfig.TeamConfig("Team-" + teamNames.nextName(4, 8), Color.RED, List.of(
                new GameConfig.PlayerConfig(null, false, playerNames.nextName()),
                new GameConfig.PlayerConfig(null, false, playerNames.nextName()),
                new GameConfig.PlayerConfig(null, true, playerNames.nextName()),
                new GameConfig.PlayerConfig(null, true, playerNames.nextName())
            ))),
            Duration.ofSeconds(2), Asset.asset(() -> Map.fromJson("maps/ctf_turbine.json")));

        screwBox.scenes()
            .add(new GameScene(gameConfig))
            .switchTo(GameScene.class, SceneTransitions.BLEND_IN);

        screwBox.start();
    }

}