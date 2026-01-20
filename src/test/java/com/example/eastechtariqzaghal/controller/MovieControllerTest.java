package com.example.eastechtariqzaghal.controller;

import com.example.eastechtariqzaghal.dto.MovieRequest;
import com.example.eastechtariqzaghal.entity.Movie;
import com.example.eastechtariqzaghal.repository.MovieRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
    }

    @Test
    void getAllMovies_ShouldReturnEmptyList_WhenNoMoviesExist() throws Exception {
        mockMvc.perform(get("/movies/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getAllMovies_ShouldReturnMovies_WhenMoviesExist() throws Exception {
        Movie movie = new Movie(null, "Test Movie", "Action", 120, new BigDecimal("8.5"), 2025);
        movieRepository.save(movie);

        mockMvc.perform(get("/movies/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Test Movie")))
                .andExpect(jsonPath("$[0].genre", is("Action")));
    }

    @Test
    void addMovie_ShouldCreateMovie_WhenValidRequest() throws Exception {
        MovieRequest request = new MovieRequest("New Movie", "Comedy", 90, new BigDecimal("7.5"), 2024);

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("New Movie")))
                .andExpect(jsonPath("$.genre", is("Comedy")))
                .andExpect(jsonPath("$.duration", is(90)));
    }

    @Test
    void addMovie_ShouldReturnBadRequest_WhenTitleIsBlank() throws Exception {
        MovieRequest request = new MovieRequest("", "Comedy", 90, new BigDecimal("7.5"), 2024);

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Title is required")));
    }

    @Test
    void addMovie_ShouldReturnBadRequest_WhenDurationIsNegative() throws Exception {
        MovieRequest request = new MovieRequest("Test Movie", "Comedy", -10, new BigDecimal("7.5"), 2024);

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Duration must be positive")));
    }

    @Test
    void addMovie_ShouldReturnBadRequest_WhenRatingExceedsMax() throws Exception {
        MovieRequest request = new MovieRequest("Test Movie", "Comedy", 90, new BigDecimal("11.0"), 2024);

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Rating must be at most 10.0")));
    }

    @Test
    void updateMovie_ShouldUpdateMovie_WhenValidRequest() throws Exception {
        Movie movie = new Movie(null, "Original Title", "Action", 120, new BigDecimal("8.0"), 2024);
        movieRepository.save(movie);

        MovieRequest updateRequest = new MovieRequest("Updated Title", "Drama", 150, new BigDecimal("9.0"), 2025);

        mockMvc.perform(post("/movies/update/Original Title")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/movies/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title", is("Updated Title")))
                .andExpect(jsonPath("$[0].genre", is("Drama")));
    }

    @Test
    void updateMovie_ShouldReturnNotFound_WhenMovieDoesNotExist() throws Exception {
        MovieRequest updateRequest = new MovieRequest("Updated Title", "Drama", 150, new BigDecimal("9.0"), 2025);

        mockMvc.perform(post("/movies/update/NonExistent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Movie not found")));
    }

    @Test
    void deleteMovie_ShouldDeleteMovie_WhenMovieExists() throws Exception {
        Movie movie = new Movie(null, "To Delete", "Action", 120, new BigDecimal("8.0"), 2024);
        movieRepository.save(movie);

        mockMvc.perform(delete("/movies/To Delete"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/movies/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void deleteMovie_ShouldReturnNotFound_WhenMovieDoesNotExist() throws Exception {
        mockMvc.perform(delete("/movies/NonExistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Movie not found")));
    }
}

