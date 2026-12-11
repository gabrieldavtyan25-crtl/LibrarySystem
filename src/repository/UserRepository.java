package repository;

import model.User;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

public class UserRepository
{
    private final Connection connection;

    public UserRepository(Connection connection)
    {
        this.connection = connection;
    }

    public int addUser(User user) throws SQLException
    {
        String sql =
                "INSERT INTO users(name, email) " +
                        "VALUES (?, ?)";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());

            return statement.executeUpdate();
        }
    }

    public ArrayList<User> getAllUsers() throws SQLException
    {
        ArrayList<User> users = new ArrayList<>();

        String sql =
                "SELECT " +
                        "users.id, " +
                        "users.name, " +
                        "users.email, " +
                        "users.registration_date " +
                        "FROM users";

        try(PreparedStatement statement = this.connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery())
        {
            while(resultSet.next())
            {
                users.add(mapUser(resultSet));
            }
        }

        return users;
    }

    public Optional<User> getUserById(int userId) throws SQLException
    {
        String sql =
                "SELECT " +
                        "users.id, " +
                        "users.name, " +
                        "users.email, " +
                        "users.registration_date " +
                        "FROM users " +
                        "WHERE users.id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    User user = mapUser(resultSet);

                    return Optional.of(user);
                }
            }
        }

        return Optional.empty();
    }

    public ArrayList<User> getUsersByName(String userName) throws SQLException
    {
        ArrayList<User> users = new ArrayList<>();

        String sql =
                "SELECT " +
                        "users.id, " +
                        "users.name, " +
                        "users.email, " +
                        "users.registration_date " +
                        "FROM users " +
                        "WHERE users.name ILIKE ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, "%" + userName + "%");

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    users.add(mapUser(resultSet));
                }
            }
        }

        return users;
    }

    public Optional<User> getUserByEmail(String userEmail) throws SQLException
    {
        String sql =
                "SELECT " +
                        "users.id, " +
                        "users.name, " +
                        "users.email, " +
                        "users.registration_date " +
                        "FROM users " +
                        "WHERE users.email = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, userEmail);

            try(ResultSet resultSet = statement.executeQuery())
            {
                if(resultSet.next())
                {
                    User user = mapUser(resultSet);

                    return Optional.of(user);
                }
            }
        }

        return Optional.empty();
    }

    public ArrayList<User> getUsersByRegistrationDate(LocalDate userRegistrationDate) throws SQLException
    {
        ArrayList<User> users = new ArrayList<>();

        String sql =
                "SELECT " +
                        "users.id, " +
                        "users.name, " +
                        "users.email, " +
                        "users.registration_date " +
                        "FROM users " +
                        "WHERE users.registration_date = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setObject(1, userRegistrationDate);

            try(ResultSet resultSet = statement.executeQuery())
            {
                while(resultSet.next())
                {
                    User user = mapUser(resultSet);

                    users.add(user);
                }
            }
        }

        return users;
    }

    public int updateUser(User user) throws SQLException
    {
        String sql =
                "UPDATE users " +
                        "SET name = ?, email = ? " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setInt(3, user.getId());

            return statement.executeUpdate();
        }
    }

    public int deleteUser(int userId) throws SQLException
    {
        String sql =
                "DELETE FROM users " +
                        "WHERE id = ?";

        try(PreparedStatement statement = this.connection.prepareStatement(sql))
        {
            statement.setInt(1, userId);

            return statement.executeUpdate();
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException
    {
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        String email = resultSet.getString("email");
        LocalDate registrationDate = resultSet.getObject("registration_date", LocalDate.class);

        return new User(id, name, email, registrationDate);
    }
}
