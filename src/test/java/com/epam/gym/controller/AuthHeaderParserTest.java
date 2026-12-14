package com.epam.gym.controller;

import com.epam.gym.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class AuthHeaderParserTest {

    private static String basic(String value) {
        return "Basic " + Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void parse_shouldKeepColonsInPassword() {
        AuthHeaderParser.AuthCredentials credentials = AuthHeaderParser.parse(basic("A.B:pa:ss"));

        assertEquals("A.B", credentials.username());
        assertEquals("pa:ss", credentials.password());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Bearer token", "Basic !!!"})
    void parse_shouldRejectInvalidHeader(String header) {
        assertThrows(AuthenticationException.class, () -> AuthHeaderParser.parse(header));
    }

    @ParameterizedTest
    @ValueSource(strings = {"nocolon", ":password"})
    void parse_shouldRejectInvalidCredentials(String value) {
        String header = basic(value);

        assertThrows(AuthenticationException.class, () -> AuthHeaderParser.parse(header));
    }
}
