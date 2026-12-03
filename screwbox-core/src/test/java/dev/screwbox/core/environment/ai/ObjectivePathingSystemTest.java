package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.internal.DefaultEnvironment;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.test.EnvironmentExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static dev.screwbox.core.Bounds.$$;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(EnvironmentExtension.class)
class ObjectivePathingSystemTest {

    @Test
    void update_onlyOneObjective_fetchesEntityByObjective(DefaultEnvironment environment) {
        final var objectivePathingComponent = new ObjectivePathingComponent();
        final var pathMovement = new PathMovementComponent(100, 100);
        Objective objective = Objective.targetClasses(PhysicsComponent.class);

        objectivePathingComponent.objectives = List.of(objective);
        environment
            .addEntity(new Entity(1).name("target")
                .bounds($$(10, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(2).name("seeker")
                .bounds($$(10, 20, 16, 16))
                .add(pathMovement)
                .add(objectivePathingComponent))
            .addSystem(new ObjectivePathingSystem());

        environment.update();

        assertThat(objectivePathingComponent.activeObjective).isEqualTo(objective);
        assertThat(pathMovement.targetId).isEqualTo(1);
    }

    @Test
    void update_noTarget_doesNotChangeTarget(DefaultEnvironment environment) {
        final var objectivePathingComponent = new ObjectivePathingComponent();
        final var pathMovement = new PathMovementComponent(100, 100);
        Objective objective = Objective.targetClasses(PhysicsComponent.class);

        objectivePathingComponent.objectives = List.of(objective);
        environment
            .addEntity(new Entity(2).name("seeker")
                .bounds($$(10, 20, 16, 16))
                .add(pathMovement)
                .add(objectivePathingComponent))
            .addSystem(new ObjectivePathingSystem());

        environment.update();

        assertThat(objectivePathingComponent.activeObjective).isNull();
        assertThat(pathMovement.targetId).isNull();
    }
}
