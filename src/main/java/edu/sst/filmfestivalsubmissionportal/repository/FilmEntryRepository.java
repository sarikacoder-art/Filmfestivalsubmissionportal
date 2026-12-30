package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FilmEntryRepository
        extends JpaRepository<FilmEntry, Long> {

    @Query(
        value = "SELECT DISTINCT f FROM FilmEntry f JOIN f.tags tag " +
                "WHERE LOWER(tag) = LOWER(:tag)",
        countQuery = "SELECT COUNT(DISTINCT f.id) FROM FilmEntry f JOIN f.tags tag " +
                     "WHERE LOWER(tag) = LOWER(:tag)"
    )
    Page<FilmEntry> findDistinctByTag(
            @Param("tag") String tag,
            Pageable pageable
    );

    Page<FilmEntry> findByOwner_Id(Long ownerId, Pageable pageable);
}