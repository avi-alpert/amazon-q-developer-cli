package com.amazon.qdeveloper.cli.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link StringUtils}.
 */
@DisplayName("StringUtils Tests")
class StringUtilsTest {

    @Nested
    @DisplayName("isEmpty tests")
    class IsEmptyTests {

        @Test
        @DisplayName("should return true for null string")
        void shouldReturnTrueForNull() {
            assertTrue(StringUtils.isEmpty(null));
        }

        @Test
        @DisplayName("should return true for empty string")
        void shouldReturnTrueForEmptyString() {
            assertTrue(StringUtils.isEmpty(""));
        }

        @Test
        @DisplayName("should return false for non-empty string")
        void shouldReturnFalseForNonEmptyString() {
            assertFalse(StringUtils.isEmpty("hello"));
        }

        @Test
        @DisplayName("should return false for whitespace-only string")
        void shouldReturnFalseForWhitespace() {
            assertFalse(StringUtils.isEmpty("   "));
        }
    }

    @Nested
    @DisplayName("isBlank tests")
    class IsBlankTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n", "  \t\n  "})
        @DisplayName("should return true for blank strings")
        void shouldReturnTrueForBlankStrings(String input) {
            assertTrue(StringUtils.isBlank(input));
        }

        @ParameterizedTest
        @ValueSource(strings = {"a", " a ", "hello world"})
        @DisplayName("should return false for non-blank strings")
        void shouldReturnFalseForNonBlankStrings(String input) {
            assertFalse(StringUtils.isBlank(input));
        }
    }

    @Nested
    @DisplayName("truncate tests")
    class TruncateTests {

        @Test
        @DisplayName("should return null for null input")
        void shouldReturnNullForNullInput() {
            assertNull(StringUtils.truncate(null, 10));
        }

        @Test
        @DisplayName("should return original string if shorter than maxLength")
        void shouldReturnOriginalIfShorter() {
            assertEquals("hello", StringUtils.truncate("hello", 10));
        }

        @Test
        @DisplayName("should return original string if equal to maxLength")
        void shouldReturnOriginalIfEqual() {
            assertEquals("hello", StringUtils.truncate("hello", 5));
        }

        @Test
        @DisplayName("should truncate and append ellipsis if longer than maxLength")
        void shouldTruncateIfLonger() {
            assertEquals("hel...", StringUtils.truncate("hello world", 6));
        }

        @ParameterizedTest
        @CsvSource({
            "'hello world', 10, 'hello w...'",
            "'amazon q developer', 15, 'amazon q dev...'",
            "'test', 4, 'test'"
        })
        @DisplayName("should truncate correctly for various inputs")
        void shouldTruncateCorrectly(String input, int maxLength, String expected) {
            assertEquals(expected, StringUtils.truncate(input, maxLength));
        }

        @Test
        @DisplayName("should throw exception if maxLength is less than 3")
        void shouldThrowExceptionForSmallMaxLength() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> StringUtils.truncate("hello", 2)
            );
            assertEquals("maxLength must be at least 3", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("capitalize tests")
    class CapitalizeTests {

        @Test
        @DisplayName("should return null for null input")
        void shouldReturnNullForNullInput() {
            assertNull(StringUtils.capitalize(null));
        }

        @Test
        @DisplayName("should return empty string for empty input")
        void shouldReturnEmptyForEmptyInput() {
            assertEquals("", StringUtils.capitalize(""));
        }

        @Test
        @DisplayName("should capitalize first letter")
        void shouldCapitalizeFirstLetter() {
            assertEquals("Hello", StringUtils.capitalize("hello"));
        }

        @Test
        @DisplayName("should not change already capitalized string")
        void shouldNotChangeCapitalizedString() {
            assertEquals("Hello", StringUtils.capitalize("Hello"));
        }

        @Test
        @DisplayName("should handle single character")
        void shouldHandleSingleCharacter() {
            assertEquals("A", StringUtils.capitalize("a"));
        }
    }

    @Nested
    @DisplayName("reverse tests")
    class ReverseTests {

        @Test
        @DisplayName("should return null for null input")
        void shouldReturnNullForNullInput() {
            assertNull(StringUtils.reverse(null));
        }

        @Test
        @DisplayName("should return empty string for empty input")
        void shouldReturnEmptyForEmptyInput() {
            assertEquals("", StringUtils.reverse(""));
        }

        @Test
        @DisplayName("should reverse string correctly")
        void shouldReverseCorrectly() {
            assertEquals("olleh", StringUtils.reverse("hello"));
        }

        @Test
        @DisplayName("should handle palindrome")
        void shouldHandlePalindrome() {
            assertEquals("radar", StringUtils.reverse("radar"));
        }

        @Test
        @DisplayName("should reverse string with spaces")
        void shouldReverseStringWithSpaces() {
            assertEquals("dlrow olleh", StringUtils.reverse("hello world"));
        }
    }
}
