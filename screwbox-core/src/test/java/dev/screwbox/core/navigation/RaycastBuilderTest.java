package dev.screwbox.core.navigation;

import dev.screwbox.core.Line;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.internal.DefaultEnvironment;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import org.junit.jupiter.api.Test;

import static dev.screwbox.core.Vector.$;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RaycastBuilderTest {

    @Test
    void checkingFor_noTransformComponent_throwsException() {
        var raycastBuilder = new RaycastBuilder(null, Vector.zero());
        Archetype archetype = Archetype.of(PhysicsComponent.class);

        assertThatThrownBy(() -> raycastBuilder.checkingFor(archetype))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("cannot raycast for Archetypes without TransformComponent");
    }

    @Test
    void castRelative_notNull_createsRaycastWithRelativeCast() {
        var raycastBuilder = new RaycastBuilder(new DefaultEnvironment(null), $(4, 3));

        var raycast = raycastBuilder.castRelative($(10, 2));
        assertThat(raycast.ray()).isEqualTo(Line.between($(4, 3), $(14, 5)));
    }
}
