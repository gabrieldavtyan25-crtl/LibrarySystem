package repository;

import model.Author;
import model.Book;
import model.BookCopy;
import model.Genre;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class BookCopyRepository
{
    private final Connection connection;

    public BookCopyRepository(Connection connection)
    {
        this.connection = connection;
    }

    public int addBookCopy(BookCopy bookCopy) throws SQLException
    {
        String sql =
                "INSERT INTO book_copies(book_id) " +
                        "VALUES (?)";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookCopy.getBook().getId());

            return statement.executeUpdate();
        }
    }

    public ArrayList<BookCopy> getAllBookCopies() throws SQLException
    {
        ArrayList<BookCopy> bookCopies = new ArrayList<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "book_copies.id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM book_copies " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                bookCopies.add(mapBookCopy(resultSet, books, authors, genres));
            }
        }

        return bookCopies;
    }

    public Optional<BookCopy> getBookCopyById(int bookCopyId) throws SQLException
    {
        String sql =
                "SELECT " +
                        "book_copies.id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id," +
                        "authors.name AS author," +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM book_copies " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE book_copies.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookCopyId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    int id = resultSet.getInt("id");
                    int bookId = resultSet.getInt("book_id");
                    String title = resultSet.getString("title");
                    int year = resultSet.getInt("year");
                    Author author = new Author(resultSet.getInt("author_id"), resultSet.getString("author"));
                    Genre genre = new Genre(resultSet.getInt("genre_id"), resultSet.getString("genre"));

                    Book book = new Book(bookId, title, year, author, genre);
                    BookCopy bookCopy = new BookCopy(id, book);

                    return Optional.of(bookCopy);
                }
            }
        }

        return Optional.empty();
    }

    public ArrayList<BookCopy> getBookCopiesByBookId(int bookId) throws SQLException
    {
        ArrayList<BookCopy> bookCopies = new ArrayList<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "book_copies.id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id," +
                        "authors.name AS author," +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM book_copies " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE books.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    bookCopies.add(mapBookCopy(resultSet, books, authors, genres));
                }
            }
        }

        return bookCopies;
    }

    public int deleteBookCopy(int bookCopyId) throws SQLException
    {
        String sql =
                "DELETE FROM book_copies " +
                        "WHERE book_copies.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookCopyId);

            return statement.executeUpdate();
        }
    }

    public ArrayList<BookCopy> getAvailableBookCopies() throws SQLException
    {
        ArrayList<BookCopy> bookCopies = new ArrayList<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "book_copies.id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM book_copies " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE NOT EXISTS " +
                        "( " +
                        "SELECT 1 " +
                        "FROM borrowings " +
                        "WHERE borrowings.book_copy_id = book_copies.id " +
                        "AND borrowings.return_date IS NULL " +
                        ")";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                bookCopies.add(mapBookCopy(resultSet, books, authors, genres));
            }
        }

        return bookCopies;
    }

    public ArrayList<BookCopy> getAvailableBookCopiesByBookId(int bookId) throws SQLException
    {
        ArrayList<BookCopy> bookCopies = new ArrayList<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "book_copies.id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM book_copies " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE books.id = ? " +
                        "AND NOT EXISTS " +
                        "( " +
                        "SELECT 1 " +
                        "FROM borrowings " +
                        "WHERE borrowings.book_copy_id = book_copies.id " +
                        "AND borrowings.return_date IS NULL " +
                        ")";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    bookCopies.add(mapBookCopy(resultSet, books, authors, genres));
                }
            }
        }

        return bookCopies;
    }

    public boolean isBookCopyAvailable(int bookCopyId) throws SQLException
    {
        String sql =
                "SELECT EXISTS" +
                        "( " +
                        "SELECT 1  " +
                        "FROM book_copies " +
                        "WHERE book_copies.id = ? " +
                        "AND NOT EXISTS " +
                        "( " +
                        "SELECT 1 " +
                        "FROM borrowings " +
                        "WHERE borrowings.book_copy_id = book_copies.id " +
                        "AND borrowings.return_date IS NULL " +
                        "))";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookCopyId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    return resultSet.getBoolean(1);
                }
            }
        }

        return false;
    }

    private Book mapBook(ResultSet resultSet, Map<Integer, Book> books, Map<Integer, Author> authors, Map<Integer, Genre> genres) throws SQLException
    {
        int bookId = resultSet.getInt("book_id");
        String bookTitle = resultSet.getString("title");
        int bookYear = resultSet.getInt("year");
        int authorId = resultSet.getInt("author_id");
        int genreId = resultSet.getInt("genre_id");

        if(!authors.containsKey(authorId))
        {
            Author author = new Author(authorId, resultSet.getString("author"));
            authors.put(authorId, author);
        }

        if(!genres.containsKey(genreId))
        {
            Genre genre = new Genre(genreId, resultSet.getString("genre"));
            genres.put(genreId, genre);
        }

        if(!books.containsKey(bookId))
        {
            Book book = new Book(bookId, bookTitle, bookYear, authors.get(authorId), genres.get(genreId));
            books.put(bookId, book);
        }

        return books.get(bookId);
    }

    private BookCopy mapBookCopy(ResultSet resultSet, Map<Integer, Book> books, Map<Integer, Author> authors, Map<Integer, Genre> genres) throws SQLException
    {
        int bookCopyId = resultSet.getInt("id");
        Book book = mapBook(resultSet, books, authors, genres);

        return new BookCopy(bookCopyId, book);
    }
}
