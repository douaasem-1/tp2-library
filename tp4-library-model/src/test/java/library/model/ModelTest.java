package library.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTest {

    private static final LocalDate DAY =
            LocalDate.of(2026, 10, 1);

    private Author author;
    private Book book;
    private Copy copy;
    private Member student;

    @BeforeEach
    void setUp() {
        author = new Author("First author");

        book = new Book(
            "978-0-00-000001-1",
            "Software Engineering",
            2016,
            author
        );

        copy = new Copy("C-001", book);

        student = new StudentMember(
            "M-01",
            "Student 1",
            "s1@example.org",
            "L3"
        );
    }

    @Test
    void bookAndAuthorKnowEachOther() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void newCopyIsAvailableAndKnownByBook() {
        assertTrue(copy.isAvailable());
        assertTrue(book.getCopies().contains(copy));
    }

    @Test
    void borrowingLinksLoanAndChangesCopyStatus() {
        Loan loan = student.borrow(copy, DAY);

        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy.getLoans().contains(loan));

        assertEquals(CopyStatus.BORROWED, copy.getStatus());
        assertFalse(copy.isAvailable());
    }

    @Test
    void studentCannotBorrowSixthCopy() {
        for (int i = 0; i < 5; i++) {
            Book b = new Book(
                "ISBN-" + i, "Book " + i, 2020, author
            );

            Copy c = new Copy("C-" + i, b);

            student.borrow(c, DAY);
        }

        Book b6 = new Book("ISBN-6", "Book 6", 2020, author);
        Copy c6 = new Copy("C-6", b6);

        assertThrows(
            IllegalStateException.class,
            () -> student.borrow(c6, DAY)
        );
    }

    @Test
    void teacherCanBorrowTenCopies() {
        Member teacher = new TeacherMember(
            "T-01", "Teacher 1",
            "t@example.org", "Computer Science"
        );

        for (int i = 0; i < 10; i++) {
            Book b = new Book(
                "T-ISBN-" + i, "Book " + i, 2020, author
            );

            Copy c = new Copy("T-C-" + i, b);

            teacher.borrow(c, DAY);
        }

        assertEquals(10, teacher.getLoans().size());
        assertFalse(teacher.canBorrow());
    }

    @Test
    void copyCannotBeBorrowedTwice() {
        student.borrow(copy, DAY);

        Member anotherStudent = new StudentMember(
            "M-02", "Student 2",
            "s2@example.org", "L3"
        );

        assertThrows(
            IllegalStateException.class,
            () -> anotherStudent.borrow(copy, DAY)
        );
    }

    @Test
    void closingLoanMakesCopyAvailableAndKeepsHistory() {
        Loan loan = student.borrow(copy, DAY);

        loan.close(DAY.plusDays(5));

        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());

        assertTrue(copy.getLoans().contains(loan));
        assertTrue(student.getLoans().contains(loan));
    }

    @Test
    void loanIsLateAfterDueDate() {
        Loan loan = student.borrow(copy, DAY);

        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void collectionsCannotBeModified() {
        assertThrows(
            UnsupportedOperationException.class,
            () -> book.getAuthors().clear()
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> student.getLoans().clear()
        );
    }

    @Test
    void reservationsAreKeptInOrder() {
        Member teacher = new TeacherMember(
            "T-01", "Teacher",
            "t@example.org", "Computer Science"
        );

        teacher.reserve(book, DAY.plusDays(2));
        teacher.reserve(book, DAY.plusDays(1));

        assertEquals(
            DAY.plusDays(1),
            book.firstReservation().getDate()
        );
    }

    @Test
    void onlyAvailableCopyCanBeMarkedLost() {
        copy.markLost();

        assertEquals(CopyStatus.LOST, copy.getStatus());
        assertFalse(copy.isAvailable());
    }

    @Test
    void borrowedCopyCannotBeMarkedLost() {
        student.borrow(copy, DAY);

        assertThrows(
            IllegalStateException.class,
            () -> copy.markLost()
        );
    }

@Test
void objectDiagramSituation() {

    Author a1 = new Author("Author One");
    Author a2 = new Author("Author Two");

    Book b = new Book(
        "978-0-00-000002-8",
        "Java Programming",
        2024,
        a1
    );

    b.addAuthor(a2);

    Copy c1 = new Copy("C-001", b);
    Copy c2 = new Copy("C-002", b);

    Member s = new StudentMember(
        "S-01", "Student",
        "student@example.org", "L3"
    );

    Member t = new TeacherMember(
        "T-01", "Teacher",
        "teacher@example.org", "CS"
    );

    Loan l1 = s.borrow(c1, DAY);
    Loan l2 = s.borrow(c2, DAY);

    Reservation r = t.reserve(b, DAY.plusDays(1));

    assertTrue(b.getAuthors().contains(a1));
    assertTrue(b.getAuthors().contains(a2));

    assertTrue(a1.getBooks().contains(b));
    assertTrue(a2.getBooks().contains(b));

    assertTrue(b.getCopies().contains(c1));
    assertTrue(b.getCopies().contains(c2));

    assertTrue(s.getLoans().contains(l1));
    assertTrue(s.getLoans().contains(l2));

    assertTrue(c1.getLoans().contains(l1));
    assertTrue(c2.getLoans().contains(l2));

    assertEquals(CopyStatus.BORROWED, c1.getStatus());
    assertEquals(CopyStatus.BORROWED, c2.getStatus());

    assertTrue(t.getReservations().contains(r));
    assertTrue(b.getReservations().contains(r));
}

}

