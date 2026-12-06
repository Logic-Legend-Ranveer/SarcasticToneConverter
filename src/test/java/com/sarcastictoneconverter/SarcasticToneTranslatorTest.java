package com.sarcastictoneconverter;

/**
 * Standalone verification suite for {@link SarcasticToneTranslator}.
 */
public final class SarcasticToneTranslatorTest {

    public static void main(String[] args) {
        assertEquals("hElLo WoRlD", SarcasticToneTranslator.toSarcasticTone("Hello World"), "basic alternating case");
        assertEquals("hElLo, WoRlD!", SarcasticToneTranslator.toSarcasticTone("Hello, world!"), "punctuation preserved");
        assertEquals("  hElLo\t\n  WoRlD!  ", SarcasticToneTranslator.toSarcasticTone("  HELLO\t\n  WORLD!  "), "whitespace and uppercase input");
        assertEquals("tEsT123cAsE", SarcasticToneTranslator.toSarcasticTone("test123case"), "digits do not reset letter alternation");
        assertEquals("123 + 456 = 579.", SarcasticToneTranslator.toSarcasticTone("123 + 456 = 579."), "numbers and symbols untouched");
        assertEquals("", SarcasticToneTranslator.toSarcasticTone(""), "empty string");
        assertEquals(null, SarcasticToneTranslator.toSarcasticTone(null), "null input");

        System.out.println("All SarcasticToneTranslatorTest assertions passed.");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(
                    "Test failed [" + label + "]: expected <" + expected + "> but got <" + actual + ">");
        }
    }
}
