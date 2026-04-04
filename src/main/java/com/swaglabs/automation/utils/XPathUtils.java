package com.swaglabs.automation.utils;

public final class XPathUtils {

    private XPathUtils() {
    }

    public static String toXPathLiteral(String value) {
        if (value == null) {
            return "''";
        }

        if (!value.contains("'")) {
            return "'" + value + "'";
        }

        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        StringBuilder builder = new StringBuilder("concat(");
        String[] parts = value.split("'");

        for (int index = 0; index < parts.length; index++) {
            if (index > 0) {
                builder.append(", \"'\", ");
            }
            builder.append("'").append(parts[index]).append("'");
        }

        builder.append(")");
        return builder.toString();
    }
}
