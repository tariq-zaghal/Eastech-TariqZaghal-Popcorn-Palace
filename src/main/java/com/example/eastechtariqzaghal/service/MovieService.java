package com.example.eastechtariqzaghal.service;

import com.example.eastechtariqzaghal.dto.MovieRequest;
import com.example.eastechtariqzaghal.dto.MovieResponse;
import com.example.eastechtariqzaghal.entity.Movie;
import com.example.eastechtariqzaghal.exception.ResourceNotFoundException;
import com.example.eastechtariqzaghal.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovieResponse addMovie(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.getTitle());
        movie.setGenre(request.getGenre());
        movie.setDuration(request.getDuration());
        movie.setRating(request.getRating());
        movie.setReleaseYear(request.getReleaseYear());

        Movie savedMovie = movieRepository.save(movie);
        return mapToResponse(savedMovie);
    }

    @Transactional
    public void updateMovie(String movieTitle, MovieRequest request) {
        Movie movie = movieRepository.findByTitle(movieTitle)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with title: " + movieTitle));

        movie.setTitle(request.getTitle());
        movie.setGenre(request.getGenre());
        movie.setDuration(request.getDuration());
        movie.setRating(request.getRating());
        movie.setReleaseYear(request.getReleaseYear());

        movieRepository.save(movie);
    }

    @Transactional
    public void deleteMovie(String movieTitle) {
        if (!movieRepository.existsByTitle(movieTitle)) {
            throw new ResourceNotFoundException("Movie not found with title: " + movieTitle);
        }
        movieRepository.deleteByTitle(movieTitle);
    }

    private MovieResponse mapToResponse(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getDuration(),
                movie.getRating(),
                movie.getReleaseYear()
        );
    }
}

