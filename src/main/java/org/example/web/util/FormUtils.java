package org.example.web.util;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class FormUtils {
    private static final Pattern SPLIT = Pattern.compile("[,;\\n\\r]+");

    private FormUtils() {}

    public static List<String> splitList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }

        return Arrays.stream(SPLIT.split(raw))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    public static String joinList(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }

        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .collect(Collectors.joining(", "));
    }
}
