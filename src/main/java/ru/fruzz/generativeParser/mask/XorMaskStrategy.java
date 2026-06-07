package ru.fruzz.generativeParser.mask;

import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:07
 * @project GenerativeParser🥀
 */
public interface XorMaskStrategy {
    byte[] mask(Token token, int length);
}
