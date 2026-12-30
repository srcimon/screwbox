package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.List;

public class NameGenerator {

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
        //TODO validate length of names?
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
        var ngrams = splitNgrams(n);//TODO use Caching
        return "";
    }

    public static void main(String[] args) {
        var gen = new NameGenerator(List.of("Aragon"));
        gen.generateN3();
    }

    private List<String> splitNgrams(final int n) {
        final List<String> ngrams = new ArrayList<>();

        for (final var name : knowledgeBase) {
            var fullname = "^".repeat(n - 1) + name + "$";
            int index = 0;
            while (index < fullname.length() - n + 1) {
                ngrams.add(fullname.substring(index, index + n).toLowerCase());
                index++;
            }
        }

        ngrams.forEach(System.out::println);
        return ngrams;
    }

}
