package com.library.util;

import com.library.exceptions.InvalidInputException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Класс конфигурации библиотеки.
 * Содержит параметры, задаваемые в файле конфигурации (data/config.txt),
 * например максимальный срок выдачи книги на абонемент.
 */
public class LibraryConfig {
    public static final String CONFIG_FILE = "data/config.txt";
    public static final int DEFAULT_MAX_SUBSCRIPTION_DAYS = 21;

    private int maxSubscriptionDays;

    /**
     * Конструктор по умолчанию использует максимальный срок из настроек.
     */
    public LibraryConfig() {
        this(DEFAULT_MAX_SUBSCRIPTION_DAYS);
    }

    /**
     * Конструктор с явным значением максимального срока выдачи.
     *
     * @param maxSubscriptionDays максимальный срок в днях
     */
    public LibraryConfig(int maxSubscriptionDays) {
        setMaxSubscriptionDays(maxSubscriptionDays);
    }

    /**
     * Загружает конфигурацию из {@value #CONFIG_FILE}.
     * Если файла нет, используются значения по умолчанию.
     *
     * @return конфигурация библиотеки
     * @throws IOException при ошибке чтения файла
     */
    public static LibraryConfig load() throws IOException {
        Path path = Path.of(CONFIG_FILE);
        if (!Files.exists(path)) {
            return new LibraryConfig();
        }
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] parts = trimmed.split("=", 2);
            if (parts.length == 2 && parts[0].trim().equals("maxSubscriptionDays")) {
                try {
                    return new LibraryConfig(Integer.parseInt(parts[1].trim()));
                } catch (IllegalArgumentException e) {
                    throw new InvalidInputException("Некорректное значение maxSubscriptionDays в " + CONFIG_FILE);
                }
            }
        }
        return new LibraryConfig();
    }

    /**
     * Возвращает максимальный срок выдачи книги на абонемент.
     *
     * @return срок в днях
     */
    public int getMaxSubscriptionDays() {
        return maxSubscriptionDays;
    }

    /**
     * Устанавливает максимальный срок выдачи книги на абонемент.
     *
     * @param maxSubscriptionDays срок в днях
     */
    public void setMaxSubscriptionDays(int maxSubscriptionDays) {
        if (maxSubscriptionDays <= 0) {
            throw new IllegalArgumentException("Максимальный срок выдачи должен быть положительным");
        }
        this.maxSubscriptionDays = maxSubscriptionDays;
    }

    @Override
    public String toString() {
        return "LibraryConfig{" + "maxSubscriptionDays=" + maxSubscriptionDays + '}';
    }
}