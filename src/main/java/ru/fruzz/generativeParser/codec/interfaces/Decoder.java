package ru.fruzz.generativeParser.codec.interfaces;

import ru.fruzz.generativeParser.model.DataRecord;
import ru.fruzz.generativeParser.schema.Schema;
import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:22
 * @project GenerativeParser🥀
 */
public interface Decoder {
    DataRecord decode(Schema schema, Token token, String stream);
}
