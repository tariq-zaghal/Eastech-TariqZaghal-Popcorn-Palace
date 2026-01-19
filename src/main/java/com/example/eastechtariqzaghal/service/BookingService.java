package com.example.eastechtariqzaghal.service;

import com.example.eastechtariqzaghal.dto.BookingRequest;
import com.example.eastechtariqzaghal.dto.BookingResponse;
import com.example.eastechtariqzaghal.entity.Booking;
import com.example.eastechtariqzaghal.exception.DuplicateBookingException;
import com.example.eastechtariqzaghal.exception.ResourceNotFoundException;
import com.example.eastechtariqzaghal.repository.BookingRepository;
import com.example.eastechtariqzaghal.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;

    @Transactional
    public BookingResponse bookTicket(BookingRequest request) {
        // Validate showtime exists
        if (!showtimeRepository.existsById(request.getShowtimeId())) {
            throw new ResourceNotFoundException("Showtime not found with id: " + request.getShowtimeId());
        }

        // Check if seat is already booked
        if (bookingRepository.existsByShowtimeIdAndSeatNumber(request.getShowtimeId(), request.getSeatNumber())) {
            throw new DuplicateBookingException("Seat " + request.getSeatNumber() +
                    " is already booked for showtime " + request.getShowtimeId());
        }

        Booking booking = new Booking();
        booking.setShowtimeId(request.getShowtimeId());
        booking.setSeatNumber(request.getSeatNumber());
        booking.setUserId(request.getUserId());

        Booking savedBooking = bookingRepository.save(booking);
        return new BookingResponse(savedBooking.getBookingId());
    }
}

