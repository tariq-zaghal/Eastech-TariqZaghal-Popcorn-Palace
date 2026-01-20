package com.example.eastechtariqzaghal.controller;

import com.example.eastechtariqzaghal.dto.BookingRequest;
import com.example.eastechtariqzaghal.dto.BookingResponse;
import com.example.eastechtariqzaghal.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> bookTicket(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.ok(bookingService.bookTicket(request));
    }
}

