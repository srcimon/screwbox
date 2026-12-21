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
import static org.assertj.core.data.Percentage.withPercentage;

class VectorTest {

    @Test
    void random_range_returnsVectorWithLenghtInRange() {
        assertThat(Vector.random(10, 20).length()).isBetween(10.0, 20.0);
    }

    @Test
    void random_twoCalls_returnsDifferentVectors() {
        assertThat(Vector.random(20)).isNotEqualTo(Vector.random(20));
    }

    @Test
    void random_length40_hasLength40() {
        assertThat(Vector.random(40).length()).isEqualTo(40, offset(0.01));
    }

    @Test
    void isZero_noLength_isTrue() {
        assertThat($(0, 0).isZero()).isTrue();
        assertThat(Vector.zero().isZero()).isTrue();
    }

    @Test
    void isZero_hasLength_isFalse() {
        assertThat($(0.1, 0).isZero()).isFalse();
        assertThat(Vector.zero().addY(2).isZero()).isFalse();
    }

    @Test
    void zero_returnsNullVector() {
        assertThat(Vector.zero()).isEqualTo($(0, 0));
    }

    @Test
    void addX_addsX() {
        Vector vector = $(4, 6);

        Vector result = vector.addX(2.5);

        assertThat(result).isEqualTo($(6.5, 6));
    }

    @Test
    void addY_addsY() {
        Vector vector = $(4, 6);

        Vector result = vector.addY(2.5);

        assertThat(result).isEqualTo($(4, 8.5));
    }

    @Test
    void add_addsXandYcomponents() {
        Vector other = $(2.5, -1.1);
        Vector vector = $(4, 6);

        Vector result = vector.add(other);

        assertThat(result).isEqualTo($(6.5, 4.9));
    }

    @Test
    void toString_returnsReadableVector() {
        String result = $(2, -4.12395).toString();

        assertThat(result).isEqualTo("Vector [x=2.00, y=-4.12]");
    }

    @Test
    void equals_vectorsHaveDifferentValues_isFalse() {
        Vector positionOne = $(2, 1);
        Vector positionTwo = $(5, 1);

        assertThat(positionOne).isNotEqualTo(positionTwo);
    }

    @Test
    void equals_vectorsHaveSameValues_isTrue() {
        Vector positionOne = $(1, 134);
        Vector positionTwo = $(1, 134);

        assertThat(positionOne).isEqualTo(positionTwo);
    }

    @Test
    void multiply_multipliesOriginalVector() {
        Vector original = $(10, -4);

        Vector product = original.multiply(-2);

        assertThat(product).isEqualTo($(-20, 8));
    }

    @Test
    void x_returnsVectorWithXComponentOnly() {
        Vector vector = Vector.x(20);

        assertThat(vector).isEqualTo($(20, 0));
    }

    @Test
    void y_returnsVectorWithYComponentOnly() {
        Vector vector = Vector.y(20);

        assertThat(vector).isEqualTo($(0, 20));
    }

    @Test
    void distance_noLength_returnsZero() {
        Vector from = $(2, 2);
        Vector to = $(2, 2);

        assertThat(from.distance(to)).isZero();
    }

    @Test
    void distanceSquared_differentPoints_returnsLength() {
        Vector from = $(2, 2);
        Vector to = $(20, 2);

        assertThat(from.distanceSquared(to)).isEqualTo(324.0);
    }

    @Test
    void distanceSquared_noLength_returnsZero() {
        Vector from = $(2, 2);
        Vector to = $(2, 2);

        assertThat(from.distanceSquared(to)).isZero();
    }

    @Test
    void distance_differentPoints_returnsLength() {
        Vector from = $(2, 2);
        Vector to = $(20, 2);

        assertThat(from.distance(to)).isEqualTo(18.0);
    }

    @Test
    void invert_invetsXAndYCoodinates() {
        Vector position = $(10, 5);

        Vector result = position.invert();

        assertThat(result).isEqualTo($(-10, -5));
    }

