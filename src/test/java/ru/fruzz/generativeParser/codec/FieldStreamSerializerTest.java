package ru.fruzz.generativeParser.codec;

import org.junit.jupiter.api.Test;
import ru.fruzz.generativeParser.model.DataRecord;
import ru.fruzz.generativeParser.schema.Schema;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:22
 * @project GenerativeParser🥀
 */
class FieldStreamSerializerTest {

    private final FieldStreamSerializer serializer = new FieldStreamSerializer();

    @Test
    void roundTripsAllFields() {
        Schema schema = Schema.of("a", "b");
        DataRecord record = DataRecord.builder().put("a", "hi").put("b", "there").build();

        byte[] linear = serializer.toLinear(schema, record);
        DataRecord restored = serializer.fromLinear(schema, linear);

        assertEquals(record, restored);
    }

    @Test
    void truncatedBytesAreToleratedAndProducesAllSchemaFields() {
        Schema schema = Schema.of("a", "b");
        DataRecord record = DataRecord.builder().put("a", "hi").put("b", "there").build();
        byte[] linear = serializer.toLinear(schema, record);
        byte[] truncated = new byte[linear.length - 3];
        System.arraycopy(linear, 0, truncated, 0, truncated.length);

        DataRecord restored = assertDoesNotThrow(() -> serializer.fromLinear(schema, truncated));
        assertNotNull(restored);
        assertEquals(2, restored.getFields().size());
    }

    @Test
    void missingFieldInRecordIsTreatedAsEmpty() {
        Schema schema = Schema.of("a", "b");
        DataRecord onlyA = DataRecord.builder().put("a", "x").build();

        byte[] linear = assertDoesNotThrow(() -> serializer.toLinear(schema, onlyA));
        DataRecord restored = serializer.fromLinear(schema, linear);
        assertEquals("x", restored.get("a"));
        assertEquals("", restored.get("b"));
    }

    @Test
    void garbledInputNeverThrows() {
        Schema schema = Schema.of("a", "b", "c");
        DataRecord restored = assertDoesNotThrow(
                () -> serializer.fromLinear(schema, new byte[] {1, 2, 3}));
        assertEquals(3, restored.getFields().size());
    }

    @Test
    void utf8RoundTrip() {
        Schema schema = Schema.of("greeting");
        DataRecord record = DataRecord.builder().put("greeting", "Привет 🌍").build();

        byte[] linear = serializer.toLinear(schema, record);
        DataRecord restored = serializer.fromLinear(schema, linear);
        assertEquals(record, restored);
    }
}
