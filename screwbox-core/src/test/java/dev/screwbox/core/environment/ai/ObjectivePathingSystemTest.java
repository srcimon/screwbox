package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.internal.DefaultEnvironment;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.core.environment.rendering.RenderComponent;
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
        Objective objective = Objective.name("demo objective")
            .targeting(PhysicsComponent.class);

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
        Objective objective = Objective.targeting(PhysicsComponent.class);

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

    @Test
    void update_twoMatchingObjectives_usesThePrioritizedOneToTheNearestTarget(DefaultEnvironment environment) {
        final var objectivePathingComponent = new ObjectivePathingComponent();
        final var pathMovement = new PathMovementComponent(100, 100);
        Objective primaryObjective = Objective.targeting(PhysicsComponent.class).priority(100);
        Objective secondaryObjective = Objective.targeting(PhysicsComponent.class).priority(50);

        objectivePathingComponent.objectives = List.of(primaryObjective, secondaryObjective);
        environment
            .addEntity(new Entity(1).name("target")
                .bounds($$(10, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(2).name("further away target")
                .bounds($$(1000, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(3).name("seeker")
                .bounds($$(10, 20, 16, 16))
                .add(pathMovement)
                .add(objectivePathingComponent))
            .addSystem(new ObjectivePathingSystem());

        environment.update();

        assertThat(objectivePathingComponent.activeObjective).isEqualTo(primaryObjective);
        assertThat(pathMovement.targetId).isEqualTo(1);
    }

    @Test
    void update_twoObjectivesThatDoNotMatch_doesNotChangeTarget(DefaultEnvironment environment) {
        final var objectivePathingComponent = new ObjectivePathingComponent();
        final var pathMovement = new PathMovementComponent(100, 100);

        Objective primaryObjective = Objective.targeting(RenderComponent.class)
            .priority(100);

        Objective secondaryObjective = Objective.targeting(PhysicsComponent.class)
            .priority(50)
            .where((bot, target) -> bot.position().distanceTo(target.position()) > 5000.0);

        objectivePathingComponent.objectives = List.of(primaryObjective, secondaryObjective);
        environment
            .addEntity(new Entity(1).name("target")
                .bounds($$(10, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(2).name("further away target")
                .bounds($$(1000, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(3).name("seeker")
                .bounds($$(10, 20, 16, 16))
                .add(pathMovement)
                .add(objectivePathingComponent))
            .addSystem(new ObjectivePathingSystem());

        environment.update();

        assertThat(objectivePathingComponent.activeObjective).isNull();
        assertThat(pathMovement.targetId).isNull();
    }

    @Test
    void update_hasAlreadyFoundObjective_prioritizesActiveObjective(DefaultEnvironment environment) {
        final var objectivePathingComponent = new ObjectivePathingComponent();
        final var pathMovement = new PathMovementComponent(100, 100);
        Objective primaryObjective = Objective.targeting(PhysicsComponent.class).priority(50);
        Objective secondaryObjective = Objective.targeting(PhysicsComponent.class).priority(10).stickyness(100);

        objectivePathingComponent.objectives = List.of(primaryObjective, secondaryObjective);
        objectivePathingComponent.activeObjective = secondaryObjective;

        environment
            .addEntity(new Entity(1).name("target")
                .bounds($$(10, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(2).name("further away target")
                .bounds($$(1000, 20, 16, 16))
                .add(new PhysicsComponent()))
            .addEntity(new Entity(3).name("seeker")
                .bounds($$(10, 20, 16, 16))
                .add(pathMovement)
                .add(objectivePathingComponent))
            .addSystem(new ObjectivePathingSystem());

        environment.update();

        assertThat(objectivePathingComponent.activeObjective).isEqualTo(secondaryObjective);
        assertThat(pathMovement.targetId).isEqualTo(1);
    }
}
