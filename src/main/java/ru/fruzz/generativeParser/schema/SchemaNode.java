package ru.fruzz.generativeParser.schema;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:15
 * @project GenerativeParser🥀
 */
@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class SchemaNode {

    private String name;
    private int order;

    @Override
    public String toString() {
        return "#" + order + ":" + name;
    }
}
