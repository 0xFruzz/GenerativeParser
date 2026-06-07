package ru.fruzz.generativeParser.codec;

import org.junit.jupiter.api.Test;
import ru.fruzz.generativeParser.codec.interfaces.Decoder;
import ru.fruzz.generativeParser.codec.interfaces.Encoder;
import ru.fruzz.generativeParser.mask.impl.Xoshiro256XorMaskStrategy;
import ru.fruzz.generativeParser.model.DataRecord;
import ru.fruzz.generativeParser.mutation.MutationStrategy;
import ru.fruzz.generativeParser.mutation.XorPermuteHexMutation;
import ru.fruzz.generativeParser.permutation.Xoshiro256PermutationStrategy;
import ru.fruzz.generativeParser.schema.Schema;
import ru.fruzz.generativeParser.token.Token;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:20
 * @project GenerativeParser🥀
 */
class RoundTripTest {

    private final FieldStreamSerializer serializer = new FieldStreamSerializer();
    private final HexCodec hexCodec = new HexCodec();
    private final MutationStrategy mutation = new XorPermuteHexMutation(
            new Xoshiro256XorMaskStrategy(),
            new Xoshiro256PermutationStrategy(),
            hexCodec);
    private final Encoder encoder = new GenerativeEncoder(mutation, serializer);
    private final Decoder decoder = new GenerativeDecoder(mutation, serializer);

    private final Schema userSchema = Schema.of("Username", "Role", "Password", "UID", "Email", "Date");

    private DataRecord sampleRecord() {
        return DataRecord.builder()
                .put("Username", "Fruzz")
                .put("Role", "Admin")
                .put("Password", "21212121")
                .put("UID", "2123")
                .put("Email", "fuckmail@fruzz.space")
                .put("Date", "849231946")
                .build();
    }

    @Test
    void encodedStreamDecodesBackToOriginal() {
        Token token = Token.of("k0nkw4-2026");
        DataRecord original = sampleRecord();

        String stream = encoder.encode(userSchema, token, original);
        DataRecord restored = decoder.decode(userSchema, token, stream);

        assertEquals(original, restored);
    }

    @Test
    void streamIsLowercaseHex() {
        String stream = encoder.encode(userSchema, Token.of("abc"), sampleRecord());
        assertTrue(stream.matches("[0-9a-f]+"), "stream must be lowercase hex: " + stream);
    }

    @Test
    void differentTokensProduceDifferentStreams() {
        DataRecord original = sampleRecord();
        String streamA = encoder.encode(userSchema, Token.of("token-A"), original);
        String streamB = encoder.encode(userSchema, Token.of("token-B"), original);
        assertNotEquals(streamA, streamB);
        assertEquals(streamA.length(), streamB.length());
    }

    @Test
    void streamLengthIsStableAcrossTokens() {
        DataRecord original = sampleRecord();
        int referenceLength = encoder.encode(userSchema, Token.of("anything"), original).length();
        for (String t : new String[] {"x", "longer-token-value", "1234567890", "Ω"}) {
            assertEquals(referenceLength, encoder.encode(userSchema, Token.of(t), original).length());
        }
    }

    @Test
    void wrongTokenProducesGarbledRecordWithoutThrowing() {
        Token right = Token.of("right-token");
        Token wrong = Token.of("wrong-token");
        DataRecord original = sampleRecord();

        String stream = encoder.encode(userSchema, right, original);
        DataRecord garbled = assertDoesNotThrow(() -> decoder.decode(userSchema, wrong, stream));

        assertNotNull(garbled);
        assertEquals(userSchema.size(), garbled.getFields().size());
        assertNotEquals(original, garbled);
    }

    @Test
    void worksWithVariousFieldContents() {
        Schema schema = Schema.of("a", "b", "c");
        DataRecord record = DataRecord.builder()
                .put("a", "")
                .put("b", "Hello, World!")
                .put("c", "Unicode: Привет 🌍")
                .build();
        Token token = Token.of("pi=3.14");

        String stream = encoder.encode(schema, token, record);
        DataRecord restored = decoder.decode(schema, token, stream);
        assertEquals(record, restored);
    }

    @Test
    void singleFieldSchemaRoundTrips() {
        Schema schema = Schema.of("only");
        DataRecord record = DataRecord.builder().put("only", "x").build();
        Token token = Token.of("t");

        String stream = encoder.encode(schema, token, record);
        assertEquals(record, decoder.decode(schema, token, stream));
    }

    @Test
    void missingFieldOnEncodeIsTreatedAsEmpty() {
        Token token = Token.of("t");
        DataRecord partial = DataRecord.builder().put("Username", "Fruzz").build();

        String stream = assertDoesNotThrow(() -> encoder.encode(userSchema, token, partial));
        DataRecord restored = decoder.decode(userSchema, token, stream);

        assertEquals("Fruzz", restored.get("Username"));
        assertEquals("", restored.get("Role"));
        assertEquals("", restored.get("Date"));
    }

    @Test
    void truncatedStreamProducesShortenedValuesWithoutThrowing() {
        Token token = Token.of("t");
        String stream = encoder.encode(userSchema, token, sampleRecord());
        String truncated = stream.substring(0, stream.length() - 10);

        assertDoesNotThrow(() -> decoder.decode(userSchema, token, truncated));
    }

    @Test
    void garbageHexInputDoesNotCrash() {
        Token token = Token.of("t");
        assertDoesNotThrow(() -> decoder.decode(userSchema, token, "not-hex-at-all????"));
    }
}
