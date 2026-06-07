package ru.fruzz.generativeParser.token;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * @author Fruzz 💖
 * @created at 07.06.2026 on 19:14
 * @project GenerativeParser🥀
 */
@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class Token {

    private String value;

    public static Token of(String value) {
        return new Token(value);
    }

    public int length() {
        return value.length();
    }

    @Override
    public String toString() {
        return value;
    }
}
