package ru.fruzz.generativeParser.permutation;

import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:19
 * @project GenerativeParser🥀
 */
public interface PermutationStrategy {

    int[] permutationFor(Token token, int length);
}
