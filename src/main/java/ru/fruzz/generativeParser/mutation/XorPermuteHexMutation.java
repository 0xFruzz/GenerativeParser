package ru.fruzz.generativeParser.mutation;

import lombok.RequiredArgsConstructor;
import ru.fruzz.generativeParser.codec.HexCodec;
import ru.fruzz.generativeParser.mask.XorMaskStrategy;
import ru.fruzz.generativeParser.permutation.PermutationStrategy;
import ru.fruzz.generativeParser.token.Token;

/**
 * Pipeline: linear bytes → XOR(keystream) → permute(positions) → hex string.
 * Demutate reverses the same steps. Both legs are deterministic per token,
 * so server and client share the same wiring with the same token.
 *
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:12
 * @project GenerativeParser🥀
 */
@RequiredArgsConstructor
public class XorPermuteHexMutation implements MutationStrategy {

    private final XorMaskStrategy xorMaskStrategy;
    private final PermutationStrategy permutationStrategy;
    private final HexCodec hexCodec;

    @Override
    public String mutate(Token token, byte[] linear) {
        int n = linear.length;
        byte[] mask = xorMaskStrategy.mask(token, n);
        int[] permutation = permutationStrategy.permutationFor(token, n);

        byte[] scrambled = new byte[n];
        for (int i = 0; i < n; i++) {
            scrambled[permutation[i]] = (byte) (linear[i] ^ mask[i]);
        }
        return hexCodec.encode(scrambled);
    }

    @Override
    public byte[] demutate(Token token, String stream) {
        byte[] scrambled = hexCodec.decode(stream);
        int n = scrambled.length;
        byte[] mask = xorMaskStrategy.mask(token, n);
        int[] permutation = permutationStrategy.permutationFor(token, n);

        byte[] linear = new byte[n];
        for (int i = 0; i < n; i++) {
            linear[i] = (byte) (scrambled[permutation[i]] ^ mask[i]);
        }
        return linear;
    }
}
