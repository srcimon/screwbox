package dev.screwbox.core.utils;

import dev.screwbox.core.Duration;
import dev.screwbox.core.Time;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NameGeneratorTest {

    @Test
    void nextName_specifiedRange_createsUniqueNamesWithinRange() {

        var nameGenerator = NameGenerator.creativityHigh().learnSpaceNames().learnBritishModernNames();
        Time t = Time.now();//TODO Remove
        Set<String> names = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            String name = nameGenerator.nextName(2, 3);
            assertThat(name).hasSizeBetween(2, 3);
            names.add(name);
        }
        assertThat(names).hasSize(10);
        assertThat(nameGenerator.dictionary()).doesNotContainAnyElementsOf(names);
        System.out.println(Duration.since(t).nanos());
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

    @Test
    void nextName_noWordsLearned_throwsException() {
        var nameGenerator = NameGenerator.creativityHigh();

        assertThatThrownBy(nameGenerator::nextName)
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("could not generate name because dictionary is empty");
    }

    @Test
    void nextName_noPossibleSolution_throwsException() {
        var nameGenerator = NameGenerator.creativityLow().learn("Demo");

        assertThatThrownBy(() -> nameGenerator.nextName(3, 4))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("failed to create name. Please try add more words to dictionary or use reduced context length.");
    }

    @Test
    void nextName_evenWithHighCreativity_firstCharIsAlwaysUpperRestIsLower() {
        var nameGenerator = NameGenerator.creativityHigh()
            .lernGermanModernMaleNames()
            .lernGermanModernFemaleNames();

        var name = nameGenerator.nextName();
        assertThat(name.charAt(0)).isUpperCase();
        assertThat(name.substring(1)).isLowerCase();
    }
}