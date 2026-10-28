package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private Map<String, Book> books = new LinkedHashMap<>();
    private Map<String, Copy> copies = new LinkedHashMap<>();
    private Map<String, Member> members = new LinkedHashMap<>();
    private List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN");
        }

        copies.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy");
        }

        return copy;
    }

    public Loan lend(String memberNumber, String inventoryNumber,
                     LocalDate today) {
        Member member = members.get(memberNumber);

        if (member == null) {
            throw new IllegalArgumentException("Unknown member");
        }

        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy");
        }

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }

        int openLoans = 0;

        for (Loan loan : loans) {
            if (loan.isOpen()
                    && loan.getMember().getNumber().equals(memberNumber)) {
                openLoans++;
            }
        }

        if (openLoans >= 5) {
            throw new IllegalStateException("Member has 5 open loans");
        }

        Loan loan = new Loan(member, copy, today);
        loans.add(loan);
        copy.setAvailable(false);

        return loan;
    }

    public void returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy");
        }

        if (copy.isAvailable()) {
            throw new IllegalStateException("Copy is not on loan");
        }

        for (Loan loan : loans) {
            if (loan.getCopy() == copy && loan.isOpen()) {
                loan.setReturnDate(today);
                copy.setAvailable(true);
                return;
            }
        }

        throw new IllegalStateException("No open loan found");
    }

public List<Book> searchByTitle(String keyword) {
    List<Book> results = new ArrayList<>();

    for (Book book : books.values()) {
        if (book.getTitle().toLowerCase()
                .contains(keyword.toLowerCase())) {
            results.add(book);
        }
    }

    return results;
}

}