package dev.screwbox.playground.game.setup.blueprints;

import dev.screwbox.core.Bounds;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.environment.ai.PathMovementComponent;
import dev.screwbox.core.environment.importing.AdvancedBlueprint;
import dev.screwbox.core.environment.importing.IdPool;
import dev.screwbox.core.environment.light.OccluderComponent;
import dev.screwbox.core.environment.navigation.AvoidanceComponent;
import dev.screwbox.core.environment.physics.PhysicsComponent;
import dev.screwbox.playground.game.pickups.PickupComponent;
import dev.screwbox.playground.game.setup.GameConfig;
import dev.screwbox.playground.game.teams.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.playground.game.teams.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.teams.gamemodes.ctf.FlagComponent;
import dev.screwbox.core.environment.ai.Objective;
import dev.screwbox.core.environment.ai.ObjectivePathingComponent;
import dev.screwbox.playground.game.teams.bots.BotComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.combat.EquippedWeaponComponent;
import dev.screwbox.playground.game.teams.bots.DefenseSpotComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

import java.util.List;

public class Bot implements AdvancedBlueprint<GameConfig.PlayerConfig> {

    @Override
    public Entity assembleFrom(final GameConfig.PlayerConfig playerConfig, final IdPool idPool) {
        return new Entity(idPool.allocateId())
            .bounds(Bounds.$$(0, 0, 10, 10))
            .add(new AvoidanceComponent())
            .add(new OccluderComponent(false))
            .add(new HealthComponent())
            .add(new PathMovementComponent(70, 2000))
            .add(new PhysicsComponent(), config -> config.friction = 10)
            .add(new EquippedWeaponComponent())
            .add(new BotComponent(), bot -> bot.isDefensive = playerConfig.isDefensive())
            .add(new ObjectivePathingComponent(), config -> config.objectives = List.of(
                returnWithEnemeyFlagObjective(),
                rescueAlliedFlagObjective(),
                attackEnemyFlagCarrierObjective(),
                attackNearbyWoundedEnemies(),
                fetchNearbyPickups(),
                defendAlliedFlagCarriersObjective(),
                defendAlliedBaseObjective(),
                captureEnemyFlagObjective()));
    }

    private static Objective fetchNearbyPickups() {
        return Objective.targetClasses(PickupComponent.class)
            .name("fetch nearby valuable pickups")
            .closeRangePriority(70)
            .longRangePriority(0)
            .stickyness(5)
            .where((bot, target) -> target.get(PickupComponent.class).type.isValueableFor(bot));

    }
    private static Objective attackEnemyFlagCarrierObjective() {
        return Objective.targetClasses(FlagCarrierComponent.class)
            .name("attack enemy flag carriers")
            .closeRangePriority(80)
            .longRangePriority(60)
            .stickyness(10)
            .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId);
    }

    private static Objective attackNearbyWoundedEnemies() {
        return Objective.targetClasses(PlayerComponent.class, HealthComponent.class)
            .name("attack nearby wounded enemies")
            .closeRangePriority(20)
            .longRangePriority(0)
            .stickyness(30)
            .where((bot, target) -> target.get(HealthComponent.class).health.value() <= 0.3)
            .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId);
    }

    private static Objective returnWithEnemeyFlagObjective() {
        return Objective.targetClasses(CaptureZoneComponent.class)
            .name("return with enemey flag")
            .priority(100)
            .stickyness(30)
            .where((bot, target) -> bot.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(CaptureZoneComponent.class).teamId == bot.get(PlayerComponent.class).teamId);
    }

    private static Objective captureEnemyFlagObjective() {
        return Objective .targetClasses(FlagComponent.class)
            .name("capture enemy flag")
            .closeRangePriority(50)
            .longRangePriority(10)
            .stickyness(10)
            .where((bot, target) -> !bot.get(BotComponent.class).isDefensive)
            .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> !target.get(FlagComponent.class).isStolen)
            .where((bot, target) -> target.get(FlagComponent.class).teamId != bot.get(PlayerComponent.class).teamId);
    }

    private static Objective defendAlliedBaseObjective() {
        return Objective.targetClasses(DefenseSpotComponent.class)
            .name("defend allied base")
            .priority(10)
            .stickyness(10)
            .where((bot, target) -> bot.get(BotComponent.class).isDefensive)
            .where((bot, target) -> bot.get(PlayerComponent.class).teamId == target.get(DefenseSpotComponent.class).teamId)
            .where((bot, target) -> target.get(DefenseSpotComponent.class).occupantId == null || target.get(DefenseSpotComponent.class).occupantId == bot.forceId());
    }

    private static Objective defendAlliedFlagCarriersObjective() {
        return Objective.targetClasses(FlagCarrierComponent.class)
            .name("defend allied flag carriers")
            .closeRangePriority(80)
            .longRangePriority(60)
            .stickyness(10)
            .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId);
    }

    private static Objective rescueAlliedFlagObjective() {
        return Objective.targetClasses(FlagComponent.class)
            .name("rescue allied flag")
            .closeRangePriority(100)
            .longRangePriority(80)
            .stickyness(10)
            .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
            .where((bot, target) -> target.get(FlagComponent.class).isStolen)
            .where((bot, target) -> target.get(FlagComponent.class).carriedById == null)
            .where((bot, target) -> target.get(FlagComponent.class).teamId == bot.get(PlayerComponent.class).teamId);
    }
}
