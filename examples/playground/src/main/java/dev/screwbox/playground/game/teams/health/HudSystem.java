package dev.screwbox.playground.game.teams.health;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.Order;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.core.graphics.options.TextureLineDrawOptions;
import dev.screwbox.core.utils.Cache;
import dev.screwbox.playground.game.teams.HumanComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.TeamInfoComponent;
import dev.screwbox.playground.game.teams.ai.AttackComponent;
import dev.screwbox.tiled.Tileset;

import java.util.function.Supplier;

import static dev.screwbox.core.assets.Asset.asset;

@ExecutionOrder(Order.DEBUG_OVERLAY)
public class HudSystem implements EntitySystem {

    private static final Archetype HUMANS = Archetype.of(HumanComponent.class, HealthComponent.class, AttackComponent.class);

    private static final Asset<Tileset> TILESET = asset(() -> Tileset.fromJson("tilesets/hud.json"));
    //    private static final Asset<Sprite> BARS_LEFT = asset(() -> TILESET.get().findByName("bars-left"));
//    private static final Asset<Sprite> BARS_CENTER = asset(() -> TILESET.get().findByName("bars-center"));
//    private static final Asset<Sprite> BARS_RIGHT = asset(() -> TILESET.get().findByName("bars-right"));
    private static final Asset<Sprite> HEALTH = asset(() -> TILESET.get().findByName("health"));
    private static final Asset<Sprite> HEALTHBAR = asset(() -> TILESET.get().findByName("healthbar"));
    private static final Asset<Sprite> RELOAD = asset(() -> TILESET.get().findByName("reload"));
    private static final Asset<Sprite> RELOADBAR = asset(() -> TILESET.get().findByName("reloadbar"));
    private static final Asset<Sprite> EMPTY = asset(() -> TILESET.get().findByName("empty"));
    private static final Asset<Sprite> FILLER = asset(() -> TILESET.get().findByName("filler"));
//    private static final Asset<Sprite> HEALTH_LOW = asset(() -> TILESET.get().findByName("health-low"));
//    private static final Asset<Sprite> RELOAD = asset(() -> TILESET.get().findByName("reload"));
//    private static final Asset<Sprite> RELOAD_READY = asset(() -> TILESET.get().findByName("reload-ready"));

    @Override
    public void update(Engine engine) {
        for (final var human : engine.environment().fetchAll(HUMANS)) {
            var viewportId = human.get(HumanComponent.class).viewportId;
            var reload = human.get(AttackComponent.class).scheduler.progress(engine.loop().time());
            final var teamColor = engine.environment().fetchById(human.get(PlayerComponent.class).teamId).get(TeamInfoComponent.class).color;
            engine.graphics().viewport(viewportId).ifPresent(viewport -> {
                Offset barOffset = viewport.canvas().bounds().bottomLeft().add(0, -48);
                viewport.canvas().drawSprite(colorize(HEALTH, teamColor, "health"), barOffset, SpriteDrawOptions.scaled(3));
                Percent health = human.get(HealthComponent.class).health;
                viewport.canvas().drawSprite(new Sprite(HEALTHBAR.get().frame(health)), barOffset, SpriteDrawOptions.scaled(3));
                viewport.canvas().drawSprite(colorize(RELOAD, teamColor, "reload"), barOffset.addX(48), SpriteDrawOptions.scaled(3));
                viewport.canvas().drawSprite(new Sprite(RELOADBAR.get().frame(reload)), barOffset.addX(48), SpriteDrawOptions.scaled(3));
                viewport.canvas().drawSprite(colorize(EMPTY, teamColor, "empty"), barOffset.addX(96), SpriteDrawOptions.scaled(3));
                viewport.canvas().drawLine(barOffset.add(144, 24), barOffset.add(viewport.canvas().width(), 24), colorize(FILLER, teamColor, "filler"), TextureLineDrawOptions.scaled(3));
//                viewport.canvas().drawSprite(BARS_CENTER, barOffset.add(48, 0), SpriteDrawOptions.scaled(3));
//                viewport.canvas().drawSprite(BARS_RIGHT, barOffset.add(96, 0), SpriteDrawOptions.scaled(3));
//                viewport.canvas().drawLine(barOffset.add(12, 12), barOffset.add(health.rangeValue(13, 135), 12), health.value() < 0.25 ? HEALTH_LOW : HEALTH, TextureLineDrawOptions.scaled(3));
//                viewport.canvas().drawLine(barOffset.add(12, 39), barOffset.add(reloadProgress.rangeValue(24, 120), 39), reloadProgress.isMax() ? RELOAD_READY : RELOAD, TextureLineDrawOptions.scaled(3));
            });
        }
    }

    private static final Cache<String, Sprite> ELEMENTS = new Cache<>();

    private Sprite colorize(Supplier<Sprite> sprite, Color color, String name) {
        return ELEMENTS.getOrElse(name + color.rgb(), () -> sprite.get().replaceColor(Color.MAGENTA, color.opacity(0.5)).replaceColor(Color.YELLOW, color.opacity(0.25)));
    }
}
