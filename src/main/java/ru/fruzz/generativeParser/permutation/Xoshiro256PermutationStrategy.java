package ru.fruzz.generativeParser.permutation;

import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:06
 * @project GenerativeParser🥀
 */
public class Xoshiro256PermutationStrategy implements PermutationStrategy {

    private static final long PURPOSE_SALT = 0x5045524D53454544L;

    @Override
    public int[] permutationFor(Token token, int length) {
        int[] permutation = new int[length];
        for (int i = 0; i < length; i++) {
            permutation[i] = i;
        }
        if (length < 2) {
            return permutation;
        }

        Xoshiro256StarStar rng = Xoshiro256StarStar.seeded(token, PURPOSE_SALT);
        for (int i = length - 1; i > 0; i--) {
            int j = rng.nextIntBounded(i + 1);
            int tmp = permutation[i];
            permutation[i] = permutation[j];
            permutation[j] = tmp;
        }
        return permutation;
    }
}
