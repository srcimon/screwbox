package dev.screwbox.core.utils;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ListUtilTest {

    @Test
    void merge_listContainsDuplicates_removesDuplicates() {
        var male = List.of("Andreas", "Andrea");
        var female = List.of("Kathrin", "Andrea");

        var merged = ListUtil.merge(male, female);

        assertThat(merged)
            .contains("Andreas", "Andrea", "Kathrin")
            .hasSize(3);
    }

    @Test
    void merge_firstIsEmpty_returnsSecond() {
        var male = List.of("Andreas", "Andrea");

        var merged = ListUtil.merge(emptyList(), male);

        assertThat(merged).isEqualTo(male);
    }

    @Test
    void merge_secondIsEmpty_returnsSecond() {
        var female = List.of("Kathrin", "Andrea");

        var merged = ListUtil.merge(female, emptyList());

        assertThat(merged).isEqualTo(female);
    }

    @Test
    void pickRandom_listIsEmpty_throwsException() {
        var strings = new ArrayList<>();

        assertThatThrownBy(() -> ListUtil.pickRandom(strings))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("list must not be empty");
    }

    @Test
    void pickRandom_listHasEntries_returnsEntry() {
        var strings = List.of("one", "two", "three");

        var result = ListUtil.pickRandom(strings);

        assertThat(result).isIn("one", "two", "three");
    }

    @Test
    void pickRandom_multipleItemsGiven_returnsEntry() {
        var result = ListUtil.pickRandom("one", "two", "three");

        assertThat(result).isIn("one", "two", "three");
    }

    @Test
    void containsDuplicates_noDuplicates_isFalse() {
        boolean containsDuplicates = ListUtil.containsDuplicates(List.of("A", "X", "a"));
        assertThat(containsDuplicates).isFalse();
    }

    @Test
    void containsDuplicates_duplicates_isTrue() {
        boolean containsDuplicates = ListUtil.containsDuplicates(List.of("A", "X", "a", "X"));
        assertThat(containsDuplicates).isTrue();
    }

    @Test
    void combine_emptyList_returnsSingleItemList() {
        var list = ListUtil.combine(emptyList(), "item");
        assertThat(list).containsExactly("item");
    }

    @Test
    void combine_twoItemList_returnsThreeItemList() {
        var list = ListUtil.combine(List.of("first", "second"), "third");
        assertThat(list).containsExactly("first", "second", "third");
    }

    @Test
    void toIntArray_listWithEntries_returnsFilledArray() {
        var array = ListUtil.toIntArray(List.of(4, 1, 4, 5, 124, 5, 234, 1, -1414, 14, 141, 4144));
        assertThat(array).containsExactly(4, 1, 4, 5, 124, 5, 234, 1, -1414, 14, 141, 4144);
    }

    @Test
    void toIntArray_emptyList_returnsEmptyArray() {
        var array = ListUtil.toIntArray(emptyList());
        assertThat(array).isEmpty();
    }

    @Test
    void emptyWhenNull_null_isEmpty() {
        assertThat(ListUtil.emptyWhenNull(null)).isEmpty();
    }

    @Test
    void emptyWhenNull_listHasEntries_returnsEntries() {
        assertThat(ListUtil.emptyWhenNull(List.of("A", "B"))).containsExactly("A", "B");
    }
}
