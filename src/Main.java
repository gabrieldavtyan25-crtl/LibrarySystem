import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.time.Year;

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

                int choice;

                while(true)
                {
                    try
                    {
                        System.out.print("Choose: ");
                        String input = scanner.nextLine().strip();
                        choice = Integer.parseInt(input);
                    }
                    catch (NumberFormatException e)
                    {
                        System.out.println("Please enter a valid menu choice!");
                        continue;
                    }

                    break;
                }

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
        catch (RuntimeException e)
        {
            System.out.println("Unexpected application error!");
            e.printStackTrace();
        }
    }

    public static void addBook(Connection connection, Scanner scanner) throws SQLException
    {
        int currentYear = Year.now().getValue();

        String title;

        while (true)
        {
            System.out.print("Enter book title: ");
            title = scanner.nextLine().strip();

            if (title.isEmpty())
            {
                System.out.println("Book title cannot be empty!");
                continue;
            }

            break;
        }

        int year;

        while(true)
        {
            try
            {
                System.out.print("Enter book year: ");
                String input = scanner.nextLine().strip();
                year = Integer.parseInt(input);
            }
            catch (NumberFormatException e)
            {
                System.out.println("Please enter a valid year!");
                continue;
            }

            if(year <= 0 || year > currentYear)
            {
                System.out.println("Invalid year!");
                continue;
            }

            break;
        }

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
                int authorChoice;

                try
                {
                    System.out.print("Your choice: ");
                    String input = scanner.nextLine().strip();
                    authorChoice = Integer.parseInt(input);
                }
                catch (NumberFormatException e)
                {
                    System.out.println("Please enter a valid author number!");
                    continue;
                }

                if(authorChoice >= 1 && authorChoice <= authorIds.size())
                {
                    authorId = authorIds.get(authorChoice - 1);
                    break;
                }

                System.out.println("Invalid author choice! ");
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
                int genreChoice;

                try
                {
                    System.out.print("Your choice: ");
                    String input = scanner.nextLine().strip();
                    genreChoice = Integer.parseInt(input);
                }
                catch (NumberFormatException e)
                {
                    System.out.println("Please enter a valid genre number!");
                    continue;
                }

                if(genreChoice >= 1 && genreChoice <= genreIds.size())
                {
                    genreId = genreIds.get(genreChoice - 1);
                    break;
                }

                System.out.println("Invalid genre choice! ");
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

            if (rows == 1)
            {
                System.out.println("Book added successfully!");
            }
            else
            {
                System.out.println("Book was not added!");
            }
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
            boolean found = false;

            while (showResultSet.next())
            {
                found = true;

                int id = showResultSet.getInt("id");
                String title = showResultSet.getString("title");
                int year = showResultSet.getInt("year");
                String author = showResultSet.getString("author");
                String genre = showResultSet.getString("genre");

                System.out.println(id + " | " + title + " | " + year + " | " + author + " | " + genre);
            }

            if (!found)
            {
                System.out.println("No books available.");
            }
        }
    }

    public static void searchBook(Connection connection, Scanner scanner) throws SQLException
    {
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
            String searchTitle;
            while(true)
            {
                System.out.print("Enter book title: ");
                searchTitle = scanner.nextLine().strip();

                if(searchTitle.isEmpty())
                {
                    System.out.println("Book title cannot be empty!");
                    continue;
                }

                break;
            }

            searchStatement.setString(1, searchTitle);

            try (ResultSet searchResultSet = searchStatement.executeQuery())
            {
                boolean found = false;

                while (searchResultSet.next())
                {
                    found = true;

                    int id = searchResultSet.getInt("id");
                    String title = searchResultSet.getString("title");
                    int year = searchResultSet.getInt("year");
                    String author = searchResultSet.getString("author");
                    String genre = searchResultSet.getString("genre");

                    System.out.println(id + " | " + title + " | " + year + " | " + author + " | " + genre);
                }

                if (!found)
                {
                    System.out.println("Book not found!");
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
            int id;

            while(true)
            {
                try
                {
                    System.out.print("Enter book id: ");
                    String input = scanner.nextLine().strip();
                    id = Integer.parseInt(input);
                }
                catch (NumberFormatException e)
                {
                    System.out.println("Please enter a valid ID!");
                    continue;
                }

                if (id <= 0)
                {
                    System.out.println("ID must be positive!");
                    continue;
                }

                break;
            }

            deleteStatement.setInt(1, id);

            int rows = deleteStatement.executeUpdate();

            if(rows == 1)
            {
                System.out.println("Book deleted successfully!");
            }
            else
            {
                System.out.println("Book not found!");
            }
        }
    }

    public static void updateBook(Connection connection, Scanner scanner) throws SQLException
    {
        int currentYear = Year.now().getValue();

        int bookId;

        while(true)
        {
            try
            {
                System.out.print("Enter book id: ");
                String input = scanner.nextLine().strip();
                bookId = Integer.parseInt(input);
            }
            catch (NumberFormatException e)
            {
                System.out.println("Please enter a valid ID!");
                continue;
            }

            if (bookId <= 0)
            {
                System.out.println("ID must be positive!");
                continue;
            }

            break;
        }

        String newTitle;

        while (true)
        {
            System.out.println("Enter book title: ");
            newTitle = scanner.nextLine().strip();

            if(newTitle.isEmpty())
            {
                System.out.println("Book title cannot be empty!");
                continue;
            }

            break;
        }

        int newYear;

        while (true)
        {
            try
            {
                System.out.println("Enter book year: ");
                String input = scanner.nextLine().strip();
                newYear = Integer.parseInt(input);
            }
            catch (NumberFormatException e)
            {
                System.out.println("Please enter a valid year!");
                continue;
            }

            if (newYear <= 0 || newYear > currentYear)
            {
                System.out.println("Invalid year!");
                continue;
            }

            break;
        }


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
                int authorChoice;

                try
                {
                    System.out.print("Your choice: ");
                    String input = scanner.nextLine().strip();
                    authorChoice = Integer.parseInt(input);
                }
                catch (NumberFormatException e)
                {
                    System.out.println("Please enter a valid author choice!");
                    continue;
                }

                if(authorChoice >= 1 && authorChoice <= authorIds.size())
                {
                    authorId = authorIds.get(authorChoice - 1);
                    break;
                }

                System.out.println("Invalid author choice!");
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
                int genreChoice;

                try
                {
                    System.out.print("Your choice: ");
                    String input = scanner.nextLine().strip();
                    genreChoice = Integer.parseInt(input);
                }
                catch (NumberFormatException e)
                {
                    System.out.println("Please enter a valid genre choice!");
                    continue;
                }

                if(genreChoice >= 1 && genreChoice <= genreIds.size())
                {
                    genreId = genreIds.get(genreChoice - 1);
                    break;
                }

                System.out.println("Invalid genre choice!");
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

            if (rows == 1)
            {
                System.out.println("Book updated successfully!");
            }
            else
            {
                System.out.println("Book not found!");
            }
        }
    }
}