package dev.screwbox.core.utils;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Utils to help you with texts.
 */
public class TextUtil {

    private TextUtil() {
    }

    /**
     * Wraps text lines at a certain line length. Tries to avoid to split words.
     */
    public static List<String> lineWrap(final String text, final int maxCharacters) {
        requireNonNull(text, "text must not be null");
        Validate.positive(maxCharacters, "line length must be positive");

        if (text.length() <= maxCharacters) {
            return List.of(text);
        }

        final var lines = new ArrayList<String>();
        int processed = 0;
        while (processed < text.length()) {
            int latestLineEnd = Math.min(processed + maxCharacters, text.length());
            int betterEnd = latestLineEnd;
            while (betterEnd < text.length() && betterEnd > processed + 1 && text.charAt(betterEnd) != ' ') {
                betterEnd--;
            }
            var optimizedLineEnd = betterEnd == processed + 1 ? latestLineEnd : betterEnd;
            String substring = text.substring(processed, optimizedLineEnd);
            lines.add(substring.trim());
            processed += substring.length();
            if (processed < text.length() && text.charAt(processed) == ' ') {
                processed++;
            }
        }

        return lines;
    }

    /**
     * Capitalizes the first character and changes everything else to lower case.
     *
     * @since 3.45.0
     */
    public static String capitalizeFirstRestLower(final String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        final char[] chars = value.toCharArray();
        chars[0] = Character.toUpperCase(chars[0]);
        for (int i = 1; i < chars.length; i++) {
            chars[i] = Character.toLowerCase(chars[i]);
        }

        return new String(chars);
    }
}
