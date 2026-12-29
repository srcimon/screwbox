package dev.screwbox.playground.game.content.hud;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.assets.FontBundle;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Offset;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.core.graphics.Viewport;
import dev.screwbox.core.graphics.options.SpriteDrawOptions;
import dev.screwbox.core.graphics.options.TextDrawOptions;
import dev.screwbox.core.utils.Cache;
import dev.screwbox.playground.game.content.PlayerComponent;
import dev.screwbox.playground.game.content.TeamInfoComponent;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;
import dev.screwbox.playground.game.content.humans.HumanComponent;
import dev.screwbox.tiled.Tileset;

import java.util.function.Supplier;

import static dev.screwbox.core.assets.Asset.asset;
import static dev.screwbox.core.environment.Order.PRESENTATION_UI;

@ExecutionOrder(PRESENTATION_UI)
public class HudSystem implements EntitySystem {

    private static final int HUD_SCALE = 3;
    private static final int SPACING = 8;
    private static final int TILE_SIZE = 16 * HUD_SCALE;

    private static final Archetype HUMANS = Archetype.of(HumanComponent.class, HealthComponent.class, WeaponComponent.class);
    private static final Cache<String, Sprite> COLORIZED_HUD_ELEMENTS = new Cache<>();

    private static final Asset<Tileset> TILESET = asset(() -> Tileset.fromJson("tilesets/hud.json"));
    private static final Asset<Sprite> HEALTH = asset(() -> TILESET.get().findByName("health"));
    private static final Asset<Sprite> HANDGUN_RELOAD = asset(() -> TILESET.get().findByName("handgun-reload"));
    private static final Asset<Sprite> HANDGUN_AMMO = asset(() -> TILESET.get().findByName("handgun-ammo"));
    private static final Asset<Sprite> HANDGUN_EMPTY = asset(() -> TILESET.get().findByName("handgun-empty"));
    private static final Asset<Sprite> HANDGUN_NOT_FOUND = asset(() -> TILESET.get().findByName("handgun-not-found"));

    //TODO colorize whole tilset
    @Override
    public void update(Engine engine) {
        for (final var human : engine.environment().fetchAll(HUMANS)) {
            var viewportId = human.get(HumanComponent.class).viewportId;
            WeaponComponent weapon = human.get(WeaponComponent.class);
            var reload = weapon.isLoaded ? Percent.max() : weapon.reloadScheduler.progress(engine.loop().time());
            var ammo = Percent.of(weapon.ammo / (double)weapon.maxAmmo);
            final var teamColor = engine.environment().fetchById(human.get(PlayerComponent.class).teamId).get(TeamInfoComponent.class).color;
            engine.graphics().viewport(viewportId).map(Viewport::canvas).ifPresent(canvas -> {
                TextDrawOptions options = TextDrawOptions.font(FontBundle.BOLDZILLA).scale(3).alignRight();
                var height = options.sizeOf("A").height();
                Offset barOffset = Offset.at(canvas.width() - TILE_SIZE - SPACING, SPACING);
                Percent health = human.get(HealthComponent.class).health;
                canvas.drawSprite(new Sprite(HEALTH.get().frame(health)), barOffset, SpriteDrawOptions.scaled(HUD_SCALE));
//                canvas.drawText(barOffset.addY(SPACING+ SPACING), (int)(health.value()*100) + "", options);
//TODO make weapon empty when no ammo / no ammo symbol

                canvas.drawSprite(new Sprite(HANDGUN_RELOAD.get().frame(reload)), barOffset.addY(TILE_SIZE), SpriteDrawOptions.scaled(HUD_SCALE));//TODO reuse options
                canvas.drawSprite(ammo.isZero() ? HANDGUN_EMPTY.get() : new Sprite(HANDGUN_AMMO.get().frame(ammo)), barOffset.addY(TILE_SIZE), SpriteDrawOptions.scaled(HUD_SCALE));
                canvas.drawSprite(HANDGUN_NOT_FOUND, barOffset.addY(TILE_SIZE*2), SpriteDrawOptions.scaled(HUD_SCALE));
//                canvas.drawSprite(colorize(EMPTY, teamColor, "empty"), barOffset.addX(TILE_SIZE), SpriteDrawOptions.scaled(HUD_SCALE));
//                canvas.drawLine(barOffset.add(TILE_SIZE * 2, TILE_SIZE / 2), barOffset.add(canvas.width() - TILE_SIZE, TILE_SIZE / 2), colorize(FILLER, teamColor, "filler"), TextureLineDrawOptions.scaled(HUD_SCALE));
            });
        }
    }

    private Sprite colorize(Supplier<Sprite> sprite, Color color, String name) {
        return COLORIZED_HUD_ELEMENTS.getOrElse(name + color.rgb(), () -> sprite.get().replaceColor(Color.MAGENTA, color.opacity(0.4)).replaceColor(Color.YELLOW, color.opacity(0.15)));
    }
}
