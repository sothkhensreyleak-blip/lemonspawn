package com.lemon.lemonspawn;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextFormatter {

    private static final String NORMAL = "abcdefghijklmnopqrstuvwxyz";
    private static final String SMALL  = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";

    // Matches placeholders like %seconds%, tags like <gradient:...>, </gradient>, <#RRGGBB>, or hex codes &#RRGGBB
    private static final Pattern PROTECTED_TOKEN = Pattern.compile(
            "%[a-zA-Z0-9_]+%|<[^>]+>|&#[0-9a-fA-F]{6}|&[0-9a-fk-orA-FK-OR]"
    );

    // Matches &#RRGGBB
    private static final Pattern AMP_HEX = Pattern.compile("&#([0-9a-fA-F]{6})");

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer AMPERSAND_SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexCharacter('#')
            .build();

    public static String toSmallCapsPreservingCodes(String input) {
        if (input == null || input.isEmpty()) return "";

        Matcher matcher = PROTECTED_TOKEN.matcher(input);
        StringBuilder result = new StringBuilder();
        int lastEnd = 0;

        while (matcher.find()) {
            String plainSegment = input.substring(lastEnd, matcher.start());
            result.append(convertPlainToSmallCaps(plainSegment));
            result.append(matcher.group());
            lastEnd = matcher.end();
        }

        if (lastEnd < input.length()) {
            result.append(convertPlainToSmallCaps(input.substring(lastEnd)));
        }

        return result.toString();
    }

    private static String convertPlainToSmallCaps(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char lower = Character.toLowerCase(c);
            int idx = NORMAL.indexOf(lower);
            if (idx != -1) {
                sb.append(SMALL.charAt(idx));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static Component format(String rawText) {
        if (rawText == null || rawText.isEmpty()) {
            return Component.empty();
        }

        String smallCapped = toSmallCapsPreservingCodes(rawText);

        // Convert &#RRGGBB to <#RRGGBB> so MiniMessage handles both gradients and hex smoothly
        Matcher hexMatcher = AMP_HEX.matcher(smallCapped);
        String normalized = hexMatcher.replaceAll("<#$1>");

        // If MiniMessage gradient/color tags are present, parse with MiniMessage after converting legacy & codes inside
        if (normalized.contains("<gradient:") || normalized.contains("</gradient>") || normalized.contains("<#")) {
            // Convert legacy & codes outside tags into MiniMessage color/decoration tags
            String mmReady = convertLegacyToMiniMessage(normalized);
            return MINI_MESSAGE.deserialize(mmReady);
        }

        return AMPERSAND_SERIALIZER.deserialize(normalized);
    }

    private static String convertLegacyToMiniMessage(String text) {
        // Handle &x&r&r&g&g&b&b if pasted from RGB generators
        StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            if (i + 13 < text.length()
                    && (text.charAt(i) == '&' || text.charAt(i) == '§')
                    && Character.toLowerCase(text.charAt(i + 1)) == 'x') {
                StringBuilder hex = new StringBuilder("#");
                boolean valid = true;
                for (int j = 2; j <= 12; j += 2) {
                    if (text.charAt(i + j) != '&' && text.charAt(i + j) != '§') {
                        valid = false;
                        break;
                    }
                    hex.append(text.charAt(i + j + 1));
                }
                if (valid) {
                    out.append("<").append(hex).append(">");
                    i += 14;
                    continue;
                }
            }

            char c = text.charAt(i);
            if (c == '&' && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(i + 1));
                String mapped = legacyCodeToTag(code);
                if (mapped != null) {
                    out.append(mapped);
                    i += 2;
                    continue;
                }
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    private static String legacyCodeToTag(char code) {
        return switch (code) {
            case '0' -> "<black>";
            case '1' -> "<dark_blue>";
            case '2' -> "<dark_green>";
            case '3' -> "<dark_aqua>";
            case '4' -> "<dark_red>";
            case '5' -> "<dark_purple>";
            case '6' -> "<gold>";
            case '7' -> "<gray>";
            case '8' -> "<dark_gray>";
            case '9' -> "<blue>";
            case 'a' -> "<green>";
            case 'b' -> "<aqua>";
            case 'c' -> "<red>";
            case 'd' -> "<light_purple>";
            case 'e' -> "<yellow>";
            case 'f' -> "<white>";
            case 'k' -> "<obfuscated>";
            case 'l' -> "<bold>";
            case 'm' -> "<strikethrough>";
            case 'n' -> "<underlined>";
            case 'o' -> "<italic>";
            case 'r' -> "<reset>";
            default -> null;
        };
    }

    public static List<String> availableExamples() {
        List<String> list = new ArrayList<>();
        list.add("<gradient:#FFD700:#FF5500>ʟᴇᴍᴏɴ ꜱᴘᴀᴡɴ</gradient>");
        return list;
    }
}
