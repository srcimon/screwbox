package dev.screwbox.playground.game.teams.health;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.Order;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.core.graphics.options.TextureLineDrawOptions;
import dev.screwbox.playground.game.teams.HumanComponent;
import dev.screwbox.tiled.Tileset;

import static dev.screwbox.core.assets.Asset.asset;

@ExecutionOrder(Order.DEBUG_OVERLAY)
public class HudSystem implements EntitySystem {

    private static final Archetype HUMANS = Archetype.of(HumanComponent.class, HealthComponent.class);

    private static final Asset<Tileset> TILESET = asset(() -> Tileset.fromJson("tilesets/hud.json"));
    private static final Asset<Sprite> HEALTH_START = asset(() -> TILESET.get().findByName("health-start"));
    private static final Asset<Sprite> HEALTH_CENTER = asset(() -> TILESET.get().findByName("health-center"));
    private static final Asset<Sprite> HEALTH_END = asset(() -> TILESET.get().findByName("health-end"));
    private static final Asset<Sprite> HEALTH_BAR = asset(() -> TILESET.get().findByName("health-bar"));

    @Override
    public void update(Engine engine) {
        for (final var human : engine.environment().fetchAll(HUMANS)) {
            var viewportId = human.get(HumanComponent.class).viewportId;
            engine.graphics().viewport(viewportId).ifPresent(viewport -> {
                Offset healthBarOrigin = viewport.canvas().bounds().bottomLeft().add(0, -64);
                viewport.canvas().drawSprite(HEALTH_START, healthBarOrigin, SpriteDrawOptions.scaled(4));
                viewport.canvas().drawSprite(HEALTH_CENTER, healthBarOrigin.add(64, 0), SpriteDrawOptions.scaled(4));
                viewport.canvas().drawSprite(HEALTH_END, healthBarOrigin.add(128, 0), SpriteDrawOptions.scaled(4));
                Percent health = human.get(HealthComponent.class).health;
                viewport.canvas().drawLine(healthBarOrigin.add(24, 32), healthBarOrigin.add(health.rangeValue(24, 176), 32), HEALTH_BAR, TextureLineDrawOptions.scaled(4));
            });
        }
    }
}
