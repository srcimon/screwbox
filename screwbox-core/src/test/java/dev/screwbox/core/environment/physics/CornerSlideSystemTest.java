package dev.screwbox.core.environment.physics;

import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.internal.DefaultEnvironment;
import dev.screwbox.core.test.EnvironmentExtension;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static dev.screwbox.core.Bounds.$$;
import static dev.screwbox.core.Vector.$;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(EnvironmentExtension.class)
class CornerSlideSystemTest {

    @BeforeEach
    void setUpWall(DefaultEnvironment environment) {
        environment
            .addSystem(new CornerSlideSystem())
            .addEntity(new Entity().name("wall")
            .add(new ColliderComponent())
            .bounds($$(0, 0, 64, 64)));
    }

    @Test
    void xxx(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-16, 0, 16, 16))
            .add(new PhysicsComponent())
            .add(new CornerSlideComponent());

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo($(-8,8));
    }

    @Test
    void xxx2(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-16, -14, 16, 16))
            .add(new PhysicsComponent(Vector.x(10)))
            .add(new CornerSlideComponent());

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo($(-8,-6));
    }
}
