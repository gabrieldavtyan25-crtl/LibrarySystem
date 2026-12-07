package model;

import java.time.LocalDate;

public class Borrowing
{
    private int id;
    private User user;
    private BookCopy bookCopy;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Borrowing(User user, BookCopy bookCopy, LocalDate dueDate)
    {
        this.user = user;
        this.bookCopy = bookCopy;
        this.dueDate = dueDate;
    }

    public Borrowing(int id, User user, BookCopy bookCopy, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate)
    {
        this.id = id;
        this.user = user;
        this.bookCopy = bookCopy;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getId()
    {
        return this.id;
    }

    public User getUser()
    {
        return this.user;
    }

    public BookCopy getBookCopy()
    {
        return this.bookCopy;
    }

    public LocalDate getBorrowDate()
    {
        return this.borrowDate;
    }

    public LocalDate getDueDate()
    {
        return this.dueDate;
    }

    public LocalDate getReturnDate()
    {
        return this.returnDate;
    }
}