package com.epam.gym.util;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CredentialsGeneratorTest {

    private final CredentialsGenerator generator = new CredentialsGenerator();

    @Test
    void generateUsername_shouldTrimNames() {
        assertEquals("John.Doe", generator.generateUsername(" John ", " Doe ", name -> false));
    }

    @Test
    void generateUsername_shouldAddSerialNumberForDuplicates() {
        Set<String> taken = Set.of("John.Doe", "John.Doe1");

        assertEquals("John.Doe2", generator.generateUsername("John", "Doe", taken::contains));
    }

    @Test
    void generatePassword_shouldReturnTenAlphanumericCharacters() {
        assertTrue(generator.generatePassword().matches("[A-Za-z0-9]{10}"));
    }
}
