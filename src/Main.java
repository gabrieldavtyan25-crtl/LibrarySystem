import javax.swing.plaf.IconUIResource;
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

        try
        {
            Connection connection =
                    DriverManager.getConnection(url, user, password);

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
                    scanner.nextLine();

                    System.out.print("Enter book title: ");
                    String title = scanner.nextLine();

                    System.out.print("Enter book year: ");
                    int year = scanner.nextInt();

                    String sql = "SELECT id ,name FROM authors";

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet resultSet =
                            statement.executeQuery();

                    ArrayList<Integer> authorIds = new ArrayList<>();

                    System.out.println("Choose author: ");

                    while (resultSet.next())
                    {
                        int id = resultSet.getInt("id");
                        String name = resultSet.getString("name");
                        authorIds.add(id);

                        System.out.println(authorIds.size() + " | " + name);
                    }

                    System.out.print("Your choice: ");
                    int authorChoice = scanner.nextInt();

                    if(authorChoice < 1 || authorChoice > authorIds.size())
                    {
                        System.out.println("Invalid author choice: ");
                        continue;
                    }

                    int authorId = authorIds.get(authorChoice - 1);

                    sql = "SELECT id, name FROM genres";

                    statement = connection.prepareStatement(sql);

                    resultSet = statement.executeQuery();

                    System.out.println("Choose genre: ");

                    ArrayList<Integer> genreIds = new ArrayList<>();

                    while (resultSet.next())
                    {
                        int id = resultSet.getInt("id");
                        String name = resultSet.getString("name");
                        genreIds.add(id);

                        System.out.println(genreIds.size() + " | " + name);
                    }

                    System.out.print("Your choice: ");
                    int genreChoice = scanner.nextInt();

                    if(genreChoice < 1 || genreChoice > genreIds.size())
                    {
                        System.out.println("Invalid genre choice: ");
                        continue;
                    }

                    int genreId = genreIds.get(genreChoice - 1);

                    sql = "INSERT INTO books(title, year, author_id, genre_id)" +
                            "VALUES (?, ?, ?, ?)";

                    statement = connection.prepareStatement(sql);

                    statement.setString(1, title);
                    statement.setInt(2, year);
                    statement.setInt(3, authorId);
                    statement.setInt(4, genreId);

                    int rows = statement.executeUpdate();

                    System.out.println("Added: " + rows);
                } else if (choice == 2)
                {
                    String  sql =
                            "SELECT " +
                                    "books.id, " +
                                    "books.title, " +
                                    "books.year, " +
                                    "authors.name AS author, " +
                                    "genres.name AS genre " +
                                    "FROM books " +
                                    "JOIN authors ON books.author_id = authors.id " +
                                    "Join genres ON books.genre_id = genres.id ";

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet resultSet =
                            statement.executeQuery();

                    while (resultSet.next())
                    {
                        int id = resultSet.getInt("id");
                        String title = resultSet.getString("title");
                        int year = resultSet.getInt("year");
                        String author = resultSet.getString("author");
                        String genre = resultSet.getString("genre");

                        System.out.println(id + " | " + title + " | " + year + " | " + author + " | " + genre);
                    }
                } else if (choice == 3)
                {
                    scanner.nextLine();

                    String sql =
                            "SELECT " +
                                    "books.id, " +
                                    "books.title, " +
                                    "books.year, " +
                                    "authors.name AS author, " +
                                    "genres.name AS genre " +
                                    "FROM books " +
                                    "JOIN authors ON books.author_id = authors.id " +
                                    "Join genres ON books.genre_id = genres.id " +
                                    "WHERE title = ? ";

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    System.out.print("Enter book title: ");
                    String a = scanner.nextLine();

                    statement.setString(1, a);

                    ResultSet resultSet =
                            statement.executeQuery();

                    while (resultSet.next())
                    {
                        int id = resultSet.getInt("id");
                        String title = resultSet.getString("title");
                        int year = resultSet.getInt("year");
                        String author = resultSet.getString("author");
                        String genre = resultSet.getString("genre");

                        System.out.println(id + " | " + title + " | " + year + " | " + author + " | " + genre);
                    }
                } else if (choice == 4)
                {
                    String sql =
                            "DELETE FROM books " +
                                    "WHERE id = ? ";

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    System.out.print("Enter book id: ");
                    int id = scanner.nextInt();

                    statement.setInt(1, id);

                    int rows = statement.executeUpdate();

                    System.out.println("Deleted: " + rows);
                } else if (choice == 5)
                {
                    System.out.print("Enter book id: ");
                    int idChoice = scanner.nextInt();

                    scanner.nextLine();

                    System.out.println("Enter book title: ");
                    String titleChoice = scanner.nextLine();

                    System.out.println("Enter book year: ");
                    int yearChoice = scanner.nextInt();

                    String sql =
                            "SELECT id, name FROM authors";
                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet resultSet =
                            statement.executeQuery();

                    ArrayList<Integer> authorIds = new ArrayList<>();

                    System.out.println("Choose author: ");

                    while (resultSet.next())
                    {
                        int id = resultSet.getInt("id");
                        String name = resultSet.getString("name");
                        authorIds.add(id);

                        System.out.println(authorIds.size() + " | " + name);
                    }

                    System.out.print("Your choice: ");
                    int authorChoice = scanner.nextInt();

                    if(authorChoice < 1 || authorChoice > authorIds.size())
                    {
                        System.out.println("Invalid author choice: ");
                        continue;
                    }

                    int authorId = authorIds.get(authorChoice - 1);

                    sql =
                            "SELECT id, name FROM genres";

                    statement =
                            connection.prepareStatement(sql);

                    resultSet =
                            statement.executeQuery();

                    ArrayList<Integer> genreIds = new ArrayList<>();

                    System.out.println("Choose genre: ");

                    while (resultSet.next())
                    {
                        int id = resultSet.getInt("id");
                        String name = resultSet.getString("name");
                        genreIds.add(id);

                        System.out.println(genreIds.size() + " | " + name);
                    }

                    System.out.print("Your choice: ");
                    int genreChoice = scanner.nextInt();

                    if(genreChoice < 1 || genreChoice > genreIds.size())
                    {
                        System.out.println("Invalid genre choice: ");
                        continue;
                    }

                    int genreId = genreIds.get(genreChoice - 1);

                    sql =
                            "UPDATE books " +
                                    "SET title = ?, year = ?, author_id = ?, genre_id = ? " +
                                    "WHERE id = ?";

                    statement = connection.prepareStatement(sql);

                    statement.setString(1, titleChoice);
                    statement.setInt(2, yearChoice);
                    statement.setInt(3, authorId);
                    statement.setInt(4, genreId);
                    statement.setInt(5, idChoice);

                    int rows = statement.executeUpdate();

                    System.out.println("Updeted: " + rows);
                } else if (choice == 6)
                {
                    return;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Connection error!");
            e.printStackTrace();
        }
    }
}