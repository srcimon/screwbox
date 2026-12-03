package dev.screwbox.core.environment.ai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObjectiveTest {

    @Test
    void newInstance_noTargetClasses_throwsException() {
        assertThatThrownBy(Objective::targetClasses)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("component classes must not be empty");
    }
}
