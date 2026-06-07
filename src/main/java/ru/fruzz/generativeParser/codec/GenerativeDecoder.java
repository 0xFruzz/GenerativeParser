package ru.fruzz.generativeParser.codec;

import lombok.RequiredArgsConstructor;
import ru.fruzz.generativeParser.codec.interfaces.Decoder;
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
public class GenerativeDecoder implements Decoder {

    private final MutationStrategy mutationStrategy;
    private final FieldStreamSerializer serializer;

    @Override
    public DataRecord decode(Schema schema, Token token, String stream) {
        byte[] linear = mutationStrategy.demutate(token, stream);
        return serializer.fromLinear(schema, linear);
    }
}
