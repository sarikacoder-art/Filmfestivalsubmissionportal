
package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class FilmmakerProfileController {

    private final FilmmakerProfileService service;

    public FilmmakerProfileController(FilmmakerProfileService service) {
        this.service = service;
    }

    // POST /api/profiles
    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody FilmmakerProfileCreateRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    // GET /api/profiles
    @GetMapping
    public ResponseEntity<?> findAll(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size) {

        return ResponseEntity.ok(service.findAll(page, size));
    }

    // GET /api/profiles/search
    @GetMapping("/search")
    public ResponseEntity<?> searchByTag(
            @RequestParam
            @NotBlank
            @Size(max = 40) String tag,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size) {

        return ResponseEntity.ok(
                service.searchByTag(tag, page, size)
        );
    }

    // GET /api/profiles/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(service.findById(id));
    }

    // PUT /api/profiles/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> replace(
            @PathVariable @Positive Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request) {

        return ResponseEntity.ok(service.replace(id, request));
    }

    // PATCH /api/profiles/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(
            @PathVariable @Positive Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request) {

        return ResponseEntity.ok(service.patch(id, request));
    }
}
