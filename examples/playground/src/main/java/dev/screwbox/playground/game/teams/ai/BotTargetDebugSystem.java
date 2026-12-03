package dev.screwbox.playground.game.teams.ai;

import dev.screwbox.core.Engine;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.ai.PathMovementComponent;
import dev.screwbox.core.environment.ai.ObjectivePathingComponent;

public class BotTargetDebugSystem implements EntitySystem {

    private static final Archetype BOTS = Archetype.ofSpacial(PathMovementComponent.class, ObjectivePathingComponent.class);

    @Override
    public void update(Engine engine) {
//        for(final var bot : engine.environment().fetchAll(BOTS)) {
//            var targetId = bot.get(PathMovementComponent.class).targetId;
//            var currentObjective = bot.get(AiObjectiveComponent.class).activeObjective;
//            if(nonNull(currentObjective)) {
//                engine.graphics().world().drawText(bot.position().addY(10), currentObjective.getClass().getSimpleName().replace("Objective",""), SystemTextDrawOptions.systemFont("Arial").bold().drawOrder(Order.DEBUG_OVERLAY.drawOrder()));
//            }
//            if(nonNull(targetId)) {
//               engine.environment().tryFetchById(targetId).ifPresent(target -> {
//                   var teamColor = engine.environment().fetchById(bot.get(PlayerComponent.class).teamId).get(TeamInfoComponent.class).color;
//                   engine.graphics().world().drawLine(bot.position(), target.position(), LineDrawOptions.color(teamColor.opacity(0.2)).strokeWidth(0.5).drawOrder(Order.DEBUG_OVERLAY.drawOrder()));
//               });
//            }
//        }

    }
}
