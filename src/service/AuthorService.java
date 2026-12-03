package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

import model.Author;

import repository.AuthorRepository;

public class AuthorService
{
    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository)
    {
        this.authorRepository = authorRepository;
    }

    public void addAuthor(Author author) throws SQLException
    {
        if (author == null)
        {
            throw new IllegalArgumentException("Author cannot be null");
        }

        if(author.getName() == null || author.getName().isBlank())
        {
            throw new IllegalArgumentException("Author name cannot be empty");
        }

        if(!this.authorRepository.getAuthorsByName(author.getName()).isEmpty())
        {
            throw new IllegalArgumentException("Author already exists");
        }

        if(this.authorRepository.addAuthor(author) != 1)
        {
            throw new SQLException("Author was not added");
        }
    }

    public ArrayList<Author> getAllAuthors() throws SQLException
    {
        return this.authorRepository.getAllAuthors();
    }

    public Optional<Author> getAuthorById(int authorId) throws SQLException
    {
        if(authorId <= 0)
        {
            throw new IllegalArgumentException("Author ID must be positive");
        }

        return this.authorRepository.getAuthorById(authorId);
    }

    public ArrayList<Author> getAuthorsByName(String authorName) throws SQLException
    {
        if(authorName == null || authorName.isBlank())
        {
            throw new IllegalArgumentException("Author name cannot be empty");
        }

        return this.authorRepository.getAuthorsByName(authorName);
    }

    public void updateAuthor(Author author) throws SQLException
    {
        if (author == null)
        {
            throw new IllegalArgumentException("Author cannot be null");
        }

        if(author.getId() <= 0)
        {
            throw new IllegalArgumentException("Author ID must be positive");
        }

        if(author.getName() == null || author.getName().isBlank())
        {
            throw new IllegalArgumentException("Author name cannot be empty");
        }

        if(this.authorRepository.getAuthorById(author.getId()).isEmpty())
        {
            throw new IllegalArgumentException("Author does not exist");
        }

        for(Author existingAuthor : this.authorRepository.getAuthorsByName(author.getName()))
        {
            if(existingAuthor.getId() != author.getId())
            {
                throw new IllegalArgumentException("Another author with this name already exists");
            }
        }

        if(this.authorRepository.updateAuthor(author) != 1)
        {
            throw new SQLException("Author was not updated");
        }
    }

    public void deleteAuthor(int authorId) throws SQLException
    {
        if(authorId <= 0)
        {
            throw new IllegalArgumentException("Author ID must be positive");
        }

        if(this.authorRepository.getAuthorById(authorId).isEmpty())
        {
            throw new IllegalArgumentException("Author does not exist");
        }

        if(this.authorRepository.deleteAuthor(authorId) != 1)
        {
            throw new SQLException("Author was not deleted");
        }
    }
}
