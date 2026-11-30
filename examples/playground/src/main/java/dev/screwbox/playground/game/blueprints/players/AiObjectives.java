package dev.screwbox.playground.game.blueprints.players;

import dev.screwbox.playground.game.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagComponent;
import dev.screwbox.playground.game.prototype.AiObjective;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.ai.DefenseSpotComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

@Deprecated
public class AiObjectives {

    public static AiObjective ATTACK_ENEMY_FLAG_CARRIER = AiObjective
        .targetClasses(FlagCarrierComponent.class)
        .closeRangePriority(80)
        .longRangePriority(60)
        .stickyness(10)
        .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId);

    public static AiObjective ATTACK_NEARBY_WOUNDED_ENEMY = AiObjective
        .targetClasses(PlayerComponent.class, HealthComponent.class)
        .closeRangePriority(20)
        .longRangePriority(0)
        .stickyness(30)
        .where((bot, target) -> target.get(HealthComponent.class).health.value() <= 0.3)
        .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId);

    public static AiObjective BRING_ENEMY_FLAG_HOME = AiObjective
        .targetClasses(CaptureZoneComponent.class)
        .priority(100)
        .stickyness(30)
        .where((bot, target) -> bot.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(CaptureZoneComponent.class).teamId == bot.get(PlayerComponent.class).teamId);

    public static AiObjective CAPTURE_ENEMY_FLAG = AiObjective
        .targetClasses(FlagComponent.class)
        .closeRangePriority(50)
        .longRangePriority(10)
        .stickyness(10)
        .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> !target.get(FlagComponent.class).isStolen)
        .where((bot, target) -> target.get(FlagComponent.class).teamId != bot.get(PlayerComponent.class).teamId);

    public static AiObjective DEFEND_ALLIED_BASE = AiObjective
        .targetClasses(DefenseSpotComponent.class)
        .priority(10)
        .stickyness(10)
        .where((bot, target) -> bot.get(PlayerComponent.class).teamId == target.get(DefenseSpotComponent.class).teamId)
        .where((bot, target) -> target.get(DefenseSpotComponent.class).occupantId == null || target.get(DefenseSpotComponent.class).occupantId == bot.forceId());

    public static AiObjective DEFEND_ALLIED_FLAG_CARRIERS_OBJECTIVE = AiObjective
        .targetClasses(FlagCarrierComponent.class)
        .closeRangePriority(80)
        .longRangePriority(60)
        .stickyness(10)
        .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId);

    public static AiObjective RESCUE_ALLIED_FLAG_OBJECTIVE = AiObjective
        .targetClasses(FlagComponent.class)
        .closeRangePriority(100)
        .longRangePriority(80)
        .stickyness(10)
        .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(FlagComponent.class).isStolen)
        .where((bot, target) -> target.get(FlagComponent.class).carriedById == null)
        .where((bot, target) -> target.get(FlagComponent.class).teamId == bot.get(PlayerComponent.class).teamId);

}
