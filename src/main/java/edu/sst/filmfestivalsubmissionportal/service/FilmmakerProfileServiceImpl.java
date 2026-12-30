
package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FilmmakerProfileServiceImpl implements FilmmakerProfileService {

    private final FilmmakerProfileRepository repository;

    public FilmmakerProfileServiceImpl(FilmmakerProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {

        validateName(request.getName());
        validateEmail(request.getEmail());

        String email = request.getEmail().trim();

        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateFilmmakerProfileEmailException(
                    "Email already exists");
        }

        FilmmakerProfile profile = new FilmmakerProfile();

        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(request.getBio().trim());
        profile.setTags(request.getTags());

        try {
            return toResponse(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateFilmmakerProfileEmailException(
                    "Email already exists");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse findAll(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending());

        Page<FilmmakerProfile> profilePage = repository.findAll(pageable);

        return toPageResponse(profilePage);
    }

    @Override
    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Override
    @Transactional
    public FilmmakerProfileResponse replace(
            Long id, FilmmakerProfileReplaceRequest request) {

        FilmmakerProfile profile = getProfile(id);

        validateName(request.getName());
        validateEmail(request.getEmail());

        String email = request.getEmail().trim();

        checkDuplicateEmail(email, id);

        if (request.getTags() == null) {
            throw new InvalidRequestException(
                    "Tags cannot be null for PUT");
        }

        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(request.getBio().trim());
        profile.setTags(request.getTags());

        try {
            return toResponse(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateFilmmakerProfileEmailException(
                    "Email already exists");
        }
    }

    @Override
    @Transactional
    public FilmmakerProfileResponse patch(
            Long id, FilmmakerProfilePatchRequest request) {

        FilmmakerProfile profile = getProfile(id);

        // Reject explicit null values for required fields.
        if (request.isNameProvided() && request.getName() == null) {
            throw new InvalidRequestException("Name cannot be null");
        }

        if (request.isEmailProvided() && request.getEmail() == null) {
            throw new InvalidRequestException("Email cannot be null");
        }

        if (request.isBioProvided() && request.getBio() == null) {
            throw new InvalidRequestException("Bio cannot be null");
        }

        if (request.isTagsProvided() && request.getTags() == null) {
            throw new InvalidRequestException("Tags cannot be null");
        }

        if (request.isNameProvided()) {
            validateName(request.getName());
            profile.setName(request.getName());
        }

        if (request.isEmailProvided()) {
            validateEmail(request.getEmail());

            String email = request.getEmail();
            checkDuplicateEmail(email, id);

            profile.setEmail(email);
        }

        if (request.isBioProvided()) {
            if (request.getBio().length() < 5
                    || request.getBio().length() > 1000) {
                throw new InvalidRequestException(
                        "Bio must contain between 5 and 1000 characters");
            }

            profile.setBio(request.getBio());
        }

        if (request.isTagsProvided()) {
            profile.setTags(request.getTags());
        }

        try {
            return toResponse(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateFilmmakerProfileEmailException(
                    "Email already exists");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse searchByTag(
            String tag, int page, int size) {

        if (tag == null || tag.isBlank()) {
            throw new InvalidRequestException("Tag cannot be empty");
        }

        String cleanedTag = tag.trim();

        if (cleanedTag.length() > 40) {
            throw new InvalidRequestException(
                    "Tag cannot exceed 40 characters");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending());

        Page<FilmmakerProfile> profilePage = repository.findDistinctByTag(cleanedTag, pageable);

        return toPageResponse(profilePage);
    }

    private FilmmakerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(
                        "Filmmaker profile not found with ID: " + id));
    }

    private void checkDuplicateEmail(String email, Long currentId) {

        repository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateFilmmakerProfileEmailException(
                            "Email already exists");
                });
    }

    private void validateName(String name) {
        if (name == null || name.trim().length() < 2
                || name.trim().length() > 100) {
            throw new InvalidRequestException(
                    "Name must contain between 2 and 100 characters");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()
                || email.trim().length() > 254
                || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new InvalidRequestException(
                    "Valid email is required");
        }
    }

    private FilmmakerProfilePageResponse toPageResponse(
            Page<FilmmakerProfile> profilePage) {

        boolean empty = profilePage.getTotalElements() == 0;

        return new FilmmakerProfilePageResponse(
                profilePage.getContent()
                        .stream()
                        .map(this::toResponse)
                        .toList(),
                profilePage.getNumber(),
                profilePage.getSize(),
                profilePage.getTotalElements(),
                profilePage.getTotalPages(),
                empty || profilePage.isFirst(),
                empty || profilePage.isLast());
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                profile.getTags());
    }
}
