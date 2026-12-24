package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class FilmEntryController {

    private final FilmEntryService service;

    public FilmEntryController(FilmEntryService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FilmEntryResponse> create(
            @RequestBody FilmEntryCreateRequest request) {

        FilmEntryResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FilmEntryResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilmEntryResponse> findById(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilmEntryResponse> replace(
            @PathVariable Long id,
            @RequestBody FilmEntryReplaceRequest request) {

        return ResponseEntity.ok(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FilmEntryResponse> patch(
            @PathVariable Long id,
            @RequestBody FilmEntryPatchRequest request) {

        return ResponseEntity.ok(service.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FilmEntryResponse>> searchByTag(
            @RequestParam String tag) {

        return ResponseEntity.ok(service.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<FilmEntryResponse>> findByOwnerId(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(service.findByOwnerId(ownerId));
    }
}