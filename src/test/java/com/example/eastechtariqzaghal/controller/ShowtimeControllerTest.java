package com.example.eastechtariqzaghal.controller;

import com.example.eastechtariqzaghal.dto.ShowtimeRequest;
import com.example.eastechtariqzaghal.entity.Movie;
import com.example.eastechtariqzaghal.entity.Showtime;
import com.example.eastechtariqzaghal.repository.MovieRepository;
import com.example.eastechtariqzaghal.repository.ShowtimeRepository;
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
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShowtimeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private MovieRepository movieRepository;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        showtimeRepository.deleteAll();
        movieRepository.deleteAll();
        testMovie = movieRepository.save(new Movie(null, "Test Movie", "Action", 120, new BigDecimal("8.5"), 2025));
    }

    @Test
    void getShowtimeById_ShouldReturnShowtime_WhenExists() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        Showtime showtime = new Showtime(null, testMovie.getId(), "Theater A", startTime, endTime, new BigDecimal("15.00"));
        showtime = showtimeRepository.save(showtime);

        mockMvc.perform(get("/showtimes/" + showtime.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(showtime.getId().intValue())))
                .andExpect(jsonPath("$.theater", is("Theater A")))
                .andExpect(jsonPath("$.movieId", is(testMovie.getId().intValue())));
    }

    @Test
    void getShowtimeById_ShouldReturnNotFound_WhenDoesNotExist() throws Exception {
        mockMvc.perform(get("/showtimes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Showtime not found")));
    }

    @Test
    void addShowtime_ShouldCreateShowtime_WhenValidRequest() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        ShowtimeRequest request = new ShowtimeRequest(testMovie.getId(), "Theater B", startTime, endTime, new BigDecimal("12.50"));

        mockMvc.perform(post("/showtimes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.theater", is("Theater B")))
                .andExpect(jsonPath("$.movieId", is(testMovie.getId().intValue())));
    }

    @Test
    void addShowtime_ShouldReturnNotFound_WhenMovieDoesNotExist() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        ShowtimeRequest request = new ShowtimeRequest(9999L, "Theater B", startTime, endTime, new BigDecimal("12.50"));

        mockMvc.perform(post("/showtimes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Movie not found")));
    }

    @Test
    void addShowtime_ShouldReturnConflict_WhenOverlappingShowtimeExists() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);

        // Create existing showtime
        Showtime existing = new Showtime(null, testMovie.getId(), "Theater A", startTime, endTime, new BigDecimal("15.00"));
        showtimeRepository.save(existing);

        // Try to create overlapping showtime in the same theater
        Instant overlappingStart = startTime.plus(1, ChronoUnit.HOURS);
        Instant overlappingEnd = endTime.plus(1, ChronoUnit.HOURS);
        ShowtimeRequest request = new ShowtimeRequest(testMovie.getId(), "Theater A", overlappingStart, overlappingEnd, new BigDecimal("12.50"));

        mockMvc.perform(post("/showtimes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("overlaps")));
    }

    @Test
    void addShowtime_ShouldSucceed_WhenSameTimeButDifferentTheater() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);

        // Create existing showtime in Theater A
        Showtime existing = new Showtime(null, testMovie.getId(), "Theater A", startTime, endTime, new BigDecimal("15.00"));
        showtimeRepository.save(existing);

        // Create showtime at same time but in Theater B (should succeed)
        ShowtimeRequest request = new ShowtimeRequest(testMovie.getId(), "Theater B", startTime, endTime, new BigDecimal("12.50"));

        mockMvc.perform(post("/showtimes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theater", is("Theater B")));
    }

    @Test
    void addShowtime_ShouldReturnBadRequest_WhenTheaterIsBlank() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        ShowtimeRequest request = new ShowtimeRequest(testMovie.getId(), "", startTime, endTime, new BigDecimal("12.50"));

        mockMvc.perform(post("/showtimes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Theater is required")));
    }

    @Test
    void addShowtime_ShouldReturnBadRequest_WhenPriceIsNegative() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        ShowtimeRequest request = new ShowtimeRequest(testMovie.getId(), "Theater A", startTime, endTime, new BigDecimal("-5.00"));

        mockMvc.perform(post("/showtimes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Price must be positive")));
    }

    @Test
    void updateShowtime_ShouldUpdateShowtime_WhenValidRequest() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        Showtime showtime = new Showtime(null, testMovie.getId(), "Theater A", startTime, endTime, new BigDecimal("15.00"));
        showtime = showtimeRepository.save(showtime);

        Instant newStartTime = Instant.now().plus(2, ChronoUnit.DAYS);
        Instant newEndTime = newStartTime.plus(2, ChronoUnit.HOURS);
        ShowtimeRequest updateRequest = new ShowtimeRequest(testMovie.getId(), "Theater B", newStartTime, newEndTime, new BigDecimal("20.00"));

        mockMvc.perform(post("/showtimes/update/" + showtime.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/showtimes/" + showtime.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theater", is("Theater B")))
                .andExpect(jsonPath("$.price", is(20.00)));
    }

    @Test
    void deleteShowtime_ShouldDeleteShowtime_WhenExists() throws Exception {
        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        Showtime showtime = new Showtime(null, testMovie.getId(), "Theater A", startTime, endTime, new BigDecimal("15.00"));
        showtime = showtimeRepository.save(showtime);

        mockMvc.perform(delete("/showtimes/" + showtime.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/showtimes/" + showtime.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteShowtime_ShouldReturnNotFound_WhenDoesNotExist() throws Exception {
        mockMvc.perform(delete("/showtimes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Showtime not found")));
    }
}

