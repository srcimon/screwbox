package dev.screwbox.playground.game.setup;

import dev.screwbox.core.Duration;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.tiled.Map;

import java.util.List;

public record GameConfig(List<TeamConfig> teams, Duration respawnTime, Asset<Map> mapAsset) {

    public record PlayerConfig(Integer humanPlayerId, boolean isDefensive, String name) {

    }

    public record TeamConfig(String name, Color color, List<PlayerConfig> players) {
    }

    public Map map() {
        return mapAsset.get();
    }
}
