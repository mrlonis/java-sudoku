package com.mrlonis;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class PuzzleFixtures {
    private PuzzleFixtures() {}

    static String readFixture(String name) throws IOException {
        try (InputStream input = PuzzleFixtures.class.getResourceAsStream("/puzzles/" + name)) {
            assertNotNull(input, name);
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
