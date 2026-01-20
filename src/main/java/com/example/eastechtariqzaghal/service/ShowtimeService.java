package com.example.eastechtariqzaghal.service;

import com.example.eastechtariqzaghal.dto.ShowtimeRequest;
import com.example.eastechtariqzaghal.dto.ShowtimeResponse;
import com.example.eastechtariqzaghal.entity.Showtime;
import com.example.eastechtariqzaghal.exception.OverlappingShowtimeException;
import com.example.eastechtariqzaghal.exception.ResourceNotFoundException;
import com.example.eastechtariqzaghal.repository.MovieRepository;
import com.example.eastechtariqzaghal.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;

    public ShowtimeResponse getShowtimeById(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + showtimeId));
        return mapToResponse(showtime);
    }

    @Transactional
    public ShowtimeResponse addShowtime(ShowtimeRequest request) {
        // Validate movie exists
        if (!movieRepository.existsById(request.getMovieId())) {
            throw new ResourceNotFoundException("Movie not found with id: " + request.getMovieId());
        }

        // Check for overlapping showtimes in the same theater
        validateNoOverlap(request.getTheater(), request.getStartTime(), request.getEndTime(), null);

        Showtime showtime = new Showtime();
        showtime.setMovieId(request.getMovieId());
        showtime.setTheater(request.getTheater());
        showtime.setStartTime(request.getStartTime());
        showtime.setEndTime(request.getEndTime());
        showtime.setPrice(request.getPrice());

        Showtime savedShowtime = showtimeRepository.save(showtime);
        return mapToResponse(savedShowtime);
    }

    @Transactional
    public void updateShowtime(Long showtimeId, ShowtimeRequest request) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + showtimeId));

        // Validate movie exists
        if (!movieRepository.existsById(request.getMovieId())) {
            throw new ResourceNotFoundException("Movie not found with id: " + request.getMovieId());
        }

        // Check for overlapping showtimes in the same theater (excluding current showtime)
        validateNoOverlap(request.getTheater(), request.getStartTime(), request.getEndTime(), showtimeId);

        showtime.setMovieId(request.getMovieId());
        showtime.setTheater(request.getTheater());
        showtime.setStartTime(request.getStartTime());
        showtime.setEndTime(request.getEndTime());
        showtime.setPrice(request.getPrice());

        showtimeRepository.save(showtime);
    }

    @Transactional
    public void deleteShowtime(Long showtimeId) {
        if (!showtimeRepository.existsById(showtimeId)) {
            throw new ResourceNotFoundException("Showtime not found with id: " + showtimeId);
        }
        showtimeRepository.deleteById(showtimeId);
    }

    private void validateNoOverlap(String theater, java.time.Instant startTime, java.time.Instant endTime, Long excludeId) {
        List<Showtime> overlapping = showtimeRepository.findOverlappingShowtimes(theater, startTime, endTime, excludeId);
        if (!overlapping.isEmpty()) {
            throw new OverlappingShowtimeException(
                    "Showtime overlaps with existing showtime in theater: " + theater);
        }
    }

    private ShowtimeResponse mapToResponse(Showtime showtime) {
        return new ShowtimeResponse(
                showtime.getId(),
                showtime.getMovieId(),
                showtime.getTheater(),
                showtime.getStartTime(),
                showtime.getEndTime(),
                showtime.getPrice()
        );
    }
}

