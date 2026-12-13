package com.lemon.lemonspawn;

import org.bukkit.ChatColor;

public class SmallCaps {

    private static final String NORMAL = "abcdefghijklmnopqrstuvwxyz";
    private static final String SMALL  = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";

    public static String format(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '&' && i + 1 < text.length()) {
                sb.append(c).append(text.charAt(i + 1));
                i++;
                continue;
            }
            char lower = Character.toLowerCase(c);
            int idx = NORMAL.indexOf(lower);
            if (idx != -1) {
                sb.append(SMALL.charAt(idx));
            } else {
                sb.append(c);
            }
        }
        return ChatColor.translateAlternateColorCodes('&', sb.toString());
    }
}
