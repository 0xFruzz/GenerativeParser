package ru.fruzz.generativeParser.schema;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:16
 * @project GenerativeParser🥀
 */
@Getter
public class Schema {

    private final List<SchemaNode> nodes;

    public Schema(List<SchemaNode> nodes) {
        this.nodes = List.copyOf(nodes);
    }

    public static Schema of(String... names) {
        return of(Arrays.asList(names));
    }

    public static Schema of(List<String> names) {
        List<SchemaNode> nodes = new ArrayList<>(names.size());
        for (int i = 0; i < names.size(); i++) {
            nodes.add(new SchemaNode(names.get(i), i));
        }
        return new Schema(nodes);
    }

    public int size() {
        return nodes.size();
    }

    @Override
    public String toString() {
        return nodes.toString();
    }
}
