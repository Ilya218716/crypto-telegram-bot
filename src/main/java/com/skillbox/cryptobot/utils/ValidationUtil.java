package com.skillbox.cryptobot.utils;

import java.util.regex.Pattern;

/**
 * Утилитный класс для валидации данных
 */
public class ValidationUtil {

    private static final Pattern PRICE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final Pattern SUBSCRIBE_COMMAND_PATTERN =
            Pattern.compile("^/subscribe\\s+\\d+(\\.\\d{1,2})?$");

    /**
     * Проверить валидность цены
     */
    public static boolean isValidPrice(String price) {
        return price != null && PRICE_PATTERN.matcher(price).matches();
    }

    /**
     * Проверить валидность команды subscribe
     */
    public static boolean isValidSubscribeCommand(String command) {
        return command != null && SUBSCRIBE_COMMAND_PATTERN.matcher(command).matches();
    }

    /**
     * Извлечь цену из команды subscribe
     */
    public static Double extractPriceFromCommand(String command) {
        if (!isValidSubscribeCommand(command)) {
            return null;
        }

        try {
            String priceStr = command.replaceAll("/subscribe\\s+", "").trim();
            return Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}