package com.bookstore.util;

import java.util.Collection;

public final class IdUtil {
    private IdUtil() {}

    /** Sinh mã kế tiếp: prefix + số thứ tự (vd: S011, KH004). */
    public static String next(String prefix, int width, Collection<String> existing) {
        int max = 0;
        for (String id : existing) {
            if (id != null && id.startsWith(prefix)) {
                try { max = Math.max(max, Integer.parseInt(id.substring(prefix.length()))); }
                catch (NumberFormatException ignored) { }
            }
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
