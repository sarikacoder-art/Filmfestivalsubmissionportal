package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;

import java.util.List;

public interface FilmmakerProfileService {

    FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request);

    List<FilmmakerProfileResponse> findAll();

    FilmmakerProfileResponse findById(Long id);

    FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request);

    FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request);

    List<FilmmakerProfileResponse> searchByTag(String tag);
}