
package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;

import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FilmEntryServiceImpl implements FilmEntryService {

    private final FilmEntryRepository filmRepository;
    private final FilmmakerProfileRepository profileRepository;

    public FilmEntryServiceImpl(
            FilmEntryRepository filmRepository,
            FilmmakerProfileRepository profileRepository) {
        this.filmRepository = filmRepository;
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {

        validateTitle(request.getTitle());

        if (request.getOwnerId() == null) {
            throw new InvalidRequestException("Owner ID is required");
        }

        FilmmakerProfile owner = getProfile(request.getOwnerId());

        FilmEntry film = new FilmEntry();
        film.setTitle(request.getTitle().trim());
        film.setSynopsis(request.getSynopsis().trim());
        film.setTags(request.getTags());
        film.setOwner(owner);

        return toResponse(filmRepository.save(film));
    }

    @Override
    @Transactional(readOnly = true)
    public FilmEntryPageResponse findAll(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending());

        Page<FilmEntry> filmPage = filmRepository.findAll(pageable);

        return toPageResponse(filmPage);
    }

    @Override
    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        return toResponse(getFilm(id));
    }

    @Override
    @Transactional
    public FilmEntryResponse replace(
            Long id, FilmEntryReplaceRequest request) {

        FilmEntry film = getFilm(id);

        validateTitle(request.getTitle());

        if (request.getOwnerId() == null) {
            throw new InvalidRequestException("Owner ID is required");
        }

        if (request.getTags() == null) {
            throw new InvalidRequestException(
                    "Tags cannot be null for PUT");
        }

        FilmmakerProfile owner = getProfile(request.getOwnerId());

        film.setTitle(request.getTitle().trim());
        film.setSynopsis(request.getSynopsis().trim());
        film.setTags(request.getTags());
        film.setOwner(owner);

        return toResponse(filmRepository.save(film));
    }

    @Override
    @Transactional
    public FilmEntryResponse patch(
            Long id, FilmEntryPatchRequest request) {

        FilmEntry film = getFilm(id);

        // Reject explicitly supplied null values.
        if (request.isTitleProvided() && request.getTitle() == null) {
            throw new InvalidRequestException("Title cannot be null");
        }

        if (request.isSynopsisProvided() && request.getSynopsis() == null) {
            throw new InvalidRequestException("Synopsis cannot be null");
        }

        if (request.isTagsProvided() && request.getTags() == null) {
            throw new InvalidRequestException("Tags cannot be null");
        }

        // Validate all supplied fields before modifying the entity.
        if (request.isTitleProvided()) {
            validateTitle(request.getTitle());
        }

        if (request.isSynopsisProvided()) {
            if (request.getSynopsis().length() < 5
                    || request.getSynopsis().length() > 1000) {
                throw new InvalidRequestException(
                        "Synopsis must contain between 5 and 1000 characters");
            }
        }

        // Apply updates.
        if (request.isTitleProvided()) {
            film.setTitle(request.getTitle());
        }

        if (request.isSynopsisProvided()) {
            film.setSynopsis(request.getSynopsis());
        }

        if (request.isTagsProvided()) {
            film.setTags(request.getTags());
        }

        return toResponse(filmRepository.save(film));
    }

    @Override
    @Transactional(readOnly = true)
    public FilmEntryPageResponse searchByTag(
            String tag, int page, int size) {

        String cleanedTag = validateTag(tag);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending());

        Page<FilmEntry> filmPage = filmRepository.findDistinctByTag(cleanedTag, pageable);

        return toPageResponse(filmPage);
    }

    @Override
    @Transactional(readOnly = true)
    public FilmEntryPageResponse findByOwnerId(
            Long ownerId, int page, int size) {

        getProfile(ownerId);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending());

        Page<FilmEntry> filmPage = filmRepository.findByOwner_Id(ownerId, pageable);

        return toPageResponse(filmPage);
    }

    private String validateTag(String tag) {

        if (tag == null || tag.isBlank()) {
            throw new InvalidRequestException("Tag cannot be empty");
        }

        String cleanedTag = tag.trim();

        if (cleanedTag.length() > 40) {
            throw new InvalidRequestException(
                    "Tag cannot exceed 40 characters");
        }

        return cleanedTag;
    }

    private FilmEntryPageResponse toPageResponse(Page<FilmEntry> filmPage) {

        boolean empty = filmPage.getTotalElements() == 0;

        return new FilmEntryPageResponse(
                filmPage.getContent()
                        .stream()
                        .map(this::toResponse)
                        .toList(),
                filmPage.getNumber(),
                filmPage.getSize(),
                filmPage.getTotalElements(),
                filmPage.getTotalPages(),
                empty || filmPage.isFirst(),
                empty || filmPage.isLast());
    }

    private FilmEntry getFilm(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new FilmEntryNotFoundException(
                        "Film entry not found with ID: " + id));
    }

    private FilmmakerProfile getProfile(Long id) {

        if (id == null) {
            throw new InvalidRequestException("Owner ID is required");
        }

        if (id <= 0) {
            throw new InvalidRequestException(
                    "Owner ID must be positive");
        }

        return profileRepository.findById(id)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(
                        "Filmmaker profile not found with ID: " + id));
    }

    private void validateTitle(String title) {

        if (title == null || title.trim().length() < 2
                || title.trim().length() > 100) {
            throw new InvalidRequestException(
                    "Film title must contain between 2 and 100 characters");
        }
    }

    private FilmEntryResponse toResponse(FilmEntry film) {
        return new FilmEntryResponse(
                film.getId(),
                film.getTitle(),
                film.getSynopsis(),
                film.getTags(),
                film.getOwner().getId());
    }
}
