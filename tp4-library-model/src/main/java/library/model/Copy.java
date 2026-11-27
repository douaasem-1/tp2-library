
package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Copy {

    private String inventoryNumber;
    private CopyStatus status;
    private Book book;

    private List<Loan> loans = new ArrayList<>();

    public Copy(String inventoryNumber, Book book) {
        if (book == null) {
            throw new IllegalArgumentException("A copy must belong to a book");
        }

        this.inventoryNumber = inventoryNumber;
        this.book = book;
        this.status = CopyStatus.AVAILABLE;

        book.addCopy(this);
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public Book getBook() {
        return book;
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    void addLoan(Loan loan) {
        loans.add(loan);
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public Loan getCurrentLoan() {
        for (Loan loan : loans) {
            if (loan.getReturnDate() == null) {
                return loan;
            }
        }

        return null;
    }

    void markBorrowed() {
        status = CopyStatus.BORROWED;
    }

    void markAvailable() {
        status = CopyStatus.AVAILABLE;
    }

    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException(
                "Only an available copy can be marked lost"
            );
        }

        status = CopyStatus.LOST;
    }
}