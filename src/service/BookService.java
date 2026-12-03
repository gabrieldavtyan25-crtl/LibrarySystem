package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;
import java.time.Year;

import model.Book;

import repository.BookRepository;

public class BookService
{
    private final BookRepository bookRepository;
    private final AuthorService authorService;
    private final GenreService genreService;

    public BookService(BookRepository bookRepository, AuthorService authorService, GenreService genreService)
    {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
        this.genreService = genreService;
    }

    public void addBook(Book book) throws SQLException
    {
        this.validateBook(book);

        if(this.bookRepository.addBook(book) != 1)
        {
            throw new SQLException("Book was not added");
        }
    }

    public ArrayList<Book> getAllBooks() throws SQLException
    {
        return this.bookRepository.getAllBooks();
    }

    public Optional<Book> getBookById(int bookId) throws SQLException
    {
        if(bookId <= 0)
        {
            throw new IllegalArgumentException("Book ID must be positive");
        }

        return this.bookRepository.getBookById(bookId);
    }

    public ArrayList<Book> getBooksByTitle(String bookTitle) throws SQLException
    {
        if(bookTitle == null || bookTitle.isBlank())
        {
            throw new IllegalArgumentException("Book title cannot be empty");
        }

        return this.bookRepository.getBooksByTitle(bookTitle);
    }

    public ArrayList<Book> getBooksByYear(int bookYear) throws SQLException
    {
        int currentYear = Year.now().getValue();

        if(bookYear <= 0 || bookYear > currentYear)
        {
            throw new IllegalArgumentException("Invalid book year");
        }

        return this.bookRepository.getBooksByYear(bookYear);
    }

    public ArrayList<Book> getBooksByAuthor(int authorId) throws SQLException
    {
        if(authorId <= 0)
        {
            throw new IllegalArgumentException("Author ID must be positive");
        }

        if(this.authorService.getAuthorById(authorId).isEmpty())
        {
            throw new IllegalArgumentException("Author does not exist");
        }

        return this.bookRepository.getBooksByAuthor(authorId);
    }

    public ArrayList<Book> getBooksByGenre(int genreId) throws SQLException
    {
        if(genreId <= 0)
        {
            throw new IllegalArgumentException("Genre ID must be positive");
        }

        if(this.genreService.getGenreById(genreId).isEmpty())
        {
            throw new IllegalArgumentException("Genre does not exist");
        }

        return this.bookRepository.getBooksByGenre(genreId);
    }

    public void updateBook(Book book) throws SQLException
    {
        if(book == null)
        {
            throw new IllegalArgumentException("Book cannot be null");
        }

        if(book.getId() <= 0)
        {
            throw new IllegalArgumentException("Book ID must be positive");
        }

        if(this.bookRepository.getBookById(book.getId()).isEmpty())
        {
            throw new IllegalArgumentException("Book does not exist");
        }

        this.validateBook(book);

        if(this.bookRepository.updateBook(book) != 1)
        {
            throw new SQLException("Book was not updated");
        }
    }

    public void deleteBook(int bookId) throws SQLException
    {
        if(bookId <= 0)
        {
            throw new IllegalArgumentException("Book ID must be positive");
        }

        if(this.bookRepository.getBookById(bookId).isEmpty())
        {
            throw new IllegalArgumentException("Book does not exist");
        }

        if(this.bookRepository.deleteBook(bookId) != 1)
        {
            throw new SQLException("Book was not deleted");
        }
    }

    private void validateBook(Book book) throws SQLException
    {
        if(book == null)
        {
            throw new IllegalArgumentException("Book cannot be null");
        }

        if(book.getTitle() == null || book.getTitle().isBlank())
        {
            throw new IllegalArgumentException("Book title cannot be empty");
        }

        int currentYear = Year.now().getValue();

        if(book.getYear() <= 0 || book.getYear() > currentYear)
        {
            throw new IllegalArgumentException("Invalid book year");
        }

        if(book.getAuthor() == null)
        {
            throw new IllegalArgumentException("Author cannot be null");
        }

        if(this.authorService.getAuthorById(book.getAuthor().getId()).isEmpty())
        {
            throw new IllegalArgumentException("Author does not exist");
        }

        if(book.getGenre() == null)
        {
            throw new IllegalArgumentException("Genre cannot be null");
        }

        if(this.genreService.getGenreById(book.getGenre().getId()).isEmpty())
        {
            throw new IllegalArgumentException("Genre does not exist");
        }
    }
}
