package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Optional;

import model.Author;

public class AuthorRepository
{
    private final Connection connection;

    public AuthorRepository(Connection connection)
    {
        this.connection = connection;
    }

    public int addAuthor(Author author) throws SQLException
    {
        String sql =
                "INSERT INTO authors(name) " +
                        "VALUES (?)";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, author.getName());

            return statement.executeUpdate();
        }
    }

    public ArrayList<Author> getAllAuthors() throws SQLException
    {
        ArrayList<Author> authors = new ArrayList<>();

        String sql =
                "SELECT " +
                        "authors.id, " +
                        "authors.name " +
                        "FROM authors";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                authors.add(new Author(resultSet.getInt("id"), resultSet.getString("name")));
            }
        }

        return authors;
    }

    public Optional<Author> getAuthorById(int authorId) throws SQLException
    {
        String sql =
                "SELECT " +
                        "authors.id, " +
                        "authors.name " +
                        "FROM authors " +
                        "WHERE authors.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, authorId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    Author author = new Author(resultSet.getInt("id"), resultSet.getString("name"));

                    return Optional.of(author);
                }
            }
        }

        return Optional.empty();
    }

    public ArrayList<Author> getAuthorsByName(String authorName) throws SQLException
    {
        ArrayList<Author> authors = new ArrayList<>();

        String sql =
                "SELECT " +
                        "authors.id, " +
                        "authors.name " +
                        "FROM authors " +
                        "WHERE authors.name ILIKE ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, "%" + authorName + "%");

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    Author author = new Author(resultSet.getInt("id"), resultSet.getString("name"));

                    authors.add(author);
                }
            }
        }

        return authors;
    }

    public int updateAuthor(Author author) throws SQLException
    {
        String sql =
                "UPDATE authors " +
                        "SET name = ? " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, author.getName());
            statement.setInt(2, author.getId());

            return statement.executeUpdate();
        }
    }

    public int deleteAuthor(int authorId) throws SQLException
    {
        String sql =
                "DELETE FROM authors " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, authorId);

            return statement.executeUpdate();
        }
    }
}
