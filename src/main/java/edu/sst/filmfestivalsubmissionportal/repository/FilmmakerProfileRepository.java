package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FilmmakerProfileRepository
        extends JpaRepository<FilmmakerProfile, Long> {

    Optional<FilmmakerProfile> findByEmailIgnoreCase(String email);

    @Query(
        value = "SELECT DISTINCT p FROM FilmmakerProfile p JOIN p.tags tag " +
                "WHERE LOWER(tag) = LOWER(:tag)",
        countQuery = "SELECT COUNT(DISTINCT p.id) FROM FilmmakerProfile p JOIN p.tags tag " +
                     "WHERE LOWER(tag) = LOWER(:tag)"
    )
    Page<FilmmakerProfile> findDistinctByTag(
            @Param("tag") String tag,
            Pageable pageable
    );
}