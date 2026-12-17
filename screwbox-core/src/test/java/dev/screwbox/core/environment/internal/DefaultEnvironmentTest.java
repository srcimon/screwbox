package dev.screwbox.core.environment.internal;

import dev.screwbox.core.Engine;
import dev.screwbox.core.Vector;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.EntitySystem;
import dev.screwbox.core.environment.Order;
import dev.screwbox.core.environment.ai.BoidSystem;
import dev.screwbox.core.environment.ai.ObjectivePathingSystem;
import dev.screwbox.core.environment.ai.PathMovementSystem;
import dev.screwbox.core.environment.ai.PatrolMovementSystem;
import dev.screwbox.core.environment.ai.TargetLockSystem;
import dev.screwbox.core.environment.ai.TargetMovementSystem;
import dev.screwbox.core.environment.audio.SoundSystem;
import dev.screwbox.core.environment.controls.JumpControlSystem;
import dev.screwbox.core.environment.controls.MovementControlSystem;
import dev.screwbox.core.environment.controls.SuspendJumpControlSystem;
import dev.screwbox.core.environment.core.LogFpsSystem;
import dev.screwbox.core.environment.core.QuitOnKeySystem;
import dev.screwbox.core.environment.core.StaticBoundsComponent;
import dev.screwbox.core.environment.core.TransformComponent;
import dev.screwbox.core.environment.fluids.FluidRenderSystem;
import dev.screwbox.core.environment.fluids.FluidSystem;
import dev.screwbox.core.environment.importing.ImportOptions;
import dev.screwbox.core.environment.light.LightRenderSystem;
import dev.screwbox.core.environment.light.OccluderComponent;
import dev.screwbox.core.environment.light.SpotLightComponent;
import dev.screwbox.core.environment.logic.AreaTriggerSystem;
import dev.screwbox.core.environment.logic.StateSystem;
import dev.screwbox.core.environment.navigation.NavigationSystem;
import dev.screwbox.core.environment.particles.ParticleBurstSystem;
import dev.screwbox.core.environment.particles.ParticleEmitterSystem;
import dev.screwbox.core.environment.physics.*;
import dev.screwbox.core.environment.rendering.*;
import dev.screwbox.core.environment.smoke.SmokeRenderSystem;
import dev.screwbox.core.environment.softphysics.*;
import dev.screwbox.core.environment.tweening.TweenDestroySystem;
import dev.screwbox.core.environment.tweening.TweenLightSystem;
import dev.screwbox.core.environment.tweening.TweenOpacitySystem;
import dev.screwbox.core.environment.tweening.TweenPositionSystem;
import dev.screwbox.core.environment.tweening.TweenScaleSystem;
import dev.screwbox.core.environment.tweening.TweenShaderSystem;
import dev.screwbox.core.environment.tweening.TweenSystem;
import dev.screwbox.core.keyboard.Keyboard;
import dev.screwbox.core.test.TestSupport;
import dev.screwbox.core.utils.Cache;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static dev.screwbox.core.Bounds.$$;
import static dev.screwbox.core.Bounds.atOrigin;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@MockitoSettings
class DefaultEnvironmentTest {

    private static final String SAVEGAME_NAME = "mysave.sav";
    private static final Path SAVEGAME = Path.of(SAVEGAME_NAME);

    DefaultEnvironment environment;

    @Mock
    Engine engine;

    @BeforeEach
    void beforeEach() {
        environment = new DefaultEnvironment(engine);
    }

    @Test
    void addSystem_usingOrder_orderIsUsedInExecution() {
        final Cache<String, String> cache = new Cache<>();
        environment.addSystem(Order.SIMULATION, e -> cache.put("key", "second"));
        environment.addSystem(Order.PRESENTATION_BACKGROUND, e -> cache.put("key", "last"));
        environment.addSystem(Order.OPTIMIZATION, e -> cache.put("key", "first"));
        environment.update();

        assertThat(cache.get("key")).contains("last");
    }

