package ru.fruzz.generativeParser.codec;

import lombok.RequiredArgsConstructor;
import ru.fruzz.generativeParser.codec.interfaces.Encoder;
import ru.fruzz.generativeParser.model.DataRecord;
import ru.fruzz.generativeParser.mutation.MutationStrategy;
import ru.fruzz.generativeParser.schema.Schema;
import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 20:16
 * @project GenerativeParser🥀
 */
@RequiredArgsConstructor
public class GenerativeEncoder implements Encoder {

    private final MutationStrategy mutationStrategy;
    private final FieldStreamSerializer serializer;

    @Override
    public String encode(Schema schema, Token token, DataRecord record) {
        byte[] linear = serializer.toLinear(schema, record);
        return mutationStrategy.mutate(token, linear);
    }
}
