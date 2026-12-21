package dev.screwbox.playground;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.RenderingApi;
import dev.screwbox.core.ScrewBox;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.playground.design.SceneTransitions;
import dev.screwbox.playground.game.setup.GameConfig;
import dev.screwbox.playground.game.setup.GameScene;
import dev.screwbox.tiled.Map;

import java.util.List;

public class PlaygroundApp {

    //TODO get inspiration at https://www.youtube.com/watch?v=8DfiTCvncQY

    public static void main(String[] args) {
        Engine screwBox = ScrewBox.createEngine("Playground", RenderingApi.OPEN_GL);
        screwBox.assets()
            .enableLogging()
            .prepareEngineAssetsAsync()
            .prepareClassPackage(PlaygroundApp.class);

        GameConfig gameConfig = new GameConfig(List.of(
            new GameConfig.TeamConfig("Blue Team", Color.BLUE, List.of(
                new GameConfig.PlayerConfig(0, false, "Player"),
                new GameConfig.PlayerConfig(null, false, "Bert"),
                new GameConfig.PlayerConfig(null, true, "Ekrem"),
                new GameConfig.PlayerConfig(null, true, "Lisa")
            )),
            new GameConfig.TeamConfig("Red Team", Color.RED, List.of(
                new GameConfig.PlayerConfig(null, false, "Gwendel"),
                new GameConfig.PlayerConfig(null, false, "Jonas"),
                new GameConfig.PlayerConfig(null, true, "Ramone"),
                new GameConfig.PlayerConfig(null, true, "Laurel")
            ))),
            Duration.ofSeconds(2), Asset.asset(() -> Map.fromJson("maps/ctf_turbine.json")));

        screwBox.scenes()
            .add(new GameScene(gameConfig))
            .switchTo(GameScene.class, SceneTransitions.BLEND_IN);

        screwBox.start();
    }

}