package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class FilmmakerProfileController {

    private final FilmmakerProfileService service;

    public FilmmakerProfileController(FilmmakerProfileService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FilmmakerProfileResponse> create(
            @RequestBody FilmmakerProfileCreateRequest request) {

        FilmmakerProfileResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FilmmakerProfileResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> findById(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> replace(
            @PathVariable Long id,
            @RequestBody FilmmakerProfileReplaceRequest request) {

        return ResponseEntity.ok(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> patch(
            @PathVariable Long id,
            @RequestBody FilmmakerProfilePatchRequest request) {

        return ResponseEntity.ok(service.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FilmmakerProfileResponse>> searchByTag(
            @RequestParam String tag) {

        return ResponseEntity.ok(service.searchByTag(tag));
    }
}