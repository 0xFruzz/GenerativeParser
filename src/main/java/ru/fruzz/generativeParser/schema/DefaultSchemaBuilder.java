package ru.fruzz.generativeParser.schema;

import java.util.List;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:18
 * @project GenerativeParser🥀
 */
public class DefaultSchemaBuilder implements SchemaBuilder {

    @Override
    public Schema build(List<String> fieldNames) {
        return Schema.of(fieldNames);
    }
}
