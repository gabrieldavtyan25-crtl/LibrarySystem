package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import model.Book;
import model.Author;
import model.Genre;

public class BookRepository
{
    private final Connection connection;

    public BookRepository(Connection connection)
    {
        this.connection = connection;
    }

    public int addBook(Book book) throws SQLException
    {
        String sql =
                "INSERT INTO books(title, year, author_id, genre_id) " +
                        "VALUES (?, ?, ?, ?)";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, book.getTitle());
            statement.setInt(2, book.getYear());
            statement.setInt(3, book.getAuthor().getId());
            statement.setInt(4, book.getGenre().getId());

            return statement.executeUpdate();
        }
    }

    public ArrayList<Book> getAllBooks() throws SQLException
    {
        ArrayList<Book> books = new ArrayList<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "genres.id AS genre_id, " +
                        "authors.name AS author, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                books.add(mapBook(resultSet, authors, genres));
            }
        }

        return books;
    }

    public Optional<Book> getBookById(int bookId) throws SQLException
    {
        String sql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE books.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    int id = resultSet.getInt("id");
                    String title = resultSet.getString("title");
                    int year = resultSet.getInt("year");
                    Author author = new Author(resultSet.getInt("author_id"), resultSet.getString("author"));
                    Genre genre = new Genre(resultSet.getInt("genre_id"), resultSet.getString("genre"));

                    Book book = new Book(id, title, year, author, genre);

                    return Optional.of(book);
                }
            }
        }

        return Optional.empty();
    }

    public ArrayList<Book> getBooksByTitle(String bookTitle) throws SQLException
    {
        ArrayList<Book> books = new ArrayList<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE books.title ILIKE ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, "%" + bookTitle + "%");

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    books.add(mapBook(resultSet, authors, genres));
                }
            }
        }

        return books;
    }

    public ArrayList<Book> getBooksByYear(int bookYear) throws SQLException
    {
        ArrayList<Book> books = new ArrayList<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE books.year = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookYear);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    books.add(mapBook(resultSet, authors, genres));
                }
            }
        }

        return books;
    }

    public ArrayList<Book> getBooksByAuthor(int authorId) throws SQLException
    {
        ArrayList<Book> books = new ArrayList<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE authors.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, authorId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    books.add(mapBook(resultSet, authors, genres));
                }
            }
        }

        return books;
    }

    public ArrayList<Book> getBooksByGenre(int genreId) throws SQLException
    {
        ArrayList<Book> books = new ArrayList<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE genres.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, genreId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    books.add(mapBook(resultSet, authors, genres));
                }
            }
        }

        return books;
    }

    public int updateBook(Book book) throws SQLException
    {
        String sql =
                "UPDATE books " +
                        "SET title = ?, year = ?, author_id = ?, genre_id = ? " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, book.getTitle());
            statement.setInt(2, book.getYear());
            statement.setInt(3, book.getAuthor().getId());
            statement.setInt(4, book.getGenre().getId());
            statement.setInt(5, book.getId());

            return statement.executeUpdate();
        }
    }

    public int deleteBook(int bookId) throws SQLException
    {
        String sql =
                "DELETE FROM books " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookId);

            return statement.executeUpdate();
        }
    }

    private Book mapBook(ResultSet resultSet, Map<Integer, Author> authors, Map<Integer, Genre> genres) throws SQLException
    {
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

        int id = resultSet.getInt("id");
        String title = resultSet.getString("title");
        int year = resultSet.getInt("year");

        return new Book(id, title, year, authors.get(authorId), genres.get(genreId));
    }
}