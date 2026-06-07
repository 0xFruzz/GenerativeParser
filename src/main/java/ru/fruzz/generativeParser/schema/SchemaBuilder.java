package ru.fruzz.generativeParser.schema;

import java.util.List;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:17
 * @project GenerativeParser🥀
 */
public interface SchemaBuilder {
    Schema build(List<String> fieldNames);
}
