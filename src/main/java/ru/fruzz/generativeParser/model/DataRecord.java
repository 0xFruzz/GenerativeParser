package ru.fruzz.generativeParser.model;

import lombok.Getter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:12
 * @project GenerativeParser🥀
 */
@Getter
public class DataRecord {

    private final List<Field> fields;
    private final Map<String, String> index;

    public DataRecord(List<Field> fields) {
        this.fields = List.copyOf(fields);
        Map<String, String> idx = new LinkedHashMap<>();
        for (Field f : this.fields) {
            idx.put(f.getName(), f.getValue());
        }
        this.index = Map.copyOf(idx);
    }

    public String get(String name) {
        return index.get(name);
    }

    public boolean has(String name) {
        return index.containsKey(name);
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DataRecord other)) return false;
        return fields.equals(other.fields);
    }

    @Override
    public int hashCode() {
        return fields.hashCode();
    }

    @Override
    public String toString() {
        return fields.toString();
    }

    public static class Builder {
        private final List<Field> fields = new ArrayList<>();

        public Builder put(String name, String value) {
            fields.add(new Field(name, value));
            return this;
        }

        public DataRecord build() {
            return new DataRecord(fields);
        }
    }
}
