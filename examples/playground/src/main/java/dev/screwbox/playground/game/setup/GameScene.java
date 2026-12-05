package dev.screwbox.playground.game.setup;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.environment.core.LogFpsSystem;
import dev.screwbox.core.graphics.smoke.SmokeOptions;
import dev.screwbox.core.scenes.Scene;
import dev.screwbox.playground.design.InGameNotificationDesign;
import dev.screwbox.playground.game.map.MapConfig;
import dev.screwbox.playground.game.setup.blueprints.*;
import dev.screwbox.tiled.GameObject;
import dev.screwbox.tiled.Layer;
import dev.screwbox.tiled.Map;
import dev.screwbox.tiled.Tile;

import static dev.screwbox.core.environment.Order.PRESENTATION_WORLD;
import static dev.screwbox.core.environment.importing.ImportCondition.allOf;
import static dev.screwbox.core.environment.importing.ImportCondition.index;
import static dev.screwbox.core.environment.importing.ImportOptions.indexedSources;
import static dev.screwbox.core.environment.importing.ImportOptions.source;
import static dev.screwbox.playground.game.setup.SyntheticProperties.hasSyntheticProperties;

public class GameScene implements Scene {

    private final GameConfig gameConfig;
    private Map map;

    public GameScene(GameConfig gameConfig) {
        this.gameConfig = gameConfig;
    }

    @Override
    public void populate(Environment environment) {
        map = Map.fromJson(gameConfig.map());

        environment
            .enableAllFeatures()
            .addSystem(new LogFpsSystem())
            .addSystemsFromPackage("dev.screwbox.playground.game")

            .importSource(source(map)
                .make(new MapConfig())
                .makeComplex(new Teams(gameConfig)));

        SyntheticProperties.enrichMapPropertiesWithTeamInfos(environment, map);

        environment
            .importSource(indexedSources(map.tiles(), Tile::type)
                .assign("floor", new Floor())
                .assign("wall-base", new WallBase())
                .assign("wall-mid", new WallMid())
                .assign("wall-top", new WallTop())
                .assign("wall-top-edge", new WallTopEdge())
                .assign("wall-top-edge", new WallTopEdgeBase())
                .assign("decor", new Decor())
            )
            .importSource(indexedSources(map.objects(), GameObject::name)
                .assign(allOf(index("respawn-area"), hasSyntheticProperties()), new RespawnArea())
                .assign(allOf(index("defense-spot"), hasSyntheticProperties()), new DefenseSpot())
                .assign(allOf(index("flag"), hasSyntheticProperties()), new Flag())
                .assign(allOf(index("flag"), hasSyntheticProperties()), new CaptureZone())
                .assign("light", new Light())
                .assign(index("pickup"), new Pickup())
            );
    }

    @Override
    public void onEnter(Engine engine) {
        engine.graphics().camera().setZoom(4);
        engine.graphics().light().setAmbientLight(Percent.of(0.2));
        engine.audio().configuration().setSoundRange(128);
        engine.loop().unlockFps();
        engine.ui()
            .setNotificationSound(null)
            .setNotificationTimeout(Duration.ofSeconds(3))
            .setNotificationDesign(new InGameNotificationDesign(gameConfig.teams()));//TODO move map as asset into gameconfig

        engine.graphics().configuration()
            .setIndirectLightIntensity(Percent.quarter())
            .setMaxLightBounces(1)
            .setIndirectLightRaySpacing(4)
            .setLightmapBlur(4)
            .setLightQuality(Percent.quarter())
            .setLightBounceLengthLoss(Percent.of(0.8))
            .setIndirectLightDiameter(6)
            .setSmokeCellSize(3)
            .setSmokeBlur(3)
            .setSmokeScale(4);

        final var objectLayerOrder = map.layerWithName("smoke")
            .map(Layer::order)
            .orElse(0);

        engine.graphics().smoke().setOptions(SmokeOptions.slowFade()
            .opacity(Percent.of(0.75))
            .drawOrder(PRESENTATION_WORLD.mixinDrawOrder(objectLayerOrder)));
    }
}
