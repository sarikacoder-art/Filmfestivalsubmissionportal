package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "film_entries")
public class FilmEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 3000)
    private String synopsis;

    @ElementCollection
    @CollectionTable(
        name = "film_entry_tags",
        joinColumns = @JoinColumn(name = "film_entry_id")
    )
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private FilmmakerProfile owner;

    public FilmEntry() {
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public FilmmakerProfile getOwner() {
        return owner;
    }

    public void setOwner(FilmmakerProfile owner) {
        this.owner = owner;
    }
}