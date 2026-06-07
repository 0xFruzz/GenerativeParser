package ru.fruzz.generativeParser.mask;

import org.junit.jupiter.api.Test;
import ru.fruzz.generativeParser.mask.impl.Xoshiro256XorMaskStrategy;
import ru.fruzz.generativeParser.token.Token;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:25
 * @project GenerativeParser🥀
 */
class Xoshiro256XorMaskStrategyTest {

    private final Xoshiro256XorMaskStrategy strategy = new Xoshiro256XorMaskStrategy();

    @Test
    void sameTokenProducesSameMask() {
        byte[] a = strategy.mask(Token.of("token"), 64);
        byte[] b = strategy.mask(Token.of("token"), 64);
        assertArrayEquals(a, b);
    }

    @Test
    void differentTokensProduceDifferentMasks() {
        byte[] a = strategy.mask(Token.of("A"), 64);
        byte[] b = strategy.mask(Token.of("B"), 64);
        boolean anyDifferent = false;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) { anyDifferent = true; break; }
        }
        assertTrue(anyDifferent);
    }

    @Test
    void zeroLengthReturnsEmpty() {
        assertEquals(0, strategy.mask(Token.of("t"), 0).length);
    }

    @Test
    void maskHasSomeEntropy() {
        byte[] mask = strategy.mask(Token.of("token"), 256);
        byte first = mask[0];
        boolean allSame = true;
        for (byte b : mask) {
            if (b != first) { allSame = false; break; }
        }
        assertFalse(allSame);
    }
}
