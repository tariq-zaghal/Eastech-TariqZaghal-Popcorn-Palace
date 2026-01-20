package com.example.eastechtariqzaghal.controller;

import com.example.eastechtariqzaghal.dto.BookingRequest;
import com.example.eastechtariqzaghal.entity.Booking;
import com.example.eastechtariqzaghal.entity.Movie;
import com.example.eastechtariqzaghal.entity.Showtime;
import com.example.eastechtariqzaghal.repository.BookingRepository;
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
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private MovieRepository movieRepository;

    private Showtime testShowtime;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        showtimeRepository.deleteAll();
        movieRepository.deleteAll();

        Movie movie = movieRepository.save(new Movie(null, "Test Movie", "Action", 120, new BigDecimal("8.5"), 2025));

        Instant startTime = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant endTime = startTime.plus(2, ChronoUnit.HOURS);
        testShowtime = showtimeRepository.save(new Showtime(null, movie.getId(), "Theater A", startTime, endTime, new BigDecimal("15.00")));
    }

    @Test
    void bookTicket_ShouldCreateBooking_WhenValidRequest() throws Exception {
        UUID userId = UUID.randomUUID();
        BookingRequest request = new BookingRequest(testShowtime.getId(), 10, userId);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId", notNullValue()));
    }

    @Test
    void bookTicket_ShouldReturnConflict_WhenSeatAlreadyBooked() throws Exception {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();

        // First booking
        Booking existingBooking = new Booking();
        existingBooking.setShowtimeId(testShowtime.getId());
        existingBooking.setSeatNumber(15);
        existingBooking.setUserId(userId1);
        bookingRepository.save(existingBooking);

        // Try to book the same seat
        BookingRequest request = new BookingRequest(testShowtime.getId(), 15, userId2);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already booked")));
    }

    @Test
    void bookTicket_ShouldSucceed_WhenDifferentSeatSameShowtime() throws Exception {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();

        // First booking for seat 10
        Booking existingBooking = new Booking();
        existingBooking.setShowtimeId(testShowtime.getId());
        existingBooking.setSeatNumber(10);
        existingBooking.setUserId(userId1);
        bookingRepository.save(existingBooking);

        // Book different seat (should succeed)
        BookingRequest request = new BookingRequest(testShowtime.getId(), 11, userId2);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId", notNullValue()));
    }

    @Test
    void bookTicket_ShouldReturnNotFound_WhenShowtimeDoesNotExist() throws Exception {
        UUID userId = UUID.randomUUID();
        BookingRequest request = new BookingRequest(9999L, 10, userId);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Showtime not found")));
    }

    @Test
    void bookTicket_ShouldReturnBadRequest_WhenShowtimeIdIsNull() throws Exception {
        UUID userId = UUID.randomUUID();
        BookingRequest request = new BookingRequest(null, 10, userId);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Showtime ID is required")));
    }

    @Test
    void bookTicket_ShouldReturnBadRequest_WhenSeatNumberIsNegative() throws Exception {
        UUID userId = UUID.randomUUID();
        BookingRequest request = new BookingRequest(testShowtime.getId(), -5, userId);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Seat number must be positive")));
    }

    @Test
    void bookTicket_ShouldReturnBadRequest_WhenUserIdIsNull() throws Exception {
        BookingRequest request = new BookingRequest(testShowtime.getId(), 10, null);

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("User ID is required")));
    }
}

