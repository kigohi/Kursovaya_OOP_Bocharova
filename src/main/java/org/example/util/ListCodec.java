package org.example.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ListCodec {
    private ListCodec() {}

    // Разделитель между элементами. Можно любой, главное — один и тот же в encode/decode.
    private static final String SEP = "|";

    // Чтобы не ломать строку, экранируем "\" и сам разделитель "|"
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace(SEP, "\\" + SEP);
    }

    private static String unescape(String s) {
        // аккуратно “разэкраниваем” обратно
        StringBuilder out = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                out.append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    public static String encode(List<String> list) {
        if (list == null || list.isEmpty()) return null;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == null) continue;
            if (i > 0) sb.append(SEP);
            sb.append(escape(list.get(i)));
        }
        return sb.toString();
    }

    public static List<String> decode(String raw) {
        if (raw == null || raw.isBlank()) return Collections.emptyList();

        List<String> out = new ArrayList<>();
        StringBuilder token = new StringBuilder();
        boolean esc = false;

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);

            if (esc) {
                token.append(c);
                esc = false;
                continue;
            }

            if (c == '\\') {
                esc = true;
                continue;
            }

            if (String.valueOf(c).equals(SEP)) {
                out.add(unescape(token.toString()));
                token.setLength(0);
            } else {
                token.append(c);
            }
        }

        out.add(unescape(token.toString()));
        return out;
    }
}
