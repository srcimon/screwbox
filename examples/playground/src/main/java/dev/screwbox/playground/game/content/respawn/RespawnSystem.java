package dev.screwbox.playground.game.content.respawn;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Engine;
import dev.screwbox.core.Percent;
import dev.screwbox.core.Time;
import dev.screwbox.core.assets.FontBundle;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ExecutionOrder;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.options.TextDrawOptions;
import dev.screwbox.core.utils.ListUtil;
import dev.screwbox.playground.game.content.PlayerComponent;
import dev.screwbox.playground.game.content.TeamInfoComponent;
import dev.screwbox.playground.game.content.combat.WeaponComponent;
import dev.screwbox.playground.game.content.health.HealthComponent;
import dev.screwbox.playground.game.content.humans.HumanComponent;

import java.util.ArrayList;
import java.util.List;

import static dev.screwbox.core.environment.Order.PRESENTATION_UI_BACKGROUND;
import static java.util.Objects.nonNull;

@ExecutionOrder(PRESENTATION_UI_BACKGROUND)
public class RespawnSystem implements EntitySystem {

    private static final Archetype RESPAWN_AREAS = Archetype.ofSpacial(RespawnAreaComponent.class);
    private static final Archetype HEAVENS = Archetype.of(TeamInfoComponent.class);

    @Override
    public void update(Engine engine) {
        final var respawnConfig = engine.environment().fetchSingletonComponent(RespawnConfigComponent.class);

        final var respawnAreas = engine.environment().fetchAll(RESPAWN_AREAS);
        for (final var heavenEntity : engine.environment().fetchAll(HEAVENS)) {
            TeamInfoComponent teamInfo = heavenEntity.get(TeamInfoComponent.class);
            final List<Entity> revivedPlayer = new ArrayList<>();
            for (final var player : teamInfo.deadPlayers) {
                var config = player.get(PlayerComponent.class);
                Time respawnTime = respawnConfig.respawnTimeout.addTo(config.deathTime);
                if (respawnTime.isBefore(engine.loop().time())) {
                    var availableAreas = respawnAreas.stream().filter(area -> area.get(RespawnAreaComponent.class).team == config.teamId).toList();
                    Entity respawnArea = ListUtil.pickRandom(availableAreas);
                    var renderComponent = player.get(RenderComponent.class);
                    renderComponent.options = renderComponent.options.drawOrder(respawnArea.get(RespawnAreaComponent.class).order);
                    player.get(WeaponComponent.class).drawOrder = renderComponent.options.drawOrder() + 1;
                    player.moveTo(respawnArea.bounds().randomPosition());
                    engine.environment().addEntity(player);
                    player.get(HealthComponent.class).health = Percent.max();
                    revivedPlayer.add(player);
                } else {
                    var human = player.get(HumanComponent.class);
                    if (nonNull(human)) {
                        engine.graphics().viewport(human.viewportId).ifPresent(viewport -> viewport.canvas().fillWith(Color.BLACK.opacity(0.8))
                            .drawText(viewport.canvas().center(), String.valueOf(Duration.between(respawnTime, engine.loop().time()).seconds() + 1), TextDrawOptions.font(FontBundle.NEONSTRIKE).scale(10).alignCenter()));
                    }
                }
            }
            teamInfo.deadPlayers.removeAll(revivedPlayer);
        }
    }

}
