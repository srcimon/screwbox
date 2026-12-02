package dev.screwbox.core.environment.ai;

import dev.screwbox.core.environment.core.TransformComponent;
import dev.screwbox.core.test.TestSupport;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class AiObjectiveComponentTest {

    @Test
    void xx() {
        //TODO rename and finish up
        var object = new AiObjectiveComponent();
        object.objectives = List.of(AiObjective.targetClasses(TransformComponent.class).where((bot, target) -> bot.position().distanceTo(target.position()) < 10));
        var after = TestSupport.roundTripSerialization(object);
        Assertions.assertThat(after.objectives).hasSize(1);
    }
}
