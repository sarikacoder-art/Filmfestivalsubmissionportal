package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;

public interface FilmmakerProfileService {

    FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request);

    FilmmakerProfilePageResponse findAll(int page, int size);

    FilmmakerProfileResponse findById(Long id);

    FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request);

    FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request);

    FilmmakerProfilePageResponse searchByTag(String tag, int page, int size);
}