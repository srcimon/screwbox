package dev.screwbox.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static dev.screwbox.core.Vector.$;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.offset;

class LineTest {

    @Test
    void intersections_noOthers_isEmpty() {
        var intersections = Line.between($(10, 10), $(40, 40)).intersections(emptyList());

        assertThat(intersections).isEmpty();
    }

    @Test
    void intersections_someLinesIntersect_returnsPositions() {
        var others = List.of(
            Line.between($(0, 10), $(0, -0)),
            Line.between($(0, 10), $(0, 8)),
            Line.between($(40, 10), $(40, -8)));

        var intersections = Line.between($(0, 0), $(500, 0)).intersections(others);

        assertThat(intersections).containsExactly($(0, 0), $(40, 0));
    }


    @Test
    void intersectionPoint_intersect_returnIntersectionPoint() {
        Vector bird = $(20, 20);
        Vector mole = $(20, -20);
        Line birdMole = Line.between(bird, mole);
        Line horizon = Line.between(Vector.zero(), $(100, 0));

        Vector result = horizon.intersectionPoint(birdMole);

        assertThat(result).isEqualTo($(20, 0));
    }

    @Test
    void intersectionPoint_doesntIntersect_returnsNull() {
        Vector bird = $(20, 20);
        Vector mole = $(20, -20);
        Line birdMole = Line.between(bird, mole);
        Line pole = Line.between(Vector.zero(), $(0, 100));

        Vector result = pole.intersectionPoint(birdMole);

        assertThat(result).isNull();
    }

    @Test
    void intersects_intersects_returnsTrue() {
        Vector bird = $(20, 20);
        Vector mole = $(20, -20);
        Line birdMole = Line.between(bird, mole);
        Line horizon = Line.between(Vector.zero(), $(100, 0));

        var result = horizon.intersects(birdMole);

        assertThat(result).isTrue();
    }

    @Test
    void intersects_doesntIntersect_returnsFalse() {
        Vector bird = $(20, 20);
        Vector mole = $(20, -20);
        Line birdMole = Line.between(bird, mole);
        Line pole = Line.between(Vector.zero(), $(0, 100));

        var result = pole.intersects(birdMole);

        assertThat(result).isFalse();
    }

    @Test
    void normal_returnsNormalOfLine() {
        var result = Line.normal($(20, 10), 40);

        assertThat(result).isEqualTo(Line.between($(20, 10), $(20, 50)));
    }

    @Test
    void middle_validLine_calculatesCenter() {
        var line = Line.between($(30, -5), $(10, 20));

        assertThat(line.center()).isEqualTo($(20, 7.5));
    }

    @Test
    void closestPoint_lineIsPoint_returnsStart() {
        var line = Line.between($(30, -5), $(30, -5));
        Vector closestPoint = line.closestPoint($(499114, -4194));

        assertThat(closestPoint).isEqualTo($(30, -5));
    }

    @Test
    void closestPoint_isNearStart_returnsStart() {
        var line = Line.between($(30, -5), $(430, 45));
        Vector closestPoint = line.closestPoint($(2, 1));

        assertThat(closestPoint).isEqualTo($(30, -5));
    }

    @Test
    void closestPoint_isNearEnd_returnsEnd() {
        var line = Line.between($(30, -5), $(430, 45));
        Vector closestPoint = line.closestPoint($(252234, 1234));

        assertThat(closestPoint).isEqualTo($(430, 45));
    }

    @ParameterizedTest
    @CsvSource({
        "35, 6, 34.61, 10.40",
        "80, -26, 76.49, 14.07"
    })
    void closestPoint_isNearSomePointOnLine_returnsPoint(double x, double y, double resultX, double resultY) {
        var line = Line.between($(30, 10), $(430, 45));
        Vector closestPoint = line.closestPoint($(x, y));

        assertThat(closestPoint.x()).isEqualTo(resultX, offset(0.1));
        assertThat(closestPoint.y()).isEqualTo(resultY, offset(0.1));
    }

    @ParameterizedTest
    @CsvSource({
        "35, 6, 34.61, 10.40",
        "80, -26, 76.49, 14.07"
    })
    void perpendicular_isNearSomePointOnLine_returnsPoint(double x, double y, double resultX, double resultY) {
        var line = Line.between($(30, 10), $(430, 45));
        var perpendicular = line.perpendicular($(x, y));

        assertThat(perpendicular).isPresent();
        assertThat(perpendicular.get().start().x()).isEqualTo(resultX, offset(0.1));
        assertThat(perpendicular.get().start().y()).isEqualTo(resultY, offset(0.1));
        assertThat(perpendicular.get().end()).isEqualTo($(x, y));
    }

    @Test
    void perpendicular_isNearStart_isEmpty() {
        var line = Line.between($(30, -5), $(430, 45));
        var perpendicular = line.perpendicular($(2, 1));

        assertThat(perpendicular).isEmpty();
    }

    @Test
    void perpendicular_isNearEnd_isEmpty() {
        var line = Line.between($(30, -5), $(430, 45));
        var perpendicular = line.perpendicular($(252234, 1234));

        assertThat(perpendicular).isEmpty();
    }

    @Test
    void move_noMotion_isSame() {
        var line = Line.between($(30, -5), $(430, 45));
        assertThat(line.move(Vector.zero())).isEqualTo(line);
    }

    @Test
    void move_someMotion_returnsMovedLine() {
        var line = Line.between($(30, -5), $(430, 45));
        Line moved = line.move($(8, 2));
        assertThat(moved).isEqualTo(Line.between($(38, -3), $(438, 47)));
    }

    @Test
    void length_newLength_returnsLineWithUpdatedLength() {
        var line = Line.between($(30, -5), $(430, 45));
        Line changed = line.length(20);

        assertThat(changed.length()).isEqualTo(20);

        assertThat(changed.start()).isEqualTo($(30, -5));
        assertThat(changed.end().x()).isEqualTo(49.8, offset(0.1));
        assertThat(changed.end().y()).isEqualTo(-2.5, offset(0.1));
    }

    @Test
    void expand_negativeValue_isShorter() {
        var line = Line.between($(30, -5), $(430, 45));
        var shorter = line.expand(-10);

        assertThat(line.length() - shorter.length()).isEqualTo(10, offset(0.1));
        assertThat(Angle.of(line)).isEqualTo(Angle.of(shorter));
    }

    @Test
    void expand_positiveValue_isLonger() {
        var line = Line.between($(30, -5), $(430, 45));
        var shorter = line.expand(45);

        assertThat(line.length() - shorter.length()).isEqualTo(-45, offset(0.1));
        assertThat(Angle.of(line)).isEqualTo(Angle.of(shorter));
    }

    @Test
    void isLeft_pointIsLeft_isTrue() {
        var line = Line.between($(0, 0), $(50, -45));

        assertThat(line.isLeft($(-16, -10))).isTrue();
    }

    @Test
    void isLeft_pointIsRight_isFalse() {
        var line = Line.between($(0, 0), $(50, -45));

        assertThat(line.isLeft($(16, -10))).isFalse();
    }

    @Test
    void isRight_pointIsLeft_isFalse() {
        var line = Line.between($(0, 0), $(50, -45));

        assertThat(line.isRight($(-16, -10))).isFalse();
    }

    @Test
    void isRight_pointIsRight_isTrue() {
        var line = Line.between($(0, 0), $(50, -45));

        assertThat(line.isRight($(16, -10))).isTrue();
    }

    @Test
    void contains_pointOnLine_isTrue() {
        var line = Line.between($(0, 0), $(50, 0));

        assertThat(line.contains($(12, 0))).isTrue();
    }

