package servlets.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Легковесный сериализатор/парсер JSON для Java 7 (совместим с Tomcat 8.5.79 и NetBeans Ant без внешних JAR).
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (ch < ' ') {
                        String hex = Integer.toHexString(ch);
                        sb.append("\\u");
                        for (int k = hex.length(); k < 4; k++) {
                            sb.append('0');
                        }
                        sb.append(hex);
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("rawtypes")
    public static String toJson(Object val) {
        if (val == null) {
            return "null";
        }
        if (val instanceof Boolean || val instanceof Number) {
            return val.toString();
        }
        if (val instanceof String) {
            return "\"" + escape((String) val) + "\"";
        }
        if (val instanceof Map) {
            Map map = (Map) val;
            StringBuilder sb = new StringBuilder("{");
            Iterator it = map.entrySet().iterator();
            boolean first = true;
            while (it.hasNext()) {
                Map.Entry entry = (Map.Entry) it.next();
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append('"').append(escape(String.valueOf(entry.getKey()))).append("\":");
                sb.append(toJson(entry.getValue()));
            }
            sb.append('}');
            return sb.toString();
        }
        if (val instanceof List) {
            List list = (List) val;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(toJson(list.get(i)));
            }
            sb.append(']');
            return sb.toString();
        }
        if (val instanceof int[]) {
            int[] arr = (int[]) val;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < arr.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(arr[i]);
            }
            sb.append(']');
            return sb.toString();
        }
        if (val instanceof double[]) {
            double[] arr = (double[]) val;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < arr.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(arr[i]);
            }
            sb.append(']');
            return sb.toString();
        }
        return "\"" + escape(val.toString()) + "\"";
    }

    /**
     * Простой парсер плоского JSON-объекта {"key": "value", "num": 123, "arr": [...]} для тел POST/PUT.
     */
    public static Map<String, Object> parseJsonObject(String json) {
        Map<String, Object> result = new HashMap<String, Object>();
        if (json == null) {
            return result;
        }
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) {
            return result;
        }
        int i = 1;
        int len = s.length() - 1;
        while (i < len) {
            while (i < len && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) {
                i++;
            }
            if (i >= len || s.charAt(i) != '"') {
                break;
            }
            int keyEnd = findStringEnd(s, i + 1);
            String key = unescape(s.substring(i + 1, keyEnd));
            i = keyEnd + 1;
            while (i < len && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ':')) {
                i++;
            }
            if (i >= len) {
                break;
            }
            char c = s.charAt(i);
            if (c == '"') {
                int valEnd = findStringEnd(s, i + 1);
                result.put(key, unescape(s.substring(i + 1, valEnd)));
                i = valEnd + 1;
            } else if (c == '[' || c == '{') {
                int endIdx = findBalancedEnd(s, i, c, c == '[' ? ']' : '}');
                String rawBlock = s.substring(i, endIdx + 1);
                if (c == '[') {
                    result.put(key, parseSimpleArray(rawBlock));
                } else {
                    result.put(key, rawBlock);
                }
                i = endIdx + 1;
            } else {
                int valEnd = i;
                while (valEnd < len && s.charAt(valEnd) != ',' && !Character.isWhitespace(s.charAt(valEnd))) {
                    valEnd++;
                }
                String token = s.substring(i, valEnd).trim();
                if ("true".equals(token)) {
                    result.put(key, Boolean.TRUE);
                } else if ("false".equals(token)) {
                    result.put(key, Boolean.FALSE);
                } else if ("null".equals(token)) {
                    result.put(key, null);
                } else {
                    try {
                        if (token.indexOf('.') >= 0) {
                            result.put(key, Double.valueOf(token));
                        } else {
                            result.put(key, Long.valueOf(token));
                        }
                    } catch (NumberFormatException ex) {
                        result.put(key, token);
                    }
                }
                i = valEnd;
            }
        }
        return result;
    }

    private static List<Object> parseSimpleArray(String arr) {
        List<Object> list = new ArrayList<Object>();
        String inner = arr.substring(1, arr.length() - 1).trim();
        if (inner.length() == 0) {
            return list;
        }
        int i = 0;
        while (i < inner.length()) {
            while (i < inner.length() && (Character.isWhitespace(inner.charAt(i)) || inner.charAt(i) == ',')) {
                i++;
            }
            if (i >= inner.length()) break;
            if (inner.charAt(i) == '"') {
                int end = findStringEnd(inner, i + 1);
                list.add(unescape(inner.substring(i + 1, end)));
                i = end + 1;
            } else {
                int end = i;
                while (end < inner.length() && inner.charAt(end) != ',') {
                    end++;
                }
                String tok = inner.substring(i, end).trim();
                try {
                    if (tok.indexOf('.') >= 0) {
                        list.add(Double.valueOf(tok));
                    } else {
                        list.add(Long.valueOf(tok));
                    }
                } catch (NumberFormatException ex) {
                    list.add(tok);
                }
                i = end + 1;
            }
        }
        return list;
    }

    private static int findStringEnd(String s, int start) {
        int i = start;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\') {
                i += 2;
            } else if (c == '"') {
                return i;
            } else {
                i++;
            }
        }
        return s.length() - 1;
    }

    private static int findBalancedEnd(String s, int start, char open, char close) {
        int depth = 0;
        boolean inStr = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) {
                inStr = !inStr;
            } else if (!inStr) {
                if (c == open) depth++;
                else if (c == close) {
                    depth--;
                    if (depth == 0) return i;
                }
            }
        }
        return s.length() - 1;
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t");
    }
}
