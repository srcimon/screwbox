package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.controls.MovementControlComponent;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.light.OccluderComponent;
import dev.screwbox.core.environment.navigation.AvoidanceComponent;
import dev.screwbox.core.environment.physics.CornerSlideComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.CameraLeadComponent;
import dev.screwbox.core.environment.rendering.CameraTargetComponent;
import dev.screwbox.playground.game.teams.humans.controls.PlayerOneControlSet;
import dev.screwbox.playground.game.teams.humans.controls.PlayerTwoControlSet;
import dev.screwbox.playground.game.setup.GameConfig;
import dev.screwbox.playground.game.teams.humans.HumanComponent;
import dev.screwbox.playground.game.teams.humans.HumanAttackComponent;
import dev.screwbox.playground.game.teams.combat.EquippedWeaponComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

public class Human implements AdvancedBlueprint<GameConfig.PlayerConfig> {

    @Override
    public Entity assembleFrom(final GameConfig.PlayerConfig playerConfig, final IdPool idPool) {
        boolean isPlayerOne = playerConfig.humanPlayerId() == 0;

        return new Entity(idPool.allocateId())
            .bounds(Bounds.$$(0, 0, 10, 10))
            .add(new AvoidanceComponent())
            .add(new OccluderComponent(false))
            .add(new HealthComponent())
            .add(new CornerSlideComponent(), config -> config.graceDistance = 16)
            .add(new EquippedWeaponComponent())
            .add(new HumanAttackComponent(), config -> {
                config.upAlias = isPlayerOne ? PlayerOneControlSet.ATTACK_UP : PlayerTwoControlSet.ATTACK_UP;
                config.downAlias = isPlayerOne ? PlayerOneControlSet.ATTACK_DOWN : PlayerTwoControlSet.ATTACK_DOWN;
                config.leftAlias = isPlayerOne ? PlayerOneControlSet.ATTACK_LEFT : PlayerTwoControlSet.ATTACK_LEFT;
                config.rightAlias = isPlayerOne ? PlayerOneControlSet.ATTACK_RIGHT : PlayerTwoControlSet.ATTACK_RIGHT;
            })
            .add(new PhysicsComponent(), config -> config.friction = 10)
            .add(new HumanComponent(playerConfig.humanPlayerId()))
            .add(new MovementControlComponent(), m -> {
                m.maxSpeed = 70;
                m.upAlias = isPlayerOne ? PlayerOneControlSet.UP : PlayerTwoControlSet.UP;
                m.downAlias = isPlayerOne ? PlayerOneControlSet.DOWN : PlayerTwoControlSet.DOWN;
                m.leftAlias = isPlayerOne ? PlayerOneControlSet.LEFT : PlayerTwoControlSet.LEFT;
                m.rightAlias = isPlayerOne ? PlayerOneControlSet.RIGHT : PlayerTwoControlSet.RIGHT;
            })
            .add(new CameraLeadComponent(), config -> {
                config.xModifier = 0.5;
                config.yModifier = 0.5;
            })
            .add(new CameraTargetComponent(playerConfig.humanPlayerId(), 2));
    }
}
