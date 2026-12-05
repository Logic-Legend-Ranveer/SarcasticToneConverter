package com.piglatinconverter;

/**
 * Standalone verification suite for {@link PigLatinTranslator}.
 */
public final class PigLatinTranslatorTest {

    public static void main(String[] args) {
        assertEquals("hElLo WoRlD", PigLatinTranslator.toPigLatin("Hello World"), "basic alternating case");
        assertEquals("hElLo, WoRlD!", PigLatinTranslator.toPigLatin("Hello, world!"), "punctuation preserved");
        assertEquals("  hElLo\t\n  WoRlD!  ", PigLatinTranslator.toPigLatin("  HELLO\t\n  WORLD!  "), "whitespace and uppercase input");
        assertEquals("tEsT123cAsE", PigLatinTranslator.toPigLatin("test123case"), "digits do not reset letter alternation");
        assertEquals("123 + 456 = 579.", PigLatinTranslator.toPigLatin("123 + 456 = 579."), "numbers and symbols untouched");
        assertEquals("", PigLatinTranslator.toPigLatin(""), "empty string");
        assertEquals(null, PigLatinTranslator.toPigLatin(null), "null input");

        System.out.println("All PigLatinTranslatorTest assertions passed.");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(
                    "Test failed [" + label + "]: expected <" + expected + "> but got <" + actual + ">");
        }
    }
}
