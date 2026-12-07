package model;

public class BookCopy
{
    private int id;
    private Book book;

    public BookCopy(Book book)
    {
        this.book = book;
    }

    public BookCopy(int id, Book book)
    {
        this.id = id;
        this.book = book;
    }

    public int getId()
    {
        return this.id;
    }

    public Book getBook()
    {
        return this.book;
    }

    @Override
    public String toString()
    {
        return "BookCopy #" + this.id + " | " + this.book.getTitle();
    }
}