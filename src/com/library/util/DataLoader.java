package com.library.util;

import com.library.catalog.Catalog;
import com.library.entities.Book;
import com.library.entities.Reader;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс загрузчика справочных данных библиотеки.
 * Считывает каталог книг и список читателей из текстовых файлов.
 */
public class DataLoader {

    private static final String BOOKS_FILE = "data/books.txt";
    private static final String READERS_FILE = "data/readers.txt";

    private DataLoader() {
        // Класс статический загрузчик, не поддерживает создание экземпляров
    }

    /**
     * Загружает каталог книг из файла.
     *
     * @return каталог с загруженными книгами
     * @throws IOException при ошибке чтения файла
     */
    public static Catalog loadCatalog() throws IOException {
        Catalog catalog = new Catalog();
        try (BufferedReader reader = new BufferedReader(new FileReader(BOOKS_FILE, StandardCharsets.UTF_8))) {
            int lineNo = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmedLine.split("\\|");
                if (parts.length < 3) {
                    System.err.println("Пропущена строка " + lineNo + " в " + BOOKS_FILE + ": " + trimmedLine);
                    continue;
                }
                String isbn = parts[0].trim();
                String title = parts[1].trim();
                String author = parts[2].trim();
                if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                    System.err.println("Пропущена строка " + lineNo + " в " + BOOKS_FILE + ": пустое поле");
                    continue;
                }
                try {
                    catalog.addBook(new Book(isbn, title, author));
                } catch (IllegalArgumentException e) {
                    System.err.println("Пропущена строка " + lineNo + " в " + BOOKS_FILE + ": " + e.getMessage());
                }
            }
        }
        return catalog;
    }

    /**
     * Загружает список читателей из файла.
     *
     * @return список читателей
     * @throws IOException при ошибке чтения файла
     */
    public static List<Reader> loadReaders() throws IOException {
        List<Reader> readers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(READERS_FILE, StandardCharsets.UTF_8))) {
            int lineNo = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmedLine.split("\\|");
                if (parts.length < 3) {
                    System.err.println("Пропущена строка " + lineNo + " в " + READERS_FILE + ": " + trimmedLine);
                    continue;
                }
                String cardId = parts[0].trim();
                String fullName = parts[1].trim();
                String phone = parts[2].trim();
                if (cardId.isEmpty() || fullName.isEmpty()) {
                    System.err.println("Пропущена строка " + lineNo + " в " + READERS_FILE + ": пустое поле");
                    continue;
                }
                readers.add(new Reader(cardId, fullName, phone));
            }
        }
        return readers;
    }
}