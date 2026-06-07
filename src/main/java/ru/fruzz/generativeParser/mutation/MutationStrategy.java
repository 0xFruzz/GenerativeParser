package ru.fruzz.generativeParser.mutation;

import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:11
 * @project GenerativeParser🥀
 */
public interface MutationStrategy {
    String mutate(Token token, byte[] linear);
    byte[] demutate(Token token, String stream);
}
