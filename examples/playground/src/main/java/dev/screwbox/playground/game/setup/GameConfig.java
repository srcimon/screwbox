package dev.screwbox.playground.game.setup;

import dev.screwbox.core.Duration;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.environment.ai.Objective;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.utils.ListUtil;
import dev.screwbox.core.utils.Validate;
import dev.screwbox.tiled.Map;

import java.util.List;
import java.util.Objects;

import static java.util.Objects.nonNull;

public record GameConfig(List<TeamConfig> teams, Duration respawnTime, Asset<Map> mapAsset) {

    public GameConfig {
        var humanIds = humanPlayerIds();
        Validate.isFalse(ListUtil.containsDuplicates(humanIds), "duplicate human player ids present: " + humanIds);
    }

    public List<Integer> humanPlayerIds() {

        return ListUtil.emptyWHenNull(teams).stream()
            .flatMap(team -> team.players().stream())
            .map(PlayerConfig::humanPlayerId)
            .filter(Objects::nonNull)
            .toList();
    }

    public int humanPlayerCount() {
        return humanPlayerIds().size();
    }

    public record PlayerConfig(Integer humanPlayerId, boolean isDefensive, String name) {

        public PlayerConfig {
            if (nonNull(humanPlayerId)) {
                Validate.range(humanPlayerId, 0, 1, "only player id 0 and 1 are currently supported");
            }
        }
    }

    public record TeamConfig(String name, Color color, List<PlayerConfig> players) {
    }

    public Map map() {
        return mapAsset.get();
    }
}
