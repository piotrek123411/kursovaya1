package com.library;

import com.library.catalog.Catalog;
import com.library.entities.Book;
import com.library.entities.BookStatus;
import com.library.entities.Librarian;
import com.library.entities.Reader;
import com.library.exceptions.BookNotAvailableException;
import com.library.exceptions.InvalidInputException;
import com.library.issuance.Issuance;
import com.library.issuance.IssuanceType;
import com.library.util.LibraryConfig;

import java.util.List;

/**
 * Самопроверка основных сценариев без внешних библиотек.
 * Запуск: java -cp out com.library.SelfCheck
 */
public class SelfCheck {
    public static void main(String[] args) {
        equalsWithWrongTypeIsFalse();
        oneBookOneOrder();
        issuingAnotherBookKeepsOrderActive();
        invalidLoanDaysRejected();
        orderIssueReturn();
        System.out.println("SelfCheck OK");
    }

    private static Library library() {
        Catalog catalog = new Catalog();
        catalog.addBook(new Book("1", "Первая", "Автор"));
        catalog.addBook(new Book("2", "Вторая", "Автор"));
        Reader r1 = new Reader("R-1", "Иванов", "");
        Reader r2 = new Reader("R-2", "Петров", "");
        return new Library(catalog, List.of(r1, r2), new Librarian("L-1", "Библиотекарь", "1"), new LibraryConfig(21));
    }

    private static void equalsWithWrongTypeIsFalse() {
        Book book = new Book("1", "Первая", "Автор");
        check(!book.equals("не книга"), "Book.equals с чужим типом должен быть false");
    }

    private static void oneBookOneOrder() {
        Library lib = library();
        lib.placeOrder("R-1", "1");
        checkThrows(BookNotAvailableException.class, () -> lib.placeOrder("R-2", "1"),
                "Второй читатель не должен заказать уже заказанную книгу");
    }

    private static void issuingAnotherBookKeepsOrderActive() {
        Library lib = library();
        lib.placeOrder("R-1", "1");
        lib.issueBook("R-1", "2", IssuanceType.READING_ROOM, 0);
        check(lib.findReaderByCardId("R-1").getActiveOrder() != null,
                "Заказ на другую книгу не должен закрываться");
    }

    private static void invalidLoanDaysRejected() {
        Library lib = library();
        checkThrows(InvalidInputException.class,
                () -> lib.issueBook("R-1", "1", IssuanceType.SUBSCRIPTION, 0),
                "Нулевой срок выдачи должен отклоняться");
        checkThrows(InvalidInputException.class,
                () -> lib.issueBook("R-1", "1", IssuanceType.SUBSCRIPTION, 22),
                "Срок больше максимального должен отклоняться");
    }

    private static void orderIssueReturn() {
        Library lib = library();
        lib.placeOrder("R-1", "1");
        Issuance issuance = lib.issueBook("R-1", "1", IssuanceType.SUBSCRIPTION, 14);
        check(lib.findReaderByCardId("R-1").getActiveOrder() == null,
                "Заказ должен закрыться после выдачи");
        check(lib.findBookByIsbn("1").getStatus() == BookStatus.ISSUED,
                "Книга должна быть выдана");
        lib.returnBook(issuance.getIssuanceId());
        check(lib.findBookByIsbn("1").getStatus() == BookStatus.AVAILABLE,
                "После возврата книга доступна");
        checkThrows(InvalidInputException.class, () -> lib.returnBook(issuance.getIssuanceId()),
                "Повторный возврат должен отклоняться");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void checkThrows(Class<? extends Throwable> expected, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) return;
            throw new AssertionError(message + ": получено " + t.getClass().getSimpleName(), t);
        }
        throw new AssertionError(message + ": исключение не брошено");
    }
}
