package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FilmmakerProfileServiceImpl implements FilmmakerProfileService {

    private final FilmmakerProfileRepository repository;

    public FilmmakerProfileServiceImpl(FilmmakerProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {

        validateName(request.getName());
        validateEmail(request.getEmail());

        if (repository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email already exists"
            );
        }

        FilmmakerProfile profile = new FilmmakerProfile();

        profile.setName(request.getName().trim());
        profile.setEmail(request.getEmail().trim());
        profile.setBio(request.getBio());
        profile.setTags(request.getTags() == null
                ? List.of()
                : request.getTags());

        return toResponse(repository.save(profile));
    }

    @Override
    public List<FilmmakerProfileResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public FilmmakerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Override
    public FilmmakerProfileResponse replace(
            Long id, FilmmakerProfileReplaceRequest request) {

        FilmmakerProfile profile = getProfile(id);

        validateName(request.getName());
        validateEmail(request.getEmail());

        repository.findByEmailIgnoreCase(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email already exists"
                    );
                });

        if (request.getTags() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Tags cannot be null for PUT"
            );
        }

        profile.setName(request.getName().trim());
        profile.setEmail(request.getEmail().trim());
        profile.setBio(request.getBio());
        profile.setTags(request.getTags());

        return toResponse(repository.save(profile));
    }

    @Override
    public FilmmakerProfileResponse patch(
            Long id, FilmmakerProfilePatchRequest request) {

        FilmmakerProfile profile = getProfile(id);

        if (request.getName() != null) {
            validateName(request.getName());
            profile.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            validateEmail(request.getEmail());

            repository.findByEmailIgnoreCase(request.getEmail())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already exists"
                        );
                    });

            profile.setEmail(request.getEmail().trim());
        }

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }

        if (request.getTags() != null) {
            profile.setTags(request.getTags());
        }

        return toResponse(repository.save(profile));
    }

    @Override
    public List<FilmmakerProfileResponse> searchByTag(String tag) {

        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Tag cannot be empty"
            );
        }

        return repository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmmakerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Filmmaker profile not found"
                ));
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Name is required"
            );
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Valid email is required"
            );
        }
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
            profile.getId(),
            profile.getName(),
            profile.getEmail(),
            profile.getBio(),
            profile.getTags()
        );
    }
}