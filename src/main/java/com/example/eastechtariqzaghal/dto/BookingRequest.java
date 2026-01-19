package com.example.eastechtariqzaghal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
    private Long showtimeId;
    private Integer seatNumber;
    private UUID userId;
}

