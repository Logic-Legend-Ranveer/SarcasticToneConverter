package com.sarcastictoneconverter;

/**
 * Text conversion engine.
 * Converts alphabetic characters to alternating-case sarcastic tone ("hElLo WoRlD").
 */
public final class SarcasticToneTranslator {

    private SarcasticToneTranslator() {
    }

    /**
     * Converts {@code input} to alternating case (lowercase on even letter indices,
     * uppercase on odd letter indices, e.g. "Hello World" -> "hElLo WoRlD"),
     * while preserving all whitespace, punctuation, and numbers.
     *
     * @param input the raw highlighted text
     * @return the converted text, or {@code input} unchanged if null or empty
     */
    public static String toSarcasticTone(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        StringBuilder result = new StringBuilder(input.length());
        int letterIndex = 0;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (Character.isLetter(c)) {
                result.append((letterIndex % 2 == 0)
                        ? Character.toLowerCase(c)
                        : Character.toUpperCase(c));
                letterIndex++;
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }
}
