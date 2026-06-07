package ru.fruzz.generativeParser.codec;

/**
 * Lenient hex codec. {@link #decode(String)} never throws — any non-hex char
 * is treated as 0 and an odd-length input has its trailing nibble dropped.
 *
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:10
 * @project GenerativeParser🥀
 */
public class HexCodec {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    public String encode(byte[] data) {
        char[] out = new char[data.length * 2];
        for (int i = 0; i < data.length; i++) {
            int v = data[i] & 0xFF;
            out[i * 2]     = HEX[v >>> 4];
            out[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(out);
    }

    public byte[] decode(String hex) {
        int pairs = hex.length() / 2;
        byte[] out = new byte[pairs];
        for (int i = 0; i < pairs; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi < 0) hi = 0;
            if (lo < 0) lo = 0;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }
}
