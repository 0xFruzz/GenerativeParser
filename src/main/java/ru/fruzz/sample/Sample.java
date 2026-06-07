package ru.fruzz.sample;

import ru.fruzz.generativeParser.codec.interfaces.Decoder;
import ru.fruzz.generativeParser.codec.interfaces.Encoder;
import ru.fruzz.generativeParser.codec.FieldStreamSerializer;
import ru.fruzz.generativeParser.codec.GenerativeDecoder;
import ru.fruzz.generativeParser.codec.GenerativeEncoder;
import ru.fruzz.generativeParser.codec.HexCodec;
import ru.fruzz.generativeParser.mask.XorMaskStrategy;
import ru.fruzz.generativeParser.mask.impl.Xoshiro256XorMaskStrategy;
import ru.fruzz.generativeParser.model.DataRecord;
import ru.fruzz.generativeParser.model.Field;
import ru.fruzz.generativeParser.mutation.MutationStrategy;
import ru.fruzz.generativeParser.mutation.XorPermuteHexMutation;
import ru.fruzz.generativeParser.permutation.PermutationStrategy;
import ru.fruzz.generativeParser.permutation.Xoshiro256PermutationStrategy;
import ru.fruzz.generativeParser.schema.Schema;
import ru.fruzz.generativeParser.token.Token;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:11
 * @project GenerativeParser🥀
 */
public class Sample {

    public static void main(String[] args) {
        Schema schema = Schema.of("Username", "Role", "Password", "UID", "Email", "Date");
        Token token = Token.of("shjd123djklasdjlkasjdklasjdklasjdklasjdkjaskldjkaxsdjkals");

        FieldStreamSerializer serializer = new FieldStreamSerializer();
        PermutationStrategy permutation = new Xoshiro256PermutationStrategy();
        XorMaskStrategy xorMask = new Xoshiro256XorMaskStrategy();
        HexCodec hexCodec = new HexCodec();
        MutationStrategy mutation = new XorPermuteHexMutation(xorMask, permutation, hexCodec);
        Encoder server = new GenerativeEncoder(mutation, serializer);
        Decoder client = new GenerativeDecoder(mutation, serializer);

        DataRecord record = DataRecord.builder()
                .put("Username", "Fruzz")
                .put("Role", "Admin")
                .put("Password", "dyrka")
                .put("UID", "2123")
                .put("Email", "fuckmail@fruzz.space")
                .put("Date", "849231946")
                .build();

        System.out.println("- input data");
        for (Field f : record.getFields()) {
            System.out.println(f.getName() + " = " + f.getValue());
        }

        String stream = server.encode(schema, token, record);
        System.out.println();
        System.out.println("- encoded");
        System.out.println(stream);

        DataRecord decoded = client.decode(schema, token, stream);
        System.out.println();
        System.out.println("- decode client");
        for (Field f : decoded.getFields()) {
            System.out.println(f.getName() + " = " + f.getValue());
        }

        Token wrongToken = Token.of("crashdamidalbaeb");
        System.out.println();
        System.out.println("- wrong");
        DataRecord garbled = client.decode(schema, wrongToken, stream);
        for (Field f : garbled.getFields()) {
            System.out.println(f.getName() + " = " + f.getValue());
        }
    }
}
