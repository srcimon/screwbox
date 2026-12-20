package dev.screwbox.playground.game.teams.humans;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.playground.game.GameFunctions;
import dev.screwbox.playground.game.attacks.AttackComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;

public class HumanAttackSystem implements EntitySystem {

    private static final Archetype ATTACKERS = Archetype.ofSpacial(AttackComponent.class, HumanAttackComponent.class);

    @Override
    public void update(Engine engine) {
        for (final var attacker : engine.environment().fetchAll(ATTACKERS)) {
            var config = attacker.get(AttackComponent.class);
            var memberConfig = attacker.get(PlayerComponent.class);

            var controls = attacker.get(HumanAttackComponent.class);
            Vector velocity = engine.keyboard().fourKeyMovement(controls.leftAlias, controls.rightAlias, controls.upAlias, controls.downAlias, 120);
            if (engine.mouse().isDownLeft()) {
                velocity = engine.mouse().position().subtract(attacker.position()).length(120);
            }
            if (!velocity.isZero() && config.scheduler.isTick(engine.loop().time())) {
                GameFunctions.triggerShot(engine, memberConfig.teamId, velocity, attacker.position(), attacker.get(RenderComponent.class).options.drawOrder());
            }
        }
    }
}

