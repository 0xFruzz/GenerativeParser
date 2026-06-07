package ru.fruzz.generativeParser.mutation;

import org.junit.jupiter.api.Test;
import ru.fruzz.generativeParser.codec.HexCodec;
import ru.fruzz.generativeParser.mask.impl.Xoshiro256XorMaskStrategy;
import ru.fruzz.generativeParser.permutation.Xoshiro256PermutationStrategy;
import ru.fruzz.generativeParser.token.Token;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:27
 * @project GenerativeParser🥀
 */
class XorPermuteHexMutationTest {

    private final MutationStrategy mutation = new XorPermuteHexMutation(
            new Xoshiro256XorMaskStrategy(),
            new Xoshiro256PermutationStrategy(),
            new HexCodec());

    @Test
    void mutateThenDemutateRoundTrips() {
        Token token = Token.of("k0nkw4");
        byte[] linear = "Hello, World!".getBytes();
        String mutated = mutation.mutate(token, linear);
        byte[] back = mutation.demutate(token, mutated);
        assertArrayEquals(linear, back);
    }

    @Test
    void outputIsHexAndDoubleLength() {
        byte[] linear = new byte[32];
        String mutated = mutation.mutate(Token.of("t"), linear);
        assertEquals(64, mutated.length());
        assertTrue(mutated.matches("[0-9a-f]+"));
    }

    @Test
    void zeroInputProducesNonZeroOutputBecauseOfXor() {
        String mutated = mutation.mutate(Token.of("t"), new byte[8]);
        boolean allZero = true;
        for (char c : mutated.toCharArray()) {
            if (c != '0') { allZero = false; break; }
        }
        assertFalse(allZero, "XOR mask should leak into the all-zero input");
    }

    @Test
    void differentTokensProduceDifferentMutation() {
        byte[] linear = "same input".getBytes();
        String a = mutation.mutate(Token.of("A"), linear);
        String b = mutation.mutate(Token.of("B"), linear);
        assertNotEquals(a, b);
    }

    @Test
    void wrongTokenDoesNotRecoverInput() {
        byte[] linear = "secret payload".getBytes();
        String mutated = mutation.mutate(Token.of("right"), linear);
        byte[] back = assertDoesNotThrow(() -> mutation.demutate(Token.of("wrong"), mutated));
        assertEquals(linear.length, back.length);
        assertFalse(java.util.Arrays.equals(linear, back));
    }
}
