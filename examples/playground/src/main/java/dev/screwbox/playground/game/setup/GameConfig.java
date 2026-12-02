package dev.screwbox.playground.game.setup;

import dev.screwbox.core.Duration;
import dev.screwbox.core.graphics.Color;

import java.util.List;

public record GameConfig(List<TeamConfig> teams, Duration respawnTime, String map) {

    public record PlayerConfig(Integer humanPlayerId, boolean isDefensive, String name) {

    }

    public record TeamConfig(String name, Color color, List<PlayerConfig> players) {
    }
}