    @Test
    void addEntity_entityNull_exception() {
        assertThatThrownBy(() -> environment.addEntity((Entity) null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void addEntity_byIdAndComponent_addsEntity() {
        environment.addEntity(4, new TransformComponent(Vector.zero()));

        assertThat(environment.tryFetchById(4)).isNotEmpty();
        assertThat(environment.entityCount()).isEqualTo(1);
    }

    @Test
    void addEntity_byComponent_addsEntity() {
        environment.addEntity(new TransformComponent(Vector.zero()));

        assertThat(environment.entities()).allMatch(entity -> entity.hasComponent(TransformComponent.class));
        assertThat(environment.entityCount()).isEqualTo(1);
    }

    @Test
    void entityCount_oneEntityOfTwoMatchesArchetype_returnsOne() {
        environment.addEntity(new TransformComponent());
        environment.addEntity(new RenderComponent());

        assertThat(environment.entityCount(Archetype.of(TransformComponent.class))).isOne();
    }

    @Test
    void addEntity_freshEntity_addsEntity() {
        Entity freshEntity = new Entity();

        environment.addEntity(freshEntity);

        assertThat(environment.entities()).contains(freshEntity);
        assertThat(environment.entityCount()).isEqualTo(1);
    }

    @Test
    void toggleSystem_systemPresent_removesSystem() {
        environment.addSystem(new LightRenderSystem());

        environment.toggleSystem(new LightRenderSystem());

        assertThat(environment.isSystemPresent(LightRenderSystem.class)).isFalse();
    }

    @Test
    void toggleSystem_systemNotPresent_addsSystem() {
        environment.toggleSystem(new LightRenderSystem());

        assertThat(environment.isSystemPresent(LightRenderSystem.class)).isTrue();
    }

    @Test
    void systems_returnsAllSystemsInOrder() {
        LightRenderSystem lightRenderSystem = new LightRenderSystem();
        RenderSystem renderSystem = new RenderSystem();

        environment.addSystem(lightRenderSystem).addSystem(renderSystem);

        assertThat(environment.systems()).containsExactly(renderSystem, lightRenderSystem);
    }

    @Test
    void tryFetchById_idNotPresent_isEmpty() {
        Optional<Entity> entity = environment.tryFetchById(149);

        assertThat(entity).isEmpty();
    }

    @Test
    void tryFetchById_idPresent_returnsEntityWithMatchingId() {
        Entity entityWithMatchingId = new Entity(149);
        environment.addEntity(new Entity(20)).addEntity(entityWithMatchingId);

        Optional<Entity> entity = environment.tryFetchById(149);

        assertThat(entity).isEqualTo(Optional.of(entityWithMatchingId));
    }

    @Test
    void saveToFile_nameNull_throwsException() {
        assertThatThrownBy(() -> environment.saveToFile(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("name must not be null");
    }

    @Test
    void saveToFile_validName_createsSaveFile() {
        environment.saveToFile(SAVEGAME_NAME);

        assertThat(Path.of(SAVEGAME_NAME)).exists();
    }

    @Test
    void savegameFileExists_nameNull_throwsException() {
        assertThatThrownBy(() -> environment.savegameFileExists(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("name must not be null");
    }

    @Test
    void savegameFileExists_doesntExist_false() {
        boolean exists = environment.savegameFileExists(SAVEGAME_NAME);

        assertThat(exists).isFalse();
    }

    @Test
    void savegameFileExists_invalidName_throwsException() {
        assertThatThrownBy(() -> environment.savegameFileExists("test."))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("savegame name is invalid: test.");

        assertThatThrownBy(() -> environment.savegameFileExists("test" + File.separator))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("savegame name is invalid: test" + File.separator);
    }

    @Test
    void savegameExists_File_exists_isTrue() {
        environment.saveToFile(SAVEGAME_NAME);

        boolean exists = environment.savegameFileExists(SAVEGAME_NAME);

        assertThat(exists).isTrue();
    }

    @Test
    void loadFromFile_nameNull_throwsException() {
        assertThatThrownBy(() -> environment.loadFromFile(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("name must not be null");
    }

    @Test
    void loadFromFile_doesntExist_throwsException() {
        assertThatThrownBy(() -> environment.loadFromFile("not-there.sav"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("could not load savegame: not-there.sav");
    }

    @Test
    void deleteSavegame_File_nameIsNull_throwsException() {
        assertThatThrownBy(() -> environment.deleteSavegameFile(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("name must not be null");
    }

    @Test
    void deleteSavegame_savegameFileDoesntExist_throwsException() {
        assertThatThrownBy(() -> environment.deleteSavegameFile("not-there.sav"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("could not delete savegame: not-there.sav");
    }

    @Test
    void deleteSavegame_savegameFileExists_deletesSAve() {
        environment.saveToFile(SAVEGAME_NAME);

        environment.deleteSavegameFile(SAVEGAME_NAME);

        assertThat(environment.savegameFileExists(SAVEGAME_NAME)).isFalse();
    }

    @Test
    void loadFromFile_saveExists_replacesExistingEntitiesWithSavedOnes() {
        environment.addEntity(1, new TransformComponent($$(0, 0, 32, 32)));
        environment.saveToFile(SAVEGAME_NAME);
        environment.clearEntities();
        environment.addEntity(2, new TransformComponent($$(0, 0, 32, 32)));

        environment.loadFromFile(SAVEGAME_NAME);

        assertThat(environment.tryFetchById(1)).isPresent();
        assertThat(environment.tryFetchById(2)).isEmpty();
    }

    @Test
    void addOrReplaceSystem_systemNull_throwsException() {
        assertThatThrownBy(() -> environment.addOrReplaceSystem(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("system must not be null");
    }

    @Test
    void addOrReplaceSystem_systemPresent_replacesSystem() {
        QuitOnKeySystem oldSystem = new QuitOnKeySystem();
        QuitOnKeySystem newSystem = new QuitOnKeySystem();

        environment.addSystem(oldSystem);

        environment.addOrReplaceSystem(newSystem);

        assertThat(environment.systems()).containsExactly(newSystem);
    }

    @Test
    void addOrReplaceSystem_calledWithinLoop_doesNotCauseException() {
        EntitySystem doNothingSystem = e -> {
        };
        when(engine.environment()).thenReturn(environment);
        environment.addSystem(e -> e.environment().addOrReplaceSystem(doNothingSystem));
        assertThatNoException().isThrownBy(() -> environment.updateTimes(2));
    }

    @Test
    void addOrReplaceSystem_systemPresentAndUpdatesBetween_replacesSystem() {
        Keyboard keyboard = mock(Keyboard.class);
        when(engine.keyboard()).thenReturn(keyboard);

        QuitOnKeySystem oldSystem = new QuitOnKeySystem();
        QuitOnKeySystem newSystem = new QuitOnKeySystem();

        environment.addSystem(oldSystem);

        environment.update();

        environment.addOrReplaceSystem(newSystem);

        assertThat(environment.systems()).containsExactly(newSystem);
    }

    @Test
    void addOrReplaceSystem_systemMissing_addsSystem() {
        environment.addOrReplaceSystem(new TweenOpacitySystem());

        assertThat(environment.systems()).hasSize(1).allMatch(system -> system.getClass().equals(TweenOpacitySystem.class));
    }

    @Test
    void removeSystemIfPresent_notPresent_noException() {
        assertThatNoException().isThrownBy(() -> environment.removeSystemIfPresent(TweenOpacitySystem.class));
    }

    @Test
    void removeSystemIfPresent_systemPresent_removesSystem() {
        environment.addSystem(new TweenOpacitySystem());

        environment.removeSystemIfPresent(TweenOpacitySystem.class);

        assertThat(environment.systems()).isEmpty();
    }

    @Test
    void enableSmoke_addsSmokeSystems() {
        environment.enableSmoke();

        assertThat(environment.systems()).hasSize(2)
            .anyMatch(system -> system.getClass().equals(SmokeRenderSystem.class));
    }

    @Test
    void enableTweening_addsTweeningSystems() {
        environment.enableTweening();

        assertThat(environment.systems()).hasSize(8)
            .anyMatch(system -> system.getClass().equals(TweenSystem.class))
            .anyMatch(system -> system.getClass().equals(TweenDestroySystem.class))
            .anyMatch(system -> system.getClass().equals(TweenScaleSystem.class))
            .anyMatch(system -> system.getClass().equals(TweenScaleSystem.class))
            .anyMatch(system -> system.getClass().equals(TweenLightSystem.class))
            .anyMatch(system -> system.getClass().equals(TweenPositionSystem.class))
            .anyMatch(system -> system.getClass().equals(TweenShaderSystem.class))
            .anyMatch(system -> system.getClass().equals(TweenOpacitySystem.class));
    }

    @Test
    void enableAudio_addsAudioSystem() {
        environment.enableAudio();

        assertThat(environment.systems()).hasSize(1)
            .anyMatch(system -> system.getClass().equals(SoundSystem.class));
    }

    @Test
    void enableAi_addsLogicSystems() {
        environment.enableAi();

        assertThat(environment.systems()).hasSize(6)
            .anyMatch(system -> system.getClass().equals(PathMovementSystem.class))
            .anyMatch(system -> system.getClass().equals(TargetMovementSystem.class))
            .anyMatch(system -> system.getClass().equals(TargetLockSystem.class))
            .anyMatch(system -> system.getClass().equals(BoidSystem.class))
            .anyMatch(system -> system.getClass().equals(ObjectivePathingSystem.class))
            .anyMatch(system -> system.getClass().equals(PatrolMovementSystem.class));
    }

    @Test
    void enableLogic_addsLogicSystems() {
        environment.enableLogic();

        assertThat(environment.systems()).hasSize(2)
            .anyMatch(system -> system.getClass().equals(AreaTriggerSystem.class))
            .anyMatch(system -> system.getClass().equals(StateSystem.class));
    }

    @Test
    void enableFluids_addsFluidSystems() {
        environment.enableFluids();

        assertThat(environment.systems()).hasSize(9)
            .anyMatch(system -> system.getClass().equals(FluidSystem.class))
            .anyMatch(system -> system.getClass().equals(FluidRenderSystem.class));
    }

    @Test
    void enableControls_addControlSystems() {
        environment.enableControls();

        assertThat(environment.systems()).hasSize(3)
            .anyMatch(system -> system.getClass().equals(JumpControlSystem.class))
            .anyMatch(system -> system.getClass().equals(MovementControlSystem.class))
            .anyMatch(system -> system.getClass().equals(SuspendJumpControlSystem.class));
    }

    @Test
    void enableParticles_addsParticleSystems() {
        environment.enableParticles();

        assertThat(environment.systems()).hasSize(2)
            .anyMatch(system -> system.getClass().equals(ParticleEmitterSystem.class))
            .anyMatch(system -> system.getClass().equals(ParticleBurstSystem.class));
    }

    @Test
    void enableRendering_addsRenderingSystems() {
        environment.enableRendering();

        assertThat(environment.systems()).hasSize(11)
            .anyMatch(system -> system.getClass().equals(MotionRotationSystem.class))
            .anyMatch(system -> system.getClass().equals(FixedRotationSystem.class))
            .anyMatch(system -> system.getClass().equals(AutoTileSystem.class))
            .anyMatch(system -> system.getClass().equals(FixedSpinSystem.class))
            .anyMatch(system -> system.getClass().equals(CameraSystem.class))
            .anyMatch(system -> system.getClass().equals(CameraLeadSystem.class))
            .anyMatch(system -> system.getClass().equals(FlipSpriteSystem.class))
            .anyMatch(system -> system.getClass().equals(RenderNotificationsSystem.class))
            .anyMatch(system -> system.getClass().equals(ReflectionRenderSystem.class))
            .anyMatch(system -> system.getClass().equals(RenderSystem.class));
    }

    @Test
    void enablePhysics_addsPhysicsSystems() {
        environment.enablePhysics();

        assertThat(environment.systems()).hasSize(10)
            .anyMatch(system -> system.getClass().equals(GravitySystem.class))
            .anyMatch(system -> system.getClass().equals(AttachmentSystem.class))
            .anyMatch(system -> system.getClass().equals(TailwindSystem.class))
            .anyMatch(system -> system.getClass().equals(MagnetSystem.class))
            .anyMatch(system -> system.getClass().equals(CursorAttachmentSystem.class))
            .anyMatch(system -> system.getClass().equals(ChaoticMovementSystem.class))
            .anyMatch(system -> system.getClass().equals(PhysicsSystem.class))
            .anyMatch(system -> system.getClass().equals(CornerSlideSystem.class))
            .anyMatch(system -> system.getClass().equals(CollisionSensorSystem.class));
    }

    @Test
    void enableNavigation_addsNavigationSystems() {
        environment.enableNavigation();

        assertThat(environment.systems()).hasSize(1)
            .anyMatch(system -> system.getClass().equals(NavigationSystem.class));
    }

    @Test
    void enableSoftPhysics_addsSoftPhysicsSystems() {
        environment.enableSoftPhysics();

        assertThat(environment.systems()).hasSize(12)
            .anyMatch(system -> system.getClass().equals(SoftPhysicsSystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodySystem.class))
            .anyMatch(system -> system.getClass().equals(RopeOccluderSystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodyShapeSystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodyOccluderSystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodyBoundarySystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodyPressureSystem.class))
            .anyMatch(system -> system.getClass().equals(ClothRenderSystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodyCollisionSystem.class))
            .anyMatch(system -> system.getClass().equals(SoftBodyRenderSystem.class))
            .anyMatch(system -> system.getClass().equals(RopeSystem.class))
            .anyMatch(system -> system.getClass().equals(RopeRenderSystem.class));
    }

    @Test
    void enableLight_addsLightSystems() {
        environment.enableLight();

        assertThat(environment.systems()).hasSize(1)
            .anyMatch(system -> system.getClass().equals(LightRenderSystem.class));
    }

    @Test
    void addSystem_orderNull_throwsException() {
        assertThatThrownBy(() -> environment.addSystem(null, Engine::stop))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("order must not be null");
    }

    @Test
    void addSystem_withOrderSystemNull_throwsException() {
        assertThatThrownBy(() -> environment.addSystem(Order.PREPARATION, null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("system must not be null");
    }

    @Test
    void addSystem_alreadyPresent_throwsException() {
        environment.addSystem(new LogFpsSystem());
        final var logFpsSystem = new LogFpsSystem();

        assertThatThrownBy(() -> environment.addSystem(logFpsSystem))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("LogFpsSystem already present");
    }

    @Test
    void addSystem_orderSpecified_addsSystemWithOrder() {
        List<String> systemsExecuted = new ArrayList<>();

        environment.addSystem(e -> systemsExecuted.add("first"));
        environment.addSystem(Order.PREPARATION, e -> systemsExecuted.add("second"));

        environment.update();

        assertThat(systemsExecuted).containsExactly("second", "first");
    }

    @Test
    void tryFetchSingletonComponent_componentNotPresent_isEmpty() {
        var singleton = environment.tryFetchSingletonComponent(ColliderComponent.class);

        assertThat(singleton).isEmpty();
    }

    @Test
    void tryFetchSingletonComponent_singletonPresent_returnsComponent() {
        ColliderComponent component = new ColliderComponent();
        environment.addEntity(component);

        var singleton = environment.tryFetchSingletonComponent(ColliderComponent.class);

        assertThat(singleton).contains(component);
    }

    @Test
    void tryFetchSingletonComponent_moreThanOneSingleton_throwsException() {
        environment.addEntity(new ColliderComponent());
        environment.addEntity(new ColliderComponent());

        assertThatThrownBy(() -> environment.tryFetchSingletonComponent(ColliderComponent.class))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("singleton has been found multiple times: ColliderComponent");
    }

    @Test
    void tryFetchSingleton_componentNotPresent_isEmpty() {
        var singleton = environment.tryFetchSingleton(ColliderComponent.class);

        assertThat(singleton).isEmpty();
    }

    @Test
    void tryFetchSingleton_singletonPresent_returnsEntity() {
        var entity = new Entity().add(new ColliderComponent());
        environment.addEntity(entity);

        var singleton = environment.tryFetchSingleton(ColliderComponent.class);

        assertThat(singleton).contains(entity);
    }

    @Test
    void tryFetchSingleton_moreThanOneSingleton_throwsException() {
        environment.addEntity(new ColliderComponent());
        environment.addEntity(new ColliderComponent());

        assertThatThrownBy(() -> environment.tryFetchSingleton(ColliderComponent.class))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("singleton has been found multiple times: ColliderComponent");
    }

    @Test
    void hasSingleton_componentNotPresent_isFalse() {
        var singleton = environment.hasSingleton(ColliderComponent.class);

        assertThat(singleton).isFalse();
    }

    @Test
    void hasSingleton_singletonPresent_isTrue() {
        environment.addEntity(new ColliderComponent());

        var singleton = environment.hasSingleton(ColliderComponent.class);

        assertThat(singleton).isTrue();
    }

    @Test
    void hasSingleton_moreThanOneSingleton_throwsException() {
        environment.addEntity(new ColliderComponent());
        environment.addEntity(new ColliderComponent());

        assertThatThrownBy(() -> environment.hasSingleton(ColliderComponent.class))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("singleton has been found multiple times: ColliderComponent");
    }

    @Test
    void fetchSingletonComponent_singletonFound_returnsSingleton() {
        var collider = new ColliderComponent();

        environment.addEntity(collider);

        var singleton = environment.fetchSingletonComponent(ColliderComponent.class);

        assertThat(singleton).isEqualTo(collider);
    }

    @Test
    void fetchSingletonComponent_singletonNotFound_throwsException() {
        assertThatThrownBy(() -> environment.fetchSingletonComponent(ColliderComponent.class))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("singleton component has not been found: ColliderComponent");
    }

    @Test
    void removeAllComponentsOfType_twoEntitiesWithGivenComponentAfterUpdate_componentNoLongerPresent() {
        environment.addEntity(1, new CameraTargetComponent());
        environment.addEntity(2, new CollisionSensorComponent(), new PhysicsComponent());
        environment.addEntity(3, new CollisionSensorComponent());

        environment.removeAllComponentsOfType(CollisionSensorComponent.class);

        environment.update();

        assertThat(environment.fetchAllHaving(CollisionSensorComponent.class)).isEmpty();
        assertThat(environment.tryFetchById(1)).isNotEmpty();
        assertThat(environment.tryFetchById(2)).isNotEmpty();
        assertThat(environment.tryFetchById(3)).isEmpty();
    }

    @Test
    void removeAll_removesAllMatchingEntities() {
        environment.addEntity(1, new CameraTargetComponent());
        environment.addEntity(2, new CollisionSensorComponent(), new PhysicsComponent());
        environment.addEntity(3, new CollisionSensorComponent());

        environment.removeAll(Archetype.of(CollisionSensorComponent.class));

        environment.update();

        assertThat(environment.tryFetchById(1)).isNotEmpty();
        assertThat(environment.tryFetchById(2)).isEmpty();
        assertThat(environment.tryFetchById(3)).isEmpty();
    }

    @Test
    void enableAllFeatures_noSystemPresent_addsAllSystems() {
        environment.enableAllFeatures();

        assertThat(environment.systems()).hasSize(68)
            .anyMatch(system -> system.getClass().equals(PhysicsSystem.class));
    }

    @Test
    void addSystemsFromPackage_packageContainsSystems_addsSystem() {
        environment.addSystemsFromPackage("dev.screwbox.core.environment.ai");

        assertThat(environment.systems()).hasSize(7)
            .anyMatch(system -> system.getClass().equals(ObjectivePathingSystem.class));
    }

    @Test
    void addSystemsFromPackage_packageDoesntContainSystems_throwsException() {
        assertThatThrownBy(() -> environment.addSystemsFromPackage("dev.screwbox.core.assets.internal"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("could not add any entity system from package: dev.screwbox.core.assets.internal");
    }

    @Test
    void allocateId_multipleTimes_createsUniqueIds() {
        Set<Integer> ids = new HashSet<>();
        TestSupport.times(40, () -> ids.add(environment.allocateId()));

        assertThat(ids).hasSize(40);
    }

    @Test
    void peekId_repeatedlyCalled_returnsSameId() {
        assertThat(environment.peekId()).isEqualTo(environment.peekId());
    }

    @Test
    void peekId_calledBeforeAllocateId_returnsAllocatedId() {
        assertThat(environment.peekId()).isEqualTo(environment.allocateId());
    }

    @Test
    void peekId_calledAfterAllocateId_returnsDistinctId() {
        int id = environment.allocateId();
        assertThat(environment.peekId()).isNotEqualTo(id);
    }

    @Test
    void allocateId_entityWithPreviouslyPeekedIdPresent_isDifferent() {
        int id = environment.peekId();
        environment.addEntity(new Entity(id));
        assertThat(environment.allocateId()).isNotEqualTo(id);
    }

    @Test
    void importSource_optionsNull_throwsException() {
        assertThatThrownBy(() -> environment.importSource(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("options must not be null");
    }

    @Test
    void importSource_indexedSource_addsEntities() {
        environment.importSource(ImportOptions.indexedSources(List.of(1, 2), i -> i)
            .assign(1, (source, context) -> new Entity().name("first"))
            .assign(2, (source, context) -> new Entity().name("second")));

        assertThat(environment.entities()).hasSize(2)
            .anyMatch(entity -> entity.name().orElseThrow().equals("first"))
            .anyMatch(entity -> entity.name().orElseThrow().equals("second"));
    }

    @Test
    void importSource_conditionalSource_addsEntities() {
        environment.importSource(ImportOptions.indexedSources(List.of(1, 3), i -> i)
            .assignComplex(1, (source, context) -> List.of(
                new Entity(context.allocateId()).name("first"),
                new Entity(context.allocateId()).name("second")))
            .assign(2, (source, context) -> new Entity(0).name("will not be created")));

        assertThat(environment.entities()).hasSize(2)
            .anyMatch(entity -> entity.name().orElseThrow().equals("first"))
            .anyMatch(entity -> entity.name().orElseThrow().equals("second"));
    }

    @Test
    void bake_threeAligningEntities_merged() {
        Entity brickA = new Entity().add(
            new StaticBoundsComponent(),
            new OccluderComponent(),
            new TransformComponent(atOrigin(0, 0, 20, 20)));

        Entity brickB = new Entity().add(
            new StaticBoundsComponent(),
            new OccluderComponent(),
            new TransformComponent(atOrigin(20, 0, 20, 20)));

        Entity brickC = new Entity().add(
            new StaticBoundsComponent(),
            new OccluderComponent(),
            new TransformComponent(atOrigin(40, 0, 20, 20)));

        environment.addEntities(brickA, brickB, brickC);

        environment.bake(StaticBoundsComponent.class, OccluderComponent.class);

        var shadowCasters = environment.fetchAll(Archetype.of(OccluderComponent.class));
        var bounds = shadowCasters.getFirst().bounds();
        assertThat(shadowCasters).hasSize(1);
        assertThat(bounds).isEqualTo(atOrigin(0, 0, 60, 20));
        assertThat(environment.entityCount()).isEqualTo(4L);
    }

    @Test
    void bake_threeHorizontallyAlignedColliders_merged() {
        Entity brickA = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 0, 20, 20)));

        Entity brickB = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(20, 0, 20, 20)));

        Entity brickC = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(40, 0, 20, 20)));

        environment.addEntities(brickA, brickB, brickC);

        environment.bake(StaticBoundsComponent.class, ColliderComponent.class);

        var colliders = environment.fetchAll(Archetype.of(ColliderComponent.class));
        var bounds = colliders.getFirst().bounds();
        assertThat(colliders).hasSize(1);
        assertThat(bounds).isEqualTo(atOrigin(0, 0, 60, 20));
    }

    @Test
    void bake_threeVerticallyAlignedEntities_merged() {
        Entity brickA = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 0, 20, 20)));

        Entity brickB = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 20, 20, 20)));

        Entity brickC = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 40, 20, 20)));

        environment.addEntities(brickA, brickB, brickC);

        environment.bake(StaticBoundsComponent.class, ColliderComponent.class);

        var colliders = environment.fetchAll(Archetype.of(ColliderComponent.class));
        var bounds = colliders.getFirst().bounds();
        assertThat(colliders).hasSize(1);
        assertThat(bounds).isEqualTo(atOrigin(0, 0, 20, 60));
    }

    @Test
    void bake_distinctColliders_notMerged() {
        Entity brickA = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(4),
            new TransformComponent(atOrigin(0, 0, 20, 20)));

        Entity brickB = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(2),
            new TransformComponent(atOrigin(20, 0, 20, 20)));

        Entity brickC = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(40, 0, 20, 30)));

        environment.addEntities(brickA, brickB, brickC);

        environment.bake(StaticBoundsComponent.class, ColliderComponent.class);

        var colliders = environment.fetchAll(Archetype.of(ColliderComponent.class));
        assertThat(colliders).hasSize(3);
    }

    @Test
    void bakeStaticEntities_alignedBakeableEntitiesPresent_mergesEntities() {
        Entity brickA = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 0, 20, 20)));

        Entity brickB = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 20, 20, 20)));

        Entity brickC = new Entity().add(
            new StaticBoundsComponent(),
            new ColliderComponent(),
            new TransformComponent(atOrigin(0, 40, 20, 20)));

        environment.addEntities(brickA, brickB, brickC);

        environment.bakeStaticEntities();

        var colliders = environment.fetchAll(Archetype.of(ColliderComponent.class));

        var bounds = colliders.getFirst().bounds();
        assertThat(colliders).hasSize(1);
        assertThat(bounds).isEqualTo(atOrigin(0, 0, 20, 60));
        assertThat(environment.entityCount()).isEqualTo(4);
    }

    @Test
    void bake_identifierMatchesBakeComponent_throwsException() {
        assertThatThrownBy(() -> environment.bake(StaticBoundsComponent.class, StaticBoundsComponent.class))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("identifier must be not be same than bake component");
    }

    @Test
    void hasId_noEntityWithId_isFalse() {
        assertThat(environment.hasId(41811)).isFalse();
    }

    @Test
    void hasId_hasEntityWithId_isTrue() {
        environment.addEntity(new Entity(41811));
        assertThat(environment.hasId(41811)).isTrue();
    }

    @Test
    void addComponent_beforeBeingRemoved_entityIsStillRemoved() {
        Entity entity = new Entity(41811).add(new TransformComponent()).add(new ColliderComponent());
        environment.addEntity(entity);
        entity.add(new SpotLightComponent(10));
        environment.remove(entity);

        assertThat(environment.fetchAllHaving(TransformComponent.class)).isEmpty();

        environment.update();
        assertThat(environment.fetchAllHaving(TransformComponent.class)).isEmpty();

        environment.update();
        assertThat(environment.fetchAllHaving(TransformComponent.class)).isEmpty();
    }

    @AfterEach
    void afterEach() throws IOException {
        if (Files.exists(SAVEGAME)) {
            Files.delete(SAVEGAME);
        }
    }
}
