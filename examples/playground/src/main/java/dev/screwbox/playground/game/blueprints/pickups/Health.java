package dev.screwbox.playground.game.blueprints.pickups;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.importing.Blueprint;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Sprite;
import dev.screwbox.tiled.GameObject;
import dev.screwbox.tiled.Tileset;

public class Health implements Blueprint<GameObject> {

    private static final Asset<Sprite> SPRITE = Tileset.spriteAssetFromJson("tilesets/pickups.json", "health");

    @Override
    public Entity assembleFrom(GameObject source) {
        return new Entity(source.id()).name("health-pickup")
            .bounds(Bounds.atPosition(source.position(), 16, 16))
            .add(new RenderComponent(SPRITE, source.layer().order()));
    }
}
