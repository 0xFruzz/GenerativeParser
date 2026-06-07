package ru.fruzz.generativeParser.codec;

import ru.fruzz.generativeParser.model.DataRecord;
import ru.fruzz.generativeParser.schema.Schema;
import ru.fruzz.generativeParser.schema.SchemaNode;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:14
 * @project GenerativeParser🥀
 */
public class FieldStreamSerializer {

    private static final int MAX_FIELD_LENGTH = 0xFFFF;

    public byte[] toLinear(Schema schema, DataRecord record) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (SchemaNode node : schema.getNodes()) {
            String value = record.has(node.getName()) ? record.get(node.getName()) : "";
            byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
            int len = Math.min(bytes.length, MAX_FIELD_LENGTH);
            out.write((len >>> 8) & 0xFF);
            out.write(len & 0xFF);
            out.write(bytes, 0, len);
        }
        return out.toByteArray();
    }

    public DataRecord fromLinear(Schema schema, byte[] linear) {
        DataRecord.Builder builder = DataRecord.builder();
        int pos = 0;
        int n = linear.length;

        for (SchemaNode node : schema.getNodes()) {
            int hi = pos < n ? (linear[pos++] & 0xFF) : 0;
            int lo = pos < n ? (linear[pos++] & 0xFF) : 0;
            int len = (hi << 8) | lo;

            int remaining = Math.max(0, n - pos);
            if (len > remaining) {
                len = remaining;
            }
            String value = new String(linear, pos, len, StandardCharsets.UTF_8);
            builder.put(node.getName(), value);
            pos += len;
        }
        return builder.build();
    }
}
