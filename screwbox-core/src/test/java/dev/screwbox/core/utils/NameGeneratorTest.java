package dev.screwbox.core.utils;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class NameGeneratorTest {

    @Test
    void nextName_specifiedRange_createsUniqueNamesWithinRange() {
        var nameGenerator = NameGenerator.creativityHigh().learnSpaceNames();

        Set<String> names = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            String name = nameGenerator.nextName(2, 3);
            assertThat(name).hasSizeBetween(2, 3);
            names.add(name);
        }
        assertThat(names).hasSize(10);
        assertThat(nameGenerator.dictionary()).doesNotContainAnyElementsOf(names);
    }

    @Test
    void dictionary_allDictionariesAndCustomWordsLearned_containsAllWords() {
        var nameGenerator = NameGenerator.creativityLow()
            .lernGermanModernMaleNames()
            .lernGermanModernFemaleNames()
            .learnBritishModernNames()
            .learnSpaceNames()
            .learn("Ekrem");


        assertThat(nameGenerator.dictionary()).hasSize(398).contains("Ekrem");

    }
}
