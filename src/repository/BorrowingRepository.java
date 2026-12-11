package repository;

import model.Author;
import model.Book;
import model.BookCopy;
import model.Borrowing;
import model.Genre;
import model.User;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class BorrowingRepository
{
    private final Connection connection;

    public BorrowingRepository(Connection connection)
    {
        this.connection = connection;
    }

    public int addBorrowing(Borrowing borrowing) throws SQLException
    {
        String sql =
                "INSERT INTO borrowings(user_id, book_copy_id, due_date) " +
                        "VALUES (?, ?, ?)";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, borrowing.getUser().getId());
            statement.setInt(2, borrowing.getBookCopy().getId());
            statement.setObject(3, borrowing.getDueDate());

            return statement.executeUpdate();
        }
    }

    public ArrayList<Borrowing> getAllBorrowings() throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
            }
        }

        return borrowings;
    }

    public Optional<Borrowing> getBorrowingById(int borrowingId) throws SQLException
    {
        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE borrowings.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, borrowingId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    int id = resultSet.getInt("id");
                    int userId = resultSet.getInt("user_id");
                    String userName = resultSet.getString("user_name");
                    String email = resultSet.getString("email");
                    LocalDate registrationDate = resultSet.getObject("registration_date", LocalDate.class);
                    User user = new User(userId, userName, email, registrationDate);
                    int bookId = resultSet.getInt("book_id");
                    String title = resultSet.getString("title");
                    int year = resultSet.getInt("year");
                    Author author = new Author(resultSet.getInt("author_id"), resultSet.getString("author"));
                    Genre genre = new Genre(resultSet.getInt("genre_id"), resultSet.getString("genre"));
                    Book book = new Book(bookId, title, year, author, genre);
                    int bookCopyId = resultSet.getInt("book_copy_id");
                    BookCopy bookCopy = new BookCopy(bookCopyId, book);
                    LocalDate borrowDate = resultSet.getObject("borrow_date", LocalDate.class);
                    LocalDate dueDate = resultSet.getObject("due_date", LocalDate.class);
                    LocalDate returnDate = resultSet.getObject("return_date", LocalDate.class);

                    Borrowing borrowing = new Borrowing(id, user, bookCopy, borrowDate, dueDate, returnDate);

                    return Optional.of(borrowing);
                }
            }

            return Optional.empty();
        }
    }

    public ArrayList<Borrowing> getBorrowingsByUser(int userId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE users.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByBookCopy(int bookCopyId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE book_copies.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, bookCopyId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByBook(int bookId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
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
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByAuthor(int authorId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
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
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByGenre(int genreId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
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
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByBorrowDateRange(LocalDate startDate, LocalDate endDate) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE 1 = 1 ");

        if(startDate != null)
        {
            sql.append("AND borrowings.borrow_date >= ? ");
        }

        if(endDate != null)
        {
            sql.append("AND borrowings.borrow_date <= ? ");
        }

        try(PreparedStatement statement = this.connection.prepareStatement(sql.toString()))
        {
            int parameterIndex = 1;

            if(startDate != null)
            {
                statement.setObject(parameterIndex++, startDate);
            }

            if(endDate != null)
            {
                statement.setObject(parameterIndex++, endDate);
            }

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByDueDateRange(LocalDate startDate, LocalDate endDate) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE 1 = 1 ");

        if(startDate != null)
        {
            sql.append("AND borrowings.due_date >= ? ");
        }

        if(endDate != null)
        {
            sql.append("AND borrowings.due_date <= ? ");
        }

        try(PreparedStatement statement = this.connection.prepareStatement(sql.toString()))
        {
            int parameterIndex = 1;

            if(startDate != null)
            {
                statement.setObject(parameterIndex++, startDate);
            }

            if(endDate != null)
            {
                statement.setObject(parameterIndex++, endDate);
            }

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getBorrowingsByReturnDateRange(LocalDate startDate, LocalDate endDate) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE 1 = 1 " +
                        "AND borrowings.return_date IS NOT NULL ");

        if(startDate != null)
        {
            sql.append("AND borrowings.return_date >= ? ");
        }

        if(endDate != null)
        {
            sql.append("AND borrowings.return_date <= ? ");
        }

        try(PreparedStatement statement = this.connection.prepareStatement(sql.toString()))
        {
            int parameterIndex = 1;

            if(startDate != null)
            {
                statement.setObject(parameterIndex++, startDate);
            }

            if(endDate != null)
            {
                statement.setObject(parameterIndex++, endDate);
            }

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getActiveBorrowings() throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE borrowings.return_date IS NULL";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getOverdueBorrowings() throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE borrowings.due_date < CURRENT_DATE " +
                        "AND borrowings.return_date IS NULL";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getActiveBorrowingsByUser(int userId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE borrowings.user_id = ? " +
                        "AND borrowings.return_date IS NULL";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public ArrayList<Borrowing> getOverdueBorrowingsByUser(int userId) throws SQLException
    {
        ArrayList<Borrowing> borrowings = new ArrayList<>();
        Map<Integer, User> users = new HashMap<>();
        Map<Integer, BookCopy> bookCopies = new HashMap<>();
        Map<Integer, Book> books = new HashMap<>();
        Map<Integer, Author> authors = new HashMap<>();
        Map<Integer, Genre> genres = new HashMap<>();

        String sql =
                "SELECT " +
                        "borrowings.id, " +
                        "users.id AS user_id, " +
                        "users.name AS user_name, " +
                        "users.email, " +
                        "users.registration_date, " +
                        "book_copies.id AS book_copy_id, " +
                        "books.id AS book_id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.id AS author_id, " +
                        "authors.name AS author, " +
                        "genres.id AS genre_id, " +
                        "genres.name AS genre, " +
                        "borrowings.borrow_date, " +
                        "borrowings.due_date, " +
                        "borrowings.return_date " +
                        "FROM borrowings " +
                        "JOIN users ON borrowings.user_id = users.id " +
                        "JOIN book_copies ON borrowings.book_copy_id = book_copies.id " +
                        "JOIN books ON book_copies.book_id = books.id " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE borrowings.due_date < CURRENT_DATE " +
                        "AND borrowings.return_date IS NULL " +
                        "AND borrowings.user_id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    borrowings.add(mapBorrowing(resultSet, users, bookCopies, books, authors, genres));
                }
            }
        }

        return borrowings;
    }

    public boolean hasActiveBorrowings(int userId) throws SQLException
    {
        String sql =
                "SELECT EXISTS " +
                        "( " +
                        "SELECT 1 " +
                        "FROM borrowings " +
                        "WHERE user_id = ? " +
                        "AND return_date IS NULL " +
                        ")";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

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

    public int returnBorrowing(int borrowingId) throws SQLException
    {
        String sql =
                "UPDATE borrowings " +
                        "SET return_date = CURRENT_DATE " +
                        "WHERE id = ? " +
                        "AND return_date IS NULL";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, borrowingId);

            return statement.executeUpdate();
        }
    }

    public int extendDueDate(int borrowingId, LocalDate newDueDate) throws SQLException
    {
        String sql =
                "UPDATE borrowings " +
                        "SET due_date = ? " +
                        "WHERE id = ? " +
                        "AND return_date IS NULL";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setObject(1, newDueDate);
            statement.setInt(2, borrowingId);

            return statement.executeUpdate();
        }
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

    private BookCopy mapBookCopy(ResultSet resultSet, Map<Integer, BookCopy> bookCopies, Map<Integer, Book> books, Map<Integer, Author> authors, Map<Integer, Genre> genres) throws SQLException
    {
        int bookCopyId = resultSet.getInt("book_copy_id");

        if(!bookCopies.containsKey(bookCopyId))
        {
            Book book = mapBook(resultSet, books, authors, genres);
            BookCopy bookCopy = new BookCopy(bookCopyId, book);
            bookCopies.put(bookCopyId, bookCopy);
        }

        return bookCopies.get(bookCopyId);
    }

    private User mapUser(ResultSet resultSet, Map<Integer, User> users) throws SQLException
    {
        int userId = resultSet.getInt("user_id");

        if(!users.containsKey(userId))
        {
            String userName = resultSet.getString("user_name");
            String email = resultSet.getString("email");
            LocalDate registrationDate = resultSet.getObject("registration_date", LocalDate.class);
            User user = new User(userId, userName, email, registrationDate);
            users.put(userId, user);
        }

        return users.get(userId);
    }

    private Borrowing mapBorrowing(ResultSet resultSet, Map<Integer, User> users, Map<Integer, BookCopy> bookCopies, Map<Integer, Book> books, Map<Integer, Author> authors, Map<Integer, Genre> genres) throws SQLException
    {
        int id = resultSet.getInt("id");
        User user = mapUser(resultSet, users);
        BookCopy bookCopy = mapBookCopy(resultSet, bookCopies, books, authors, genres);
        LocalDate borrowDate = resultSet.getObject("borrow_date", LocalDate.class);
        LocalDate dueDate = resultSet.getObject("due_date", LocalDate.class);
        LocalDate returnDate = resultSet.getObject("return_date", LocalDate.class);

        return new Borrowing(id, user, bookCopy, borrowDate, dueDate, returnDate);
    }
}
