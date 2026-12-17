package dev.screwbox.playground.game.teams;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.rendering.RenderComponent;
import dev.screwbox.playground.game.GameFunctions;
import dev.screwbox.playground.game.teams.ai.AttackComponent;

import static java.util.Objects.nonNull;

public class HumanAttackSystem implements EntitySystem {

    private static final Archetype ATTACKERS = Archetype.ofSpacial(AttackComponent.class, HumanAttackComponent.class);


    @Override
    public void update(Engine engine) {
        for (final var attacker : engine.environment().fetchAll(ATTACKERS)) {
            var config = attacker.get(AttackComponent.class);
            var memberConfig = attacker.get(PlayerComponent.class);
            Vector velocity = Vector.zero();

            var controls = attacker.get(HumanAttackComponent.class);
            if (engine.mouse().isDownLeft()) {//TODO put to another component
                velocity = velocity.add(engine.mouse().position().subtract(attacker.position()).length(120));
            }
            if(engine.keyboard().isDown(controls.leftAlias)) {
                velocity = velocity.addX(-120);
            }
            if(engine.keyboard().isDown(controls.rightAlias)) {
                velocity = velocity.addX(120);
            }
            if(engine.keyboard().isDown(controls.upAlias)) {
                velocity = velocity.addY(-120);
            }
            if(engine.keyboard().isDown(controls.downAlias)) {
                velocity = velocity.addY(120);
            }
            if (!velocity.isZero() && config.scheduler.isTick(engine.loop().time())) {
                GameFunctions.triggerShot(engine, memberConfig.teamId, velocity, attacker.position(), attacker.get(RenderComponent.class).options.drawOrder());
            }
        }
    }
    }

