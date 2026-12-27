package dev.screwbox.playground.game.setup;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.environment.Environment;
import dev.screwbox.core.environment.core.LogFpsSystem;
import dev.screwbox.core.graphics.Graphics;
import dev.screwbox.core.graphics.SplitScreenOptions;
import dev.screwbox.core.graphics.smoke.Smoke;
import dev.screwbox.core.graphics.smoke.SmokeOptions;
import dev.screwbox.core.scenes.Scene;
import dev.screwbox.playground.design.InGameNotificationDesign;
import dev.screwbox.playground.game.setup.blueprints.MapConfig;
import dev.screwbox.playground.game.setup.blueprints.*;
import dev.screwbox.tiled.GameObject;
import dev.screwbox.tiled.Layer;
import dev.screwbox.tiled.Tile;

import static dev.screwbox.core.environment.Order.PRESENTATION_WORLD;
import static dev.screwbox.core.environment.importing.ImportCondition.allOf;
import static dev.screwbox.core.environment.importing.ImportCondition.index;
import static dev.screwbox.core.environment.importing.ImportOptions.indexedSources;
import static dev.screwbox.core.environment.importing.ImportOptions.source;
import static dev.screwbox.playground.game.setup.SyntheticProperties.hasSyntheticProperties;

public record GameScene(GameConfig gameConfig) implements Scene {

    @Override
    public void onEnter(final Engine engine) {
        engine.graphics().camera().setZoomRestriction(1, 8).setZoom(4);
        engine.graphics().light().setAmbientLight(Percent.of(0.2));
        engine.audio().configuration().setSoundRange(196);

        engine.ui()
            .setNotificationSound(null)
            .setNotificationTimeout(Duration.ofSeconds(3))
            .setNotificationDesign(new InGameNotificationDesign(gameConfig.teams()));

        engine.graphics().configuration()
            .setResolution(1440, 810)
            .setIndirectLightIntensity(Percent.quarter())
            .setMaxLightBounces(1)
            .setIndirectLightRaySpacing(4)
            .setLightmapBlur(4)
            .setLightQuality(Percent.of(0.4))
            .setLightBounceLengthLoss(Percent.of(0.8))
            .setIndirectLightDiameter(6)
            .setSmokeCellSize(3)
            .setSmokeBlur(3)
            .setSmokeScale(4);

        configureSmoke(engine.graphics().smoke());
        configureSplitScreen(engine.graphics());
    }

    @Override
    public void populate(Environment environment) {
        environment
            .enableControls()
            .enableLight()
            .enableNavigation()
            .enablePhysics()
            .enableRendering()
            .enableSmoke()
            .enableAi()
            .enableTweening()
            .addSystem(new LogFpsSystem())
            .addSystemsFromPackage("dev.screwbox.playground.game")

            .importSource(source(gameConfig.map())
                .make(new MapConfig())
                .makeComplex(new Teams(gameConfig)));

        SyntheticProperties.enrichMapPropertiesWithTeamInfos(environment, gameConfig.map());

        environment
            .importSource(indexedSources(gameConfig.map().tiles(), Tile::type)
                .assign("floor", new Floor())
                .assign("wall-base", new WallBase())
                .assign("wall-mid", new WallMid())
                .assign("wall-top", new WallTop())
                .assign("wall-top-edge", new WallTopEdge())
                .assign("wall-top-edge", new WallTopEdgeBase())
                .assign("decor", new Decor())
            )
            .importSource(indexedSources(gameConfig.map().objects(), GameObject::name)
                .assign(allOf(index("respawn-area"), hasSyntheticProperties()), new RespawnArea())
                .assign(allOf(index("defense-spot"), hasSyntheticProperties()), new DefenseSpot())
                .assign(allOf(index("flag"), hasSyntheticProperties()), new Flag())
                .assign(allOf(index("flag"), hasSyntheticProperties()), new CaptureZone())
                .assign("light", new Light())
                .assign(index("pickup"), new Pickup())
            );
    }


    private void configureSmoke(final Smoke smoke) {
        final var smokeOrder = gameConfig.map().layerWithName("smoke")
            .map(Layer::order)
            .orElse(0);

        smoke.setOptions(SmokeOptions.slowFade()
            .opacity(Percent.of(0.85))
            .drawOrder(PRESENTATION_WORLD.mixinDrawOrder(smokeOrder)));
    }

    private void configureSplitScreen(final Graphics graphics) {
        if (gameConfig.humanPlayerCount() > 1) {
            graphics.enableSplitScreenMode(SplitScreenOptions.viewports(gameConfig.humanPlayerIds().size()).padding(0));
        } else {
            graphics.disableSplitScreenMode();
        }
    }
}