    @Test
    void invertX_invertsXCoordinate() {
        Vector position = $(10, 5);

        Vector result = position.invertX();

        assertThat(result).isEqualTo($(-10, 5));
    }

    @Test
    void invertY_invertsYCoordinate() {
        Vector position = $(10, 5);

        Vector result = position.invertY();

        assertThat(result).isEqualTo($(10, -5));
    }

    @Test
    void subtract_substractsOtherVector() {
        Vector original = $(20, 12);

        Vector result = original.subtract($(4, 2));

        assertThat(result).isEqualTo($(16, 10));
    }

    @Test
    void hashcode_calculatesHashCode() {
        Vector aVector = $(20, 12);
        Vector anotherVector = $(12, 20);

        assertThat(aVector.hashCode()).isEqualTo(108266433);
        assertThat(aVector).doesNotHaveSameHashCodeAs(anotherVector);
    }

    @Test
    void equals_same_isTrue() {
        assertThat($(20, 12)).isEqualTo($(20, 12));
    }

    @Test
    void equals_different_isFalse() {
        assertThat($(20, 12)).isNotEqualTo($(12, 20));
    }

    @Test
    void length_lengthZero_returnsZero() {
        Vector vector = $(2, 9);
        Vector adjusted = vector.length(0);

        assertThat(adjusted).isEqualTo(Vector.zero());
        assertThat(adjusted.length()).isZero();
    }

    @Test
    void length_negativeLength_throwsException() {
        Vector vector = $(2, 9);

        assertThatThrownBy(() -> vector.length(-4))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("length must be positive (actual value: -4.0)");
    }

    @Test
    void length_zeroVector_returnsUnchangedVector() {
        Vector result = Vector.zero().length(40);

        assertThat(result).isEqualTo(Vector.zero());
    }

    @Test
    void length_lengthGiven_returnsVectorWithNewLength() {
        Vector adjusted = $(2, 9).length(4);

        assertThat(adjusted.x()).isCloseTo(0.867, withPercentage(0.1));
        assertThat(adjusted.y()).isCloseTo(3.904, withPercentage(0.1));
        assertThat(adjusted.length()).isEqualTo(4);
    }

    @Test
    void nearest_othersIsEmpty_isNull() {
        assertThat($(10, 5).nearestOf(emptyList())).isNull();
    }

    @Test
    void nearest_onlyOneEntry_isEntry() {
        List<Vector> others = List.of($(3, 2));

        assertThat($(2, 4).nearestOf(others)).isEqualTo($(3, 2));
    }

    @Test
    void nearest_multipleEntries_findsNearest() {
        List<Vector> others = List.of($(0, 0), $(200, 400), $(3, 2), $(19, 22));

        assertThat($(2, 4).nearestOf(others)).isEqualTo($(3, 2));
    }

    @Test
    void replaceX_newX_returnsSameY() {
        assertThat($(2, 9).replaceX(3)).isEqualTo($(3, 9));
    }

    @Test
    void replaceY_newY_returnsSameX() {
        assertThat($(2, 9).replaceY(3)).isEqualTo($(2, 3));
    }

