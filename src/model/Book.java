package model;

public class Book
{
    private int id;
    private String title;
    private int year;
    private Author author;
    private Genre genre;

    public Book(String title, int year, Author author, Genre genre)
    {
        this.title = title;
        this.year = year;
        this.author = author;
        this.genre = genre;
    }

    public Book(int id, String title, int year, Author author, Genre genre)
    {
        this.id = id;
        this.title = title;
        this.year = year;
        this.author = author;
        this.genre = genre;
    }

    public int getId()
    {
        return this.id;
    }

    public String getTitle()
    {
        return this.title;
    }

    public int getYear()
    {
        return this.year;
    }

    public Author getAuthor()
    {
        return this.author;
    }

    public Genre getGenre()
    {
        return this.genre;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public void setYear(int year)
    {
        this.year = year;
    }

    public void setAuthor(Author author)
    {
        this.author = author;
    }

    public void setGenre(Genre genre)
    {
        this.genre = genre;
    }

    @Override
    public String toString()
    {
        return "Book #" + this.id + " | " + this.title + " | " + this.year + " | " + this.author.getName() + " | " + this.genre.getName();
    }
}
