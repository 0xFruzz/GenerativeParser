package ru.fruzz.generativeParser.permutation;

import org.junit.jupiter.api.Test;
import ru.fruzz.generativeParser.token.Token;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:24
 * @project GenerativeParser🥀
 */
class Xoshiro256PermutationStrategyTest {

    private final Xoshiro256PermutationStrategy strategy = new Xoshiro256PermutationStrategy();

    @Test
    void sameTokenProducesSamePermutation() {
        Token token = Token.of("seed-value");
        int[] a = strategy.permutationFor(token, 32);
        int[] b = strategy.permutationFor(token, 32);
        assertArrayEquals(a, b);
    }

    @Test
    void permutationIsValidBijection() {
        int[] p = strategy.permutationFor(Token.of("any"), 256);
        Set<Integer> seen = new HashSet<>();
        for (int v : p) {
            assertTrue(v >= 0 && v < 256);
            assertTrue(seen.add(v), "duplicate index: " + v);
        }
        assertEquals(256, seen.size());
    }

    @Test
    void differentTokensProduceDifferentPermutations() {
        int[] a = strategy.permutationFor(Token.of("A"), 64);
        int[] b = strategy.permutationFor(Token.of("B"), 64);
        assertFalse(Arrays.equals(a, b));
    }

    @Test
    void zeroAndOneLengthAreIdentity() {
        assertArrayEquals(new int[0], strategy.permutationFor(Token.of("t"), 0));
        assertArrayEquals(new int[] {0}, strategy.permutationFor(Token.of("t"), 1));
    }

    @Test
    void singleCharTokenChangeReshufflesPermutation() {
        int[] a = strategy.permutationFor(Token.of("token-a"), 128);
        int[] b = strategy.permutationFor(Token.of("token-b"), 128);
        assertFalse(Arrays.equals(a, b));
    }
}