    @Test
    void snap_outOfGrids_snapsToGrid() {
        assertThat($(2, 4).snap(4)).isEqualTo($(0, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "0,2,4",
        "2,1.11,2.21",
        "8,0,0",
        "1,1.55,3.1",
        "-1,2.45,4.89"})
    void reduce_multipleValues_reducesLength(double reduce, double x, double y) {
        Vector result = $(2, 4).reduce(reduce);

        assertThat(result.x()).isEqualTo(x, offset(0.01));
        assertThat(result.y()).isEqualTo(y, offset(0.01));
    }

    @Test
    void limit_lengthBelowMaximum_doesNotChangeVector() {
        assertThat($(3, 9).limit(100)).isEqualTo($(3, 9));
    }

    @Test
    void limit_lengthExceedsMaximum_reducesLength() {
        Vector result = $(200, 50).limit(100);

        assertThat(result.x()).isEqualTo(97.01, offset(0.01));
        assertThat(result.y()).isEqualTo(24.25, offset(0.01));
        assertThat(result.length()).isEqualTo(100);
    }

    @Test
    void isSameAs_same_isTrueAs() {
        assertThat($(40, 10).isSameAs($(40, 10))).isTrue();
    }

    @Test
    void isSameAs_distinctX_isFalseAs() {
        assertThat($(40, 10).isSameAs($(-40, 10))).isFalse();
    }

    @Test
    void isSameAs_distinctY_isFalseAs() {
        assertThat($(40, 10).isSameAs($(40, 2))).isFalse();
    }

    @Test
    void normalize_hasLength_hasLengthOne() {
        Vector normalize = $(40, 10).normalize();
        assertThat(normalize.x()).isEqualTo(0.97, offset(0.01));
        assertThat(normalize.y()).isEqualTo(0.24, offset(0.01));

        assertThat(normalize.length()).isOne();
    }

    @Test
    void divide_validInput_returnsDivided() {
        Vector divided = $(4, -2);
        assertThat(divided.divide(2)).isEqualTo($(2, -1));
    }

    @Test
    void dotProduct_positiveVectorValues_isPositve() {
        var dotProduct = $(14, 2).dotProduct($(19, 5));
        assertThat(dotProduct).isEqualTo(276.0);
    }

    @Test
    void normalizedDotProduct_sameDirection_isOne() {
        var dotProduct = $(10, 5).normalizedDotProduct($(20, 10));
        assertThat(dotProduct).isEqualTo(1.0, offset(0.01));
    }

    @Test
    void normalizedDotProduct_oppositeDirection_isNegativeOne() {
        var dotProduct = $(10, -5).normalizedDotProduct($(-20, 10));
        assertThat(dotProduct).isEqualTo(-1.0, offset(0.01));
    }

    @Test
    void normalizedDotProduct_perpendiculrar_isZero() {
        var dotProduct = $(10, 0).normalizedDotProduct($(0, 80));
        assertThat(dotProduct).isEqualTo(0.0, offset(0.01));
    }

    @Test
    void lerp_maxProgress_isTarget() {
        Vector result = $(4, -2).lerp($(20, 10), Percent.max());
        assertThat(result).isEqualTo($(20, 10));
    }

    @Test
    void lerp_someProgres_movesTowardsTarget() {
        Vector result = $(4, -2).lerp($(20, 10), Percent.of(0.4));
        assertThat(result).isEqualTo($(10.4, 2.8));
    }

    @Test
    void advance_positiveStep_movesTowardsTarget() {
        Vector result = $(4, -2).advance($(20, 10), 10);
        assertThat(result).isEqualTo($(12, 4));
    }

    @Test
    void advance_stepGreaterThanDistance_isTarget() {
        Vector target = $(20, 10);
        Vector result = $(4, -2).advance(target, 100);
        assertThat(result).isEqualTo(target);
    }

    @Test
    void advance_stepIsZero_isStart() {
        Vector start = $(4, -2);
        Vector result = start.advance($(20, 10), 0);
        assertThat(result).isEqualTo(start);
    }

    @Test
    void advance_negativeStep_movesAwayFromTarget() {
        Vector start = $(4, -2);
        Vector result = start.advance($(20, 10), -10);
        assertThat(result).isEqualTo($(-4, -8));
    }

    @Test
    void clampDistance_biggerDistanceThanSpecified_movesOtherInwards() {
        Vector result = $(4, -2).clampDistance($(40, -2), 30);
        assertThat(result).isEqualTo($(34, -2));
    }

    @Test
    void clampDistance_negativeDistance_throwsException() {
        Vector result = $(4, -2);
        Vector other = $(22, -2);

        assertThatThrownBy(() -> result.clampDistance(other, -1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("distance must be positive (actual value: -1.0)");
    }

    @Test
    void clampDistance_samePosition_returnsNormal() {
        Vector result = $(4, -2);

        assertThat(result.clampDistance(result, 8)).isEqualTo($(4, -10));
    }
}
