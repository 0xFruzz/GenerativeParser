package ru.fruzz.generativeParser.mask.impl;

import ru.fruzz.generativeParser.mask.XorMaskStrategy;
import ru.fruzz.generativeParser.permutation.Xoshiro256StarStar;
import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:08
 * @project GenerativeParser🥀
 */
public class Xoshiro256XorMaskStrategy implements XorMaskStrategy {

    private static final long PURPOSE_SALT = 0x584F525354524D5FL;

    @Override
    public byte[] mask(Token token, int length) {
        byte[] out = new byte[length];
        if (length == 0) {
            return out;
        }
        Xoshiro256StarStar rng = Xoshiro256StarStar.seeded(token, PURPOSE_SALT);
        for (int i = 0; i < length; i++) {
            out[i] = rng.nextByte();
        }
        return out;
    }
}
