package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;

import java.util.List;

public interface FilmEntryService {

    FilmEntryResponse create(FilmEntryCreateRequest request);

    List<FilmEntryResponse> findAll();

    FilmEntryResponse findById(Long id);

    FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request);

    FilmEntryResponse patch(Long id, FilmEntryPatchRequest request);

    List<FilmEntryResponse> searchByTag(String tag);

    List<FilmEntryResponse> findByOwnerId(Long ownerId);
}