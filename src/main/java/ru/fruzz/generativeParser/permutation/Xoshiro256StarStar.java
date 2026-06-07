package ru.fruzz.generativeParser.permutation;

import ru.fruzz.generativeParser.token.Token;

import java.nio.charset.StandardCharsets;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:05
 * @project GenerativeParser🥀
 */
public class Xoshiro256StarStar {

    private static final long FNV_OFFSET_BASIS = 0xCBF29CE484222325L;
    private static final long FNV_PRIME        = 0x00000100000001B3L;
    private static final long GOLDEN_GAMMA     = 0x9E3779B97F4A7C15L;

    private long s0, s1, s2, s3;
    private long buffer;
    private int  bufferBytesLeft;

    public Xoshiro256StarStar(long s0, long s1, long s2, long s3) {
        if ((s0 | s1 | s2 | s3) == 0L) {
            s0 = GOLDEN_GAMMA;
        }
        this.s0 = s0;
        this.s1 = s1;
        this.s2 = s2;
        this.s3 = s3;
    }

    public static Xoshiro256StarStar seeded(Token token, long purposeSalt) {
        long fnv = FNV_OFFSET_BASIS ^ purposeSalt;
        for (byte b : token.getValue().getBytes(StandardCharsets.UTF_8)) {
            fnv ^= (b & 0xFFL);
            fnv *= FNV_PRIME;
        }
        long a = splitMix64(fnv);
        long b = splitMix64(a);
        long c = splitMix64(b);
        long d = splitMix64(c);
        return new Xoshiro256StarStar(a, b, c, d);
    }

    public long nextLong() {
        long result = Long.rotateLeft(s1 * 5L, 7) * 9L;
        long t = s1 << 17;
        s2 ^= s0;
        s3 ^= s1;
        s1 ^= s2;
        s0 ^= s3;
        s2 ^= t;
        s3 = Long.rotateLeft(s3, 45);
        return result;
    }

    public byte nextByte() {
        if (bufferBytesLeft == 0) {
            buffer = nextLong();
            bufferBytesLeft = 8;
        }
        byte out = (byte) (buffer & 0xFFL);
        buffer >>>= 8;
        bufferBytesLeft--;
        return out;
    }

    public int nextIntBounded(int bound) {
        long r = nextLong() & 0x7FFFFFFFFFFFFFFFL;
        return (int) (r % bound);
    }

    private static long splitMix64(long x) {
        long z = x + GOLDEN_GAMMA;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
