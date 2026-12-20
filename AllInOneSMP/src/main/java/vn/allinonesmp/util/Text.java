package vn.allinonesmp.util;

import org.bukkit.ChatColor;

@SuppressWarnings("deprecation")
public final class Text {
    private Text() {}

    public static String color(String s) {
        if (s == null) return "";
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static String strip(String s) {
        if (s == null) return "";
        return ChatColor.stripColor(color(s));
    }
}
