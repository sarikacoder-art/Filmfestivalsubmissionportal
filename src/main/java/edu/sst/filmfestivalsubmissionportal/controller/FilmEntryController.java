
package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;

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
@RequestMapping("/api/listings")
@Validated
public class FilmEntryController {

    private final FilmEntryService service;

    public FilmEntryController(FilmEntryService service) {
        this.service = service;
    }

    // POST /api/listings
    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody FilmEntryCreateRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    // GET /api/listings
    @GetMapping
    public ResponseEntity<?> findAll(
            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size) {

        return ResponseEntity.ok(service.findAll(page, size));
    }

    // GET /api/listings/search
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

    // GET /api/listings/by-owner/{ownerId}
    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<?> findByOwnerId(
            @PathVariable @Positive Long ownerId,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size) {

        return ResponseEntity.ok(
                service.findByOwnerId(ownerId, page, size)
        );
    }

    // GET /api/listings/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(service.findById(id));
    }

    // PUT /api/listings/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> replace(
            @PathVariable @Positive Long id,
            @Valid @RequestBody FilmEntryReplaceRequest request) {

        return ResponseEntity.ok(service.replace(id, request));
    }

    // PATCH /api/listings/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<?> patch(
            @PathVariable @Positive Long id,
            @Valid @RequestBody FilmEntryPatchRequest request) {

        return ResponseEntity.ok(service.patch(id, request));
    }
}
