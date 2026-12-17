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
import dev.screwbox.playground.game.teams.ai.AttackComponent;
import dev.screwbox.tiled.Tileset;

import static dev.screwbox.core.assets.Asset.asset;

@ExecutionOrder(Order.DEBUG_OVERLAY)
public class HudSystem implements EntitySystem {

    private static final Archetype HUMANS = Archetype.of(HumanComponent.class, HealthComponent.class, AttackComponent.class);

    private static final Asset<Tileset> TILESET = asset(() -> Tileset.fromJson("tilesets/hud.json"));
    private static final Asset<Sprite> BARS_LEFT = asset(() -> TILESET.get().findByName("bars-left"));
    private static final Asset<Sprite> BARS_CENTER = asset(() -> TILESET.get().findByName("bars-center"));
    private static final Asset<Sprite> BARS_RIGHT = asset(() -> TILESET.get().findByName("bars-right"));
    private static final Asset<Sprite> HEALTH_BAR = asset(() -> TILESET.get().findByName("health-bar"));
    private static final Asset<Sprite> RELOAD_BAR = asset(() -> TILESET.get().findByName("reload-bar"));

    @Override
    public void update(Engine engine) {
        for (final var human : engine.environment().fetchAll(HUMANS)) {
            var viewportId = human.get(HumanComponent.class).viewportId;
            var reloadProgress = human.get(AttackComponent.class).scheduler.progress(engine.loop().time());
            engine.graphics().viewport(viewportId).ifPresent(viewport -> {
                Offset healthBarOrigin = viewport.canvas().bounds().bottomLeft().add(0, -64);
                viewport.canvas().drawSprite(BARS_LEFT, healthBarOrigin, SpriteDrawOptions.scaled(4));
                viewport.canvas().drawSprite(BARS_CENTER, healthBarOrigin.add(64, 0), SpriteDrawOptions.scaled(4));
                viewport.canvas().drawSprite(BARS_RIGHT, healthBarOrigin.add(128, 0), SpriteDrawOptions.scaled(4));
                Percent health = human.get(HealthComponent.class).health;
                viewport.canvas().drawLine(healthBarOrigin.add(24, 20), healthBarOrigin.add(health.rangeValue(24, 176), 20), HEALTH_BAR, TextureLineDrawOptions.scaled(4));
                viewport.canvas().drawLine(healthBarOrigin.add(24, 52), healthBarOrigin.add(reloadProgress.rangeValue(24, 160), 52), RELOAD_BAR, TextureLineDrawOptions.scaled(4));
            });
        }
    }
}
