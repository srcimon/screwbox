package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.physics.ColliderComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObjectiveTest {

    @Test
    void newInstance_noTargetClasses_throwsException() {
        assertThatThrownBy(Objective::targetClasses)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("component classes must not be empty");
    }

    @Test
    void newInstance_allPropertiesSet_setsProperties() {
        var objective = Objective.targetClasses(PhysicsComponent.class, ColliderComponent.class)
            .where((bot, target) -> true)
            .closeRangePriority(20)
            .longRangePriority(10)
            .name("demo-objective");

        assertThat(objective.target()).isEqualTo(Archetype.of(PhysicsComponent.class, ColliderComponent.class));
        assertThat(objective.closeRangePriority()).isEqualTo(20);
        assertThat(objective.longRangePriority()).isEqualTo(10);
        assertThat(objective.name()).isEqualTo("demo-objective");
        assertThat(objective.filters()).hasSize(1);

    }
}
