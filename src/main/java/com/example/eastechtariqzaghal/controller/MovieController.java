package com.example.eastechtariqzaghal.controller;

import com.example.eastechtariqzaghal.dto.MovieRequest;
import com.example.eastechtariqzaghal.dto.MovieResponse;
import com.example.eastechtariqzaghal.service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping("/all")
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @PostMapping
    public ResponseEntity<MovieResponse> addMovie(@Valid @RequestBody MovieRequest request) {
        return ResponseEntity.ok(movieService.addMovie(request));
    }

    @PostMapping("/update/{movieTitle}")
    public ResponseEntity<Void> updateMovie(
            @PathVariable String movieTitle,
            @Valid @RequestBody MovieRequest request) {
        movieService.updateMovie(movieTitle, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{movieTitle}")
    public ResponseEntity<Void> deleteMovie(@PathVariable String movieTitle) {
        movieService.deleteMovie(movieTitle);
        return ResponseEntity.ok().build();
    }
}

