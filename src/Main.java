import java.sql.*;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

import database.DatabaseConnection;

import model.Book;
import model.Author;
import model.Genre;

import repository.AuthorRepository;
import repository.BookRepository;
import repository.GenreRepository;

import service.AuthorService;
import service.BookService;
import service.GenreService;

public class Main
{
    public static void main(String[] args)
    {
        DatabaseConnection databaseConnection = new DatabaseConnection();

        try(Connection connection = databaseConnection.getConnection())
        {
            AuthorRepository authorRepository = new AuthorRepository(connection);
            GenreRepository genreRepository = new GenreRepository(connection);
            BookRepository bookRepository = new BookRepository(connection);

            AuthorService authorService = new AuthorService(authorRepository);
            GenreService genreService = new GenreService(genreRepository);
            BookService bookService = new BookService(bookRepository, authorService, genreService);

            Scanner scanner = new Scanner(System.in);

            while (true)
            {
                try
                {
                    System.out.println("\n===== LIBRARY =====");
                    System.out.println("1. Add book");
                    System.out.println("2. Show books");
                    System.out.println("3. Search book by id");
                    System.out.println("4. Search books by title");
                    System.out.println("5. Search books by year");
                    System.out.println("6. Search books by author");
                    System.out.println("7. Search books by genre");
                    System.out.println("8. Update book");
                    System.out.println("9. Delete book");
                    System.out.println("10. Exit");

                    System.out.print("Choose: ");
                    int choice = readInt(scanner);

                    if(choice == 1)
                    {
                        addBook(scanner, authorService, genreService, bookService);
                    }
                    else if(choice == 2)
                    {
                        showBooks(bookService);
                    }
                    else if(choice == 3)
                    {
                        searchBookById(scanner, bookService);
                    }
                    else if(choice == 4)
                    {
                        searchBooksByTitle(scanner, bookService);
                    }
                    else if(choice == 5)
                    {
                        searchBooksByYear(scanner, bookService);
                    }
                    else if(choice == 6)
                    {
                        searchBooksByAuthor(scanner, authorService, bookService);
                    }
                    else if(choice == 7)
                    {
                        searchBooksByGenre(scanner, genreService, bookService);
                    }
                    else if(choice == 8)
                    {
                        updateBook(scanner, authorService, genreService, bookService);
                    }
                    else if(choice == 9)
                    {
                        deleteBook(scanner, bookService);
                    }
                    else if(choice == 10)
                    {
                        return;
                    }
                    else
                    {
                        System.out.println("Invalid menu choice.");
                    }
                }
                catch(IllegalArgumentException e)
                {
                    System.out.println(e.getMessage());
                }
            }
        }
        catch (NoSuchElementException e)
        {
            System.out.println("\nInput ended. Exiting...");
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

    private static void addBook(Scanner scanner, AuthorService authorService, GenreService genreService, BookService bookService) throws SQLException
    {
        System.out.print("Enter book title: ");
        String title = scanner.nextLine().strip();
        System.out.print("Enter book year: ");
        int year = readInt(scanner);

        Optional<Author> optionalAuthor = chooseAuthor(scanner, authorService);

        if(optionalAuthor.isEmpty())
        {
            return;
        }

        Author author = optionalAuthor.get();

        Optional<Genre> optionalGenre = chooseGenre(scanner, genreService);

        if(optionalGenre.isEmpty())
        {
            return;
        }

        Genre genre = optionalGenre.get();

        Book book = new Book(title, year, author, genre);

        bookService.addBook(book);
    }

    private static void showBooks(BookService bookService) throws SQLException
    {
        ArrayList<Book> books = bookService.getAllBooks();

        displayBooks(books);
    }

    private static void searchBookById(Scanner scanner, BookService bookService) throws SQLException
    {
        System.out.print("Enter book id: ");
        int bookId = readInt(scanner);

        Optional<Book> optionalBook = bookService.getBookById(bookId);

        if(optionalBook.isEmpty())
        {
            System.out.println("Book not found.");
            return;
        }

        Book book = optionalBook.get();

        System.out.println(book);
    }

    private static void searchBooksByTitle(Scanner scanner, BookService bookService) throws SQLException
    {
        System.out.print("Enter book title: ");
        String bookTitle = scanner.nextLine().strip();

        ArrayList<Book> books = bookService.getBooksByTitle(bookTitle);

        displayBooks(books);
    }

    private static void searchBooksByYear(Scanner scanner, BookService bookService) throws SQLException
    {
        System.out.print("Enter book year: ");
        int bookYear = readInt(scanner);

        ArrayList<Book> books = bookService.getBooksByYear(bookYear);

        displayBooks(books);
    }

    private static void searchBooksByAuthor(Scanner scanner, AuthorService authorService, BookService bookService) throws SQLException
    {
        Optional<Author> optionalAuthor = chooseAuthor(scanner, authorService);

        if(optionalAuthor.isEmpty())
        {
            return;
        }

        Author author = optionalAuthor.get();

        ArrayList<Book> books = bookService.getBooksByAuthor(author.getId());

        displayBooks(books);
    }

    private static void searchBooksByGenre(Scanner scanner, GenreService genreService, BookService bookService) throws SQLException
    {
        Optional<Genre> optionalGenre = chooseGenre(scanner, genreService);

        if(optionalGenre.isEmpty())
        {
            return;
        }

        Genre genre = optionalGenre.get();

        ArrayList<Book> books = bookService.getBooksByGenre(genre.getId());

        displayBooks(books);
    }

    private static void updateBook(Scanner scanner, AuthorService authorService, GenreService genreService, BookService bookService) throws SQLException
    {
        System.out.print("Enter book id: ");
        int id = readInt(scanner);

        if(bookService.getBookById(id).isEmpty())
        {
            System.out.println("Book not found.");
            return;
        }

        System.out.print("Enter book title: ");
        String title = scanner.nextLine().strip();
        System.out.print("Enter book year: ");
        int year = readInt(scanner);

        Optional<Author> optionalAuthor = chooseAuthor(scanner, authorService);

        if(optionalAuthor.isEmpty())
        {
            return;
        }

        Author author = optionalAuthor.get();

        Optional<Genre> optionalGenre = chooseGenre(scanner, genreService);

        if(optionalGenre.isEmpty())
        {
            return;
        }

        Genre genre = optionalGenre.get();

        Book book = new Book(id, title, year, author, genre);

        bookService.updateBook(book);
    }

    private static void deleteBook(Scanner scanner, BookService bookService) throws SQLException
    {
        System.out.print("Enter book id: ");
        int bookId = readInt(scanner);

        bookService.deleteBook(bookId);
    }

    private static void displayBooks(ArrayList<Book> books)
    {
        if(books.isEmpty())
        {
            System.out.println("No books found.");
            return;
        }

        for(Book existingBook : books)
        {
            System.out.println(existingBook);
        }
    }

    private static Optional<Author> chooseAuthor(Scanner scanner, AuthorService authorService) throws SQLException
    {
        System.out.println("Choose author: ");

        ArrayList<Author> authors = new ArrayList<>();

        for(Author existingAuthor : authorService.getAllAuthors())
        {
            authors.add(existingAuthor);
            System.out.println(authors.size() + " | " + existingAuthor.getName());
        }

        if(authors.isEmpty())
        {
            System.out.println("There are no authors available.");
            return Optional.empty();
        }

        while(true)
        {
            System.out.print("Your choice: ");
            int authorChoice = readInt(scanner);

            if(authorChoice < 1 || authorChoice > authors.size())
            {
                System.out.println("Invalid author choice.");
                continue;
            }

            return Optional.of(authors.get(authorChoice - 1));
        }
    }

    private static Optional<Genre> chooseGenre(Scanner scanner, GenreService genreService) throws SQLException
    {
        System.out.println("Choose genre: ");

        ArrayList<Genre> genres = new ArrayList<>();

        for(Genre existingGenre : genreService.getAllGenres())
        {
            genres.add(existingGenre);
            System.out.println(genres.size() + " | " + existingGenre.getName());
        }

        if(genres.isEmpty())
        {
            System.out.println("There are no genres available.");
            return Optional.empty();
        }

        while(true)
        {
            System.out.print("Your choice: ");
            int genreChoice = readInt(scanner);

            if(genreChoice < 1 || genreChoice > genres.size())
            {
                System.out.println("Invalid genre choice.");
                continue;
            }

            return Optional.of(genres.get(genreChoice - 1));
        }
    }

    private static int readInt(Scanner scanner)
    {
        while(true)
        {
            try
            {
                int input = Integer.parseInt(scanner.nextLine().strip());

                return input;
            }
            catch(NumberFormatException e)
            {
                System.out.println("Please enter a valid number!");
            }
        }
    }
}