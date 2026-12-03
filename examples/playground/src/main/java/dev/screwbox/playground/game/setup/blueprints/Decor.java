package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.tiled.Tile;

public class Decor implements Blueprint<Tile> {

    @Override
    public Entity assembleFrom(Tile tile) {
        Sprite sprite = tile.layer().properties().tryGetColor("team-color")
            .map(color -> tile.sprite().replaceColor(Color.MAGENTA, color.opacity(0.5)))
            .orElse(tile.sprite());


        return new Entity()
            .bounds(tile.bounds())
            .add(new RenderComponent(sprite, tile.layer().order()));
    }
}
