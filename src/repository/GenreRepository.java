package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Optional;

import model.Genre;

public class GenreRepository
{
    private final Connection connection;

    public GenreRepository(Connection connection)
    {
        this.connection = connection;
    }

    public int addGenre(Genre genre) throws SQLException
    {
        String sql =
                "INSERT INTO genres(name) " +
                        "VALUES (?)";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, genre.getName());

            return statement.executeUpdate();
        }
    }

    public ArrayList<Genre> getAllGenres() throws SQLException
    {
        ArrayList<Genre> genres = new ArrayList<>();

        String sql =
                "SELECT " +
                        "genres.id, " +
                        "genres.name " +
                        "FROM genres";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                genres.add(new Genre(resultSet.getInt("id"), resultSet.getString("name")));
            }
        }

        return genres;
    }

    public Optional<Genre> getGenreById(int genreId) throws SQLException
    {
        String sql =
                "SELECT " +
                        "genres.id, " +
                        "genres.name " +
                        "FROM genres " +
                        "WHERE genres.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, genreId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    Genre genre = new Genre(resultSet.getInt("id"), resultSet.getString("name"));

                    return Optional.of(genre);
                }
            }
        }

        return Optional.empty();
    }

    public ArrayList<Genre> getGenresByName(String genreName) throws SQLException
    {
        ArrayList<Genre> genres = new ArrayList<>();

        String sql =
                "SELECT " +
                        "genres.id, " +
                        "genres.name " +
                        "FROM genres " +
                        "WHERE genres.name ILIKE ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, "%" + genreName + "%");

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    Genre genre = new Genre(resultSet.getInt("id"), resultSet.getString("name"));

                    genres.add(genre);
                }
            }
        }

        return genres;
    }

    public int updateGenre(Genre genre) throws SQLException
    {
        String sql =
                "UPDATE genres " +
                        "SET name = ? " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, genre.getName());
            statement.setInt(2, genre.getId());

            return statement.executeUpdate();
        }
    }

    public int deleteGenre(int genreId) throws SQLException
    {
        String sql =
                "DELETE FROM genres " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, genreId);

            return statement.executeUpdate();
        }
    }
}
