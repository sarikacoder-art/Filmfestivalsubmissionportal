package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;

public interface FilmEntryService {

    FilmEntryResponse create(FilmEntryCreateRequest request);

    FilmEntryPageResponse findAll(int page, int size);

    FilmEntryResponse findById(Long id);

    FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request);

    FilmEntryResponse patch(Long id, FilmEntryPatchRequest request);

    FilmEntryPageResponse searchByTag(String tag, int page, int size);

    FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size);
}