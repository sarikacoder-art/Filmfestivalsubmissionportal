package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.*;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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
    public FilmEntryResponse create(FilmEntryCreateRequest request) {

        validateTitle(request.getTitle());

        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Owner ID is required"
            );
        }

        FilmmakerProfile owner = getProfile(request.getOwnerId());

        FilmEntry film = new FilmEntry();
        film.setTitle(request.getTitle().trim());
        film.setSynopsis(request.getSynopsis());
        film.setTags(request.getTags() == null
                ? List.of()
                : request.getTags());
        film.setOwner(owner);

        return toResponse(filmRepository.save(film));
    }

    @Override
    public List<FilmEntryResponse> findAll() {
        return filmRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public FilmEntryResponse findById(Long id) {
        return toResponse(getFilm(id));
    }

    @Override
    public FilmEntryResponse replace(
            Long id, FilmEntryReplaceRequest request) {

        FilmEntry film = getFilm(id);

        validateTitle(request.getTitle());

        if (request.getTags() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Tags cannot be null for PUT"
            );
        }

        film.setTitle(request.getTitle().trim());
        film.setSynopsis(request.getSynopsis());
        film.setTags(request.getTags());

        return toResponse(filmRepository.save(film));
    }

    @Override
    public FilmEntryResponse patch(
            Long id, FilmEntryPatchRequest request) {

        FilmEntry film = getFilm(id);

        if (request.getTitle() != null) {
            validateTitle(request.getTitle());
            film.setTitle(request.getTitle().trim());
        }

        if (request.getSynopsis() != null) {
            film.setSynopsis(request.getSynopsis());
        }

        if (request.getTags() != null) {
            film.setTags(request.getTags());
        }

        return toResponse(filmRepository.save(film));
    }

    @Override
    public List<FilmEntryResponse> searchByTag(String tag) {

        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Tag cannot be empty"
            );
        }

        return filmRepository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {

        // First verify that the filmmaker profile exists.
        getProfile(ownerId);

        return filmRepository.findByOwner_Id(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmEntry getFilm(Long id) {
        return filmRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Film entry not found"
                ));
    }

    private FilmmakerProfile getProfile(Long id) {

        if (id == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Owner ID is required"
            );
        }

        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Filmmaker profile not found"
                ));
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Film title is required"
            );
        }
    }

    private FilmEntryResponse toResponse(FilmEntry film) {
        return new FilmEntryResponse(
            film.getId(),
            film.getTitle(),
            film.getSynopsis(),
            film.getTags(),
            film.getOwner().getId()
        );
    }
}