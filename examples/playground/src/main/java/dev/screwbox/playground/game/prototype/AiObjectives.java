package dev.screwbox.playground.game.prototype;

import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.assets.AssetBundle;
import dev.screwbox.core.environment.Archetype;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.playground.game.gamemodes.ctf.CaptureZoneComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagCarrierComponent;
import dev.screwbox.playground.game.gamemodes.ctf.FlagComponent;
import dev.screwbox.playground.game.teams.PlayerComponent;
import dev.screwbox.playground.game.teams.ai.DefenseSpotComponent;
import dev.screwbox.playground.game.teams.health.HealthComponent;

import static dev.screwbox.playground.game.prototype.AiObjective.targetClasses;

public enum AiObjectives implements AssetBundle<AiObjective> {

    ATTACK_ENEMY_FLAG_CARRIER(targetClasses(FlagCarrierComponent.class)
        .closeRangePriority(80)
        .longRangePriority(60)
        .stickyness(10)
        .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId)),

    ATTACK_NEARBY_WOUNDED_ENEMY(targetClasses(PlayerComponent.class, HealthComponent.class)
        .closeRangePriority(20)
        .longRangePriority(0)
        .stickyness(30)
        .where((bot, target) -> target.get(HealthComponent.class).health.value() <= 0.3)
        .where((bot, target) -> target.get(PlayerComponent.class).teamId != bot.get(PlayerComponent.class).teamId)),

    BRING_ENEMY_FLAG_HOME(targetClasses(CaptureZoneComponent.class)
        .priority(100)
        .stickyness(30)
        .where((bot, target) -> bot.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(CaptureZoneComponent.class).teamId == bot.get(PlayerComponent.class).teamId)),

    CAPTURE_ENEMY_FLAG(targetClasses(FlagComponent.class)
        .closeRangePriority(50)
        .longRangePriority(10)
        .stickyness(10)
        .where((bot, target) -> !bot.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> !target.get(FlagComponent.class).isStolen)
        .where((bot, target) -> target.get(FlagComponent.class).teamId != bot.get(PlayerComponent.class).teamId)),

    DEFEND_ALLIED_BASE_OBJECTIVE(targetClasses(DefenseSpotComponent.class)
        .priority(10)
        .stickyness(10)
        .where((bot, target) -> bot.get(PlayerComponent.class).teamId == target.get(DefenseSpotComponent.class).teamId)
        .where((bot, target) -> target.get(DefenseSpotComponent.class).occupantId == null || target.get(DefenseSpotComponent.class).occupantId == bot.forceId())),

    DEFEND_ALLIED_FLAG_CARRIER_OBJECTIVE(targetClasses(FlagCarrierComponent.class)
        .closeRangePriority(80)
        .longRangePriority(60)
        .stickyness(10)
        .where((bot, target) -> target.hasComponent(FlagCarrierComponent.class))
        .where((bot, target) -> target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId)
    )


    ;

//    public class DefendAlliedFlagCarrierObjective implements AiObjective {
//
//        private static final Archetype FLAG_CARRIERS = Archetype.ofSpacial(FlagCarrierComponent.class);
//
//        @Override
//        public Archetype candidateIdentifier() {
//            return FLAG_CARRIERS;
//        }
//
//        @Override
//        public boolean matches(Entity bot, Entity target) {
//            return target.hasComponent(FlagCarrierComponent.class)
//                   && target.get(PlayerComponent.class).teamId == bot.get(PlayerComponent.class).teamId;
//        }
//
//        @Override
//        public int priority(boolean isNearby) {
//            return isNearby ? 80 : 60;
//        }
//
//        @Override
//        public int stickynessBonus() {
//            return 10;
//        }
//    }

    private final AiObjective objective;

    AiObjectives(final AiObjective objective) {
        this.objective = objective;
    }

    @Override
    public Asset<AiObjective> asset() {
        return Asset.asset(() -> objective);
    }
}
