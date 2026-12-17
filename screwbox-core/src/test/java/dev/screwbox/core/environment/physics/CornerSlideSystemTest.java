package dev.screwbox.core.environment.physics;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.internal.DefaultEnvironment;
import dev.screwbox.core.loop.Loop;
import dev.screwbox.core.navigation.Navigation;
import dev.screwbox.core.navigation.internal.DefaultNavigation;
import dev.screwbox.core.test.EnvironmentExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static dev.screwbox.core.Bounds.$$;
import static dev.screwbox.core.Vector.$;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(EnvironmentExtension.class)
class CornerSlideSystemTest {

    @BeforeEach
    void setUp(DefaultEnvironment environment, Loop loop, Navigation navigation, Engine engine) {
        when(loop.delta()).thenReturn(0.1);
        when(navigation.raycastFrom(any())).
            thenAnswer(answer -> new DefaultNavigation(engine).raycastFrom((Vector) answer.getArguments()[0]));

        environment
            .addSystem(new CornerSlideSystem())
            .addEntity(new Entity().name("wall")
                .add(new ColliderComponent())
                .bounds($$(0, 0, 64, 64)));
    }

    @Test
    void update_alignedToWallButNoMotion_noPositionChange(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-16, -14, 16, 16))
            .add(new PhysicsComponent())
            .add(new CornerSlideComponent());

        var positionBefore = player.position();
        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo(positionBefore);
    }

    @Test
    void update_movingIntoUpperLeftEdgeOfWall_getsPushedOut(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-16, -16, 16, 16))
            .add(new PhysicsComponent(Vector.x(10)))
            .add(new CornerSlideComponent());

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo($(-8, -8));
    }

    @Test
    void update_movingAwayFromWall_noPositionChange(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-16, 62, 16, 16))
            .add(new PhysicsComponent(Vector.x(-10)))
            .add(new CornerSlideComponent());

        var positionBefore = player.position();

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo(positionBefore);
    }

    @Test
    void update_movingIntoLowerLeftEdgeOfWall_getsPushedOut(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-16, 62, 16, 16))
            .add(new PhysicsComponent(Vector.x(10)))
            .add(new CornerSlideComponent());

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo($(-8, 75));
    }

    @Test
    void update_movingDownIntoRightUpperEdgeOfWall_getsPushedOut(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(62, -16, 16, 16))
            .add(new PhysicsComponent(Vector.y(10)))
            .add(new CornerSlideComponent());

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo($(75, -8));
    }

    @Test
    void update_movingDownIntoLeftUpperEdgeOfWall_getsPushedOut(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(-10, -16, 16, 16))
            .add(new PhysicsComponent(Vector.y(10)))
            .add(new CornerSlideComponent());

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo($(-7, -8));
    }

    @Test
    void update_movingDiagonallyIntoEdge_noPositionChange(DefaultEnvironment environment) {
        Entity player = new Entity()
            .bounds($$(62, -16, 16, 16))
            .add(new PhysicsComponent(Vector.$(-10, 10)))
            .add(new CornerSlideComponent());

        var positionBefore = player.position();

        environment.addEntity(player);

        environment.update();

        assertThat(player.position()).isEqualTo(positionBefore);
    }
}
