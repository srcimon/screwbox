package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.core.TransformComponent;
import dev.screwbox.core.test.TestSupport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ObjectivePathingComponentTest {

    @Test
    void testSerializationRoundtrip() {
        var component = new ObjectivePathingComponent();
        Objective objective = Objective.targetClasses(TransformComponent.class)
            .where((bot, target) -> bot.position().distanceTo(target.position()) < 10);

        component.objectives = List.of(objective);
        component.activeObjective = objective;

        var afterRoundtrip = TestSupport.roundTripSerialization(component);
        assertThat(afterRoundtrip.objectives).hasSize(1);
        assertThat(afterRoundtrip.objectives.getFirst()).isEqualTo(afterRoundtrip.activeObjective);
    }
}
