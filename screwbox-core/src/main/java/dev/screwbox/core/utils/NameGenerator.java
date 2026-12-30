package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.List;

public class NameGenerator {

    //TODO cache ngrams

    private final List<String> knowledgeBase = new ArrayList<>();

    //TODO other constructors
    public static NameGenerator scify() {
        return new NameGenerator(List.of("Voidix", "Xan", "Cygnus", "Pulsar", "Agnox", "Lasor"));
    }

    private NameGenerator(final List<String> names) {
        train(names);
    }

    public void train(String... names) {
        train(List.of(names));
    }

    public void train(List<String> names) {
        knowledgeBase.addAll(names);
    }

    public String generateN2() {
        return generateN(2);
    }

    public String generateN3() {
        return generateN(3);
    }

    public String generateN4() {
        return generateN(4);
    }

    private String generateN(final int n) {

    }
}
