import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        try(Connection connection = DriverManager.getConnection(url, user, password))
        {
            Scanner scanner = new Scanner(System.in);

            while (true)
            {
                System.out.println("\n===== LIBRARY =====");
                System.out.println("1. Add book");
                System.out.println("2. Show books");
                System.out.println("3. Search book");
                System.out.println("4. Delete book");
                System.out.println("5. Update book");
                System.out.println("6. Exit");

                System.out.print("Choose: ");
                int choice = scanner.nextInt();

                if(choice == 1)
                {
                    addBook(connection, scanner);
                }
                else if (choice == 2)
                {
                    showBooks(connection);
                }
                else if (choice == 3)
                {
                    searchBook(connection, scanner);
                }
                else if (choice == 4)
                {
                    deleteBook(connection, scanner);
                }
                else if (choice == 5)
                {
                    updateBook(connection, scanner);
                }
                else if (choice == 6)
                {
                    return;
                }
                else
                {
                    System.out.println("Invalid menu choice.");
                }
            }
        }
        catch (SQLException e)
        {
            System.out.println("Database error!");
            e.printStackTrace();
        }
    }

    public static void addBook(Connection connection, Scanner scanner) throws SQLException
    {
        scanner.nextLine();

        System.out.print("Enter book title: ");
        String title = scanner.nextLine();

        System.out.print("Enter book year: ");
        int year = scanner.nextInt();

        String authorSql =
                "SELECT id, name FROM authors";

        int authorId;

        try(PreparedStatement authorStatement = connection.prepareStatement(authorSql);
            ResultSet authorResultSet = authorStatement.executeQuery())
        {
            ArrayList<Integer> authorIds = new ArrayList<>();

            System.out.println("Choose author: ");

            while (authorResultSet.next())
            {
                int id = authorResultSet.getInt("id");
                String name = authorResultSet.getString("name");
                authorIds.add(id);

                System.out.println(authorIds.size() + " | " + name);
            }

            if (authorIds.isEmpty())
            {
                System.out.println("There are no authors available.");
                return;
            }

            while(true)
            {
                System.out.print("Your choice: ");
                int authorChoice = scanner.nextInt();

                if(authorChoice >= 1 && authorChoice <= authorIds.size())
                {
                    authorId = authorIds.get(authorChoice - 1);
                    break;
                }

                System.out.println("Invalid author choice: ");
            }
        }

        String genreSql =
                "SELECT id, name FROM genres";

        int genreId;

        try(PreparedStatement genreStatement = connection.prepareStatement(genreSql);
            ResultSet genreResultSet = genreStatement.executeQuery())
        {
            ArrayList<Integer> genreIds = new ArrayList<>();

            System.out.println("Choose genre: ");

            while (genreResultSet.next())
            {
                int id = genreResultSet.getInt("id");
                String name = genreResultSet.getString("name");
                genreIds.add(id);

                System.out.println(genreIds.size() + " | " + name);
            }

            if (genreIds.isEmpty())
            {
                System.out.println("There are no genres available.");
                return;
            }

            while(true)
            {
                System.out.print("Your choice: ");
                int genreChoice = scanner.nextInt();

                if(genreChoice >= 1 && genreChoice <= genreIds.size())
                {
                    genreId = genreIds.get(genreChoice - 1);
                    break;
                }

                System.out.println("Invalid genre choice: ");
            }
        }

        String insertSql =
                "INSERT INTO books(title, year, author_id, genre_id) " +
                        "VALUES (?, ?, ?, ?)";

        try(PreparedStatement insertStatement = connection.prepareStatement(insertSql))
        {
            insertStatement.setString(1, title);
            insertStatement.setInt(2, year);
            insertStatement.setInt(3, authorId);
            insertStatement.setInt(4, genreId);

            int rows = insertStatement.executeUpdate();

            System.out.println("Added: " + rows);
        }
    }

    public static void showBooks(Connection connection) throws SQLException
    {
        String  showSql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.name AS author, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id ";

        try(PreparedStatement showStatement = connection.prepareStatement(showSql);
            ResultSet showResultSet = showStatement.executeQuery())
        {
            while (showResultSet.next())
            {
                int id = showResultSet.getInt("id");
                String title = showResultSet.getString("title");
                int year = showResultSet.getInt("year");
                String author = showResultSet.getString("author");
                String genre = showResultSet.getString("genre");

                System.out.println(id + " | " + title + " | " + year + " | " + author + " | " + genre);
            }
        }
    }

    public static void searchBook(Connection connection, Scanner scanner) throws SQLException
    {
        scanner.nextLine();

        String searchSql =
                "SELECT " +
                        "books.id, " +
                        "books.title, " +
                        "books.year, " +
                        "authors.name AS author, " +
                        "genres.name AS genre " +
                        "FROM books " +
                        "JOIN authors ON books.author_id = authors.id " +
                        "JOIN genres ON books.genre_id = genres.id " +
                        "WHERE books.title = ? ";

        try(PreparedStatement searchStatement = connection.prepareStatement(searchSql))
        {
            System.out.print("Enter book title: ");
            String searchTitle = scanner.nextLine();

            searchStatement.setString(1, searchTitle);

            try(ResultSet searchResultSet = searchStatement.executeQuery())
            {
                while (searchResultSet.next())
                {
                    int id = searchResultSet.getInt("id");
                    String title = searchResultSet.getString("title");
                    int year = searchResultSet.getInt("year");
                    String author = searchResultSet.getString("author");
                    String genre = searchResultSet.getString("genre");

                    System.out.println(id + " | " + title + " | " + year + " | " + author + " | " + genre);
                }
            }
        }
    }

    public static void deleteBook(Connection connection, Scanner scanner) throws SQLException
    {
        String deleteSql =
                "DELETE FROM books " +
                        "WHERE id = ? ";

        try(PreparedStatement deleteStatement = connection.prepareStatement(deleteSql))
        {
            System.out.print("Enter book id: ");
            int id = scanner.nextInt();

            deleteStatement.setInt(1, id);

            int rows = deleteStatement.executeUpdate();

            System.out.println("Deleted: " + rows);
        }
    }

    public static void updateBook(Connection connection, Scanner scanner) throws SQLException
    {
        System.out.print("Enter book id: ");
        int bookId = scanner.nextInt();

        scanner.nextLine();

        System.out.println("Enter book title: ");
        String newTitle = scanner.nextLine();

        System.out.println("Enter book year: ");
        int newYear = scanner.nextInt();

        String authorSql =
                "SELECT id, name FROM authors";

        int authorId;

        try(PreparedStatement authorStatement = connection.prepareStatement(authorSql);
            ResultSet authorResultSet = authorStatement.executeQuery())
        {
            ArrayList<Integer> authorIds = new ArrayList<>();

            System.out.println("Choose author: ");

            while (authorResultSet.next())
            {
                int id = authorResultSet.getInt("id");
                String name = authorResultSet.getString("name");
                authorIds.add(id);

                System.out.println(authorIds.size() + " | " + name);
            }

            if (authorIds.isEmpty())
            {
                System.out.println("There are no authors available.");
                return;
            }

            while (true)
            {
                System.out.print("Your choice: ");
                int authorChoice = scanner.nextInt();

                if(authorChoice >= 1 && authorChoice <= authorIds.size())
                {
                    authorId = authorIds.get(authorChoice - 1);
                    break;
                }

                System.out.println("Invalid author choice: ");
            }
        }

        String genreSql =
                "SELECT id, name FROM genres";

        int genreId;

        try(PreparedStatement genreStatement = connection.prepareStatement(genreSql);
            ResultSet genreResultSet = genreStatement.executeQuery())
        {
            ArrayList<Integer> genreIds = new ArrayList<>();

            System.out.println("Choose genre: ");

            while (genreResultSet.next())
            {
                int id = genreResultSet.getInt("id");
                String name = genreResultSet.getString("name");
                genreIds.add(id);

                System.out.println(genreIds.size() + " | " + name);
            }

            if (genreIds.isEmpty())
            {
                System.out.println("There are no genres available.");
                return;
            }

            while (true)
            {
                System.out.print("Your choice: ");
                int genreChoice = scanner.nextInt();

                if(genreChoice >= 1 && genreChoice <= genreIds.size())
                {
                    genreId = genreIds.get(genreChoice - 1);
                    break;
                }

                System.out.println("Invalid genre choice: ");
            }
        }

        String updateSql =
                "UPDATE books " +
                        "SET title = ?, year = ?, author_id = ?, genre_id = ? " +
                        "WHERE id = ?";

        try(PreparedStatement updateStatement = connection.prepareStatement(updateSql))
        {
            updateStatement.setString(1, newTitle);
            updateStatement.setInt(2, newYear);
            updateStatement.setInt(3, authorId);
            updateStatement.setInt(4, genreId);
            updateStatement.setInt(5, bookId);

            int rows = updateStatement.executeUpdate();

            System.out.println("Updated: " + rows);
        }
    }
}