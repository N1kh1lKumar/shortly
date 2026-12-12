package com.shortly.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;

import org.junit.jupiter.api.Test;

class ShortCodeGeneratorTest {

    private final ShortCodeGenerator generator = new ShortCodeGenerator();

    @Test
    void generatesCodeWithRequestedLength() {
        String code = generator.generate(6, "abc123", new SecureRandom());

        assertEquals(6, code.length());
        assertTrue(code.matches("[abc123]+"));
    }

    @Test
    void rejectsInvalidParameters() {
        SecureRandom random = new SecureRandom();

        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(0, "abc", random));
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(6, "", random));
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(6, "abc", null));
    }
}
