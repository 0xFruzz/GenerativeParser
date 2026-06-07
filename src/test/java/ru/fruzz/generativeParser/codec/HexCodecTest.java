package ru.fruzz.generativeParser.codec;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:26
 * @project GenerativeParser🥀
 */
class HexCodecTest {

    private final HexCodec codec = new HexCodec();

    @Test
    void encodeAndDecodeRoundTrips() {
        byte[] data = {0, 1, 15, 16, (byte) 0xAB, (byte) 0xFF, 127, -128};
        String hex = codec.encode(data);
        assertEquals(data.length * 2, hex.length());
        assertArrayEquals(data, codec.decode(hex));
    }

    @Test
    void encodeProducesLowercaseHex() {
        assertEquals("00abff", codec.encode(new byte[] {0, (byte) 0xAB, (byte) 0xFF}));
    }

    @Test
    void decodeIsLenientOnNonHex() {
        byte[] result = assertDoesNotThrow(() -> codec.decode("zzqq!!"));
        assertArrayEquals(new byte[] {0, 0, 0}, result);
    }

    @Test
    void decodeOfOddLengthDropsTrailingNibble() {
        byte[] result = codec.decode("abc");
        assertArrayEquals(new byte[] {(byte) 0xAB}, result);
    }
}
