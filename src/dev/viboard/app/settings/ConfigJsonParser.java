package dev.viboard.app.settings;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ConfigJsonParser {
    static Object parse(String source) {
        if (source == null) {
            throw new IllegalArgumentException("json must not be null");
        }
        Parser parser = new Parser(source);
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.atEnd()) {
            throw new IllegalArgumentException("unexpected trailing json at " + parser.position());
        }
        return value;
    }

    private static final class Parser {
        private final String source;
        private int index;

        Parser(String source) {
            this.source = source;
        }

        Object parseValue() {
            skipWhitespace();
            if (atEnd()) {
                throw new IllegalArgumentException("unexpected end of json");
            }
            char ch = peek();
            if (ch == '{') {
                return parseObject();
            }
            if (ch == '[') {
                return parseArray();
            }
            if (ch == '"') {
                return parseString();
            }
            if (ch == 't') {
                consumeLiteral("true");
                return Boolean.TRUE;
            }
            if (ch == 'f') {
                consumeLiteral("false");
                return Boolean.FALSE;
            }
            if (ch == 'n') {
                consumeLiteral("null");
                return null;
            }
            if (ch == '-' || Character.isDigit(ch)) {
                return parseInteger();
            }
            throw new IllegalArgumentException("unexpected json token at " + index);
        }

        private Map<String, Object> parseObject() {
            expect('{');
            LinkedHashMap<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();
            if (consumeIf('}')) {
                return object;
            }
            while (true) {
                skipWhitespace();
                if (peek() != '"') {
                    throw new IllegalArgumentException("object key must be a string at " + index);
                }
                String key = parseString();
                skipWhitespace();
                expect(':');
                object.put(key, parseValue());
                skipWhitespace();
                if (consumeIf('}')) {
                    return object;
                }
                expect(',');
            }
        }

        private List<Object> parseArray() {
            expect('[');
            ArrayList<Object> array = new ArrayList<>();
            skipWhitespace();
            if (consumeIf(']')) {
                return array;
            }
            while (true) {
                array.add(parseValue());
                skipWhitespace();
                if (consumeIf(']')) {
                    return array;
                }
                expect(',');
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (!atEnd()) {
                char ch = source.charAt(index++);
                if (ch == '"') {
                    return out.toString();
                }
                if (ch == '\\') {
                    out.append(parseEscape());
                } else {
                    if (ch < 0x20) {
                        throw new IllegalArgumentException("control character in string at " + index);
                    }
                    out.append(ch);
                }
            }
            throw new IllegalArgumentException("unterminated string");
        }

        private char parseEscape() {
            if (atEnd()) {
                throw new IllegalArgumentException("unterminated escape");
            }
            char escaped = source.charAt(index++);
            switch (escaped) {
                case '"':
                case '\\':
                case '/':
                    return escaped;
                case 'b':
                    return '\b';
                case 'f':
                    return '\f';
                case 'n':
                    return '\n';
                case 'r':
                    return '\r';
                case 't':
                    return '\t';
                case 'u':
                    return parseUnicodeEscape();
                default:
                    throw new IllegalArgumentException("bad escape at " + index);
            }
        }

        private char parseUnicodeEscape() {
            if (index + 4 > source.length()) {
                throw new IllegalArgumentException("short unicode escape at " + index);
            }
            int value = 0;
            for (int i = 0; i < 4; i++) {
                int digit = Character.digit(source.charAt(index++), 16);
                if (digit < 0) {
                    throw new IllegalArgumentException("bad unicode escape at " + index);
                }
                value = (value << 4) + digit;
            }
            return (char) value;
        }

        private Integer parseInteger() {
            int start = index;
            consumeIf('-');
            if (atEnd() || !Character.isDigit(peek())) {
                throw new IllegalArgumentException("bad number at " + start);
            }
            if (peek() == '0') {
                index++;
            } else {
                while (!atEnd() && Character.isDigit(peek())) {
                    index++;
                }
            }
            if (!atEnd() && (peek() == '.' || peek() == 'e' || peek() == 'E')) {
                throw new IllegalArgumentException("non-integer number at " + start);
            }
            long value = Long.parseLong(source.substring(start, index));
            if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("integer out of range at " + start);
            }
            return (int) value;
        }

        private void consumeLiteral(String literal) {
            if (!source.startsWith(literal, index)) {
                throw new IllegalArgumentException("expected " + literal + " at " + index);
            }
            index += literal.length();
        }

        private void expect(char expected) {
            if (atEnd() || source.charAt(index) != expected) {
                throw new IllegalArgumentException("expected " + expected + " at " + index);
            }
            index++;
        }

        private boolean consumeIf(char expected) {
            if (!atEnd() && source.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private char peek() {
            return source.charAt(index);
        }

        void skipWhitespace() {
            while (!atEnd() && Character.isWhitespace(source.charAt(index))) {
                index++;
            }
        }

        boolean atEnd() {
            return index >= source.length();
        }

        int position() {
            return index;
        }
    }

    private ConfigJsonParser() {
    }
}