    @Test
    void contains_pointNextToLine_isFalse() {
        var line = Line.between($(0, 0), $(50, 0));

        assertThat(line.contains($(12, 1))).isFalse();
    }

    @Test
    void bounce_horizontalHitsVertical_isReversed() {
        var horizontal = Line.between($(0, 0), $(50, 0));
        var vertical = Line.between($(0, 0), $(0, 50));

        assertThat(horizontal.bounce(vertical)).isEqualTo(horizontal.reverse());
    }

    @Test
    void bounce_verticalHitsHorizontal_isReversed() {
        var vertical = Line.between($(0, 0), $(0, 50));
        var horizontal = Line.between($(0, 0), $(50, 0));

        assertThat(vertical.bounce(horizontal)).isEqualTo(vertical.reverse());
    }

    @Test
    void bounce_lineBouncesObstacle_resultHasSameLengthAndStartsAtEndOfOriginal() {
        var line = Line.between($(250, -130.94), $(-19.19, 41.39));
        var obstacle = Line.between($(40.10, -10.29), $(140.11, 93.19));

        Line result = line.bounce(obstacle);
        assertThat(result.start()).isEqualTo(line.end());
        assertThat(result.length()).isEqualTo(line.length(), offset(0.01));
        assertThat(result.end().x()).isEqualTo(162.22, offset(0.01));
        assertThat(result.end().y()).isEqualTo(-221.77, offset(0.01));
    }

    @Test
    void bounce_obstacleIsNull_throwsException() {
        var line = Line.between($(250, -130.94), $(-19.19, 41.39));
        assertThatThrownBy(() -> line.bounce(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("obstacle must not be null");
    }

    @Test
    void reverse_reversesStartAndEnd() {
        var line = Line.between($(250, -130.94), $(-19.19, 41.39));
        assertThat(line.reverse()).isEqualTo(Line.between($(-19.19, 41.39), $(250, -130.94)));
    }

    @Test
    void asVector_returnsVectorRepresentation() {
        var line = Line.between($(250, 100), $(300, 0));

        assertThat(line.asVector()).isEqualTo($(50, -100));
    }

    @Test
    void equals_isSame_isTrue() {
        var line = Line.between($(250, -130.94), $(-19.19, 41.39));
        var other = Line.between($(250, -130.94), $(-19.19, 41.39));
        assertThat(line).isEqualTo(other);
    }

    @Test
    void equals_differentPoints_isFalse() {
        var line = Line.between($(250, -130.94), $(-19.19, 41.39));
        var otherStart = Line.between($(250, -130), $(-19.19, 41.39));
        var otherEnd = Line.between($(250, -130.94), $(-1.19, 41.39));

        assertThat(line)
            .isNotEqualTo(otherStart)
            .isNotEqualTo(otherEnd);
    }

    @Test
    void intersectionPoint_horizontalZeroLineEdgeCase_isEndOfRay() {
        var ray = Line.between($(150, 40), $(50, 0));
        var wall = Line.between($(0, 0), $(100, 0));

        assertThat(ray.intersectionPoint(wall)).isEqualTo(ray.end());
    }

    @Test
    void intersects_horizontalZeroLineEdgeCase_isTrue() {
        var ray = Line.between($(150, 40), $(50, 0));
        var wall = Line.between($(0, 0), $(100, 0));

        assertThat(ray.intersects(wall)).isTrue();
    }

    @Test
    void intersectionPoint_verticalZeroLineEdgeCase_isEndOfRay() {
        var ray = Line.between($(-100, 40), $(0, 40));
        var wall = Line.between($(0, 0), $(0, 201));

        assertThat(ray.intersectionPoint(wall)).isNotNull();
    }

    @Test
    void intersects_verticalZeroLineEdgeCase_isTrue() {
        var ray = Line.between($(-100, 40), $(0, 40));
        var wall = Line.between($(0, 0), $(0, 201));

        assertThat(ray.intersects(wall)).isTrue();
    }
}
