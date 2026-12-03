package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

import model.Genre;

import repository.GenreRepository;

public class GenreService
{
    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository)
    {
        this.genreRepository = genreRepository;
    }

    public void addGenre(Genre genre) throws SQLException
    {
        if(genre == null)
        {
            throw new IllegalArgumentException("Genre cannot be null");
        }

        if(genre.getName() == null || genre.getName().isBlank())
        {
            throw new IllegalArgumentException("Genre name cannot be empty");
        }

        if(!this.genreRepository.getGenresByName(genre.getName()).isEmpty())
        {
            throw new IllegalArgumentException("Genre already exists");
        }

        if(this.genreRepository.addGenre(genre) != 1)
        {
            throw new SQLException("Genre was not added");
        }
    }

    public ArrayList<Genre> getAllGenres() throws SQLException
    {
        return this.genreRepository.getAllGenres();
    }

    public Optional<Genre> getGenreById(int genreId) throws SQLException
    {
        if(genreId <= 0)
        {
            throw new IllegalArgumentException("Genre ID must be positive");
        }

        return this.genreRepository.getGenreById(genreId);
    }

    public ArrayList<Genre> getGenresByName(String genreName) throws SQLException
    {
        if(genreName == null || genreName.isBlank())
        {
            throw new IllegalArgumentException("Genre name cannot be empty");
        }

        return this.genreRepository.getGenresByName(genreName);
    }

    public void updateGenre(Genre genre) throws SQLException
    {
        if(genre == null)
        {
            throw new IllegalArgumentException("Genre cannot be null");
        }

        if(genre.getId() <= 0)
        {
            throw new IllegalArgumentException("Genre ID must be positive");
        }

        if(genre.getName() == null || genre.getName().isBlank())
        {
            throw new IllegalArgumentException("Genre name cannot be empty");
        }

        if(this.genreRepository.getGenreById(genre.getId()).isEmpty())
        {
            throw new IllegalArgumentException("Genre does not exist");
        }

        for(Genre existingGenre : this.genreRepository.getGenresByName(genre.getName()))
        {
            if(existingGenre.getId() != genre.getId())
            {
                throw new IllegalArgumentException("Another genre with this name already exists");
            }
        }

        if(this.genreRepository.updateGenre(genre) != 1)
        {
            throw new SQLException("Genre was not updated");
        }
    }

    public void deleteGenre(int genreId) throws SQLException
    {
        if(genreId <= 0)
        {
            throw new IllegalArgumentException("Genre ID must be positive");
        }

        if(this.genreRepository.getGenreById(genreId).isEmpty())
        {
            throw new IllegalArgumentException("Genre does not exist");
        }

        if(this.genreRepository.deleteGenre(genreId) != 1)
        {
            throw new SQLException("Genre was not deleted");
        }
    }
}
