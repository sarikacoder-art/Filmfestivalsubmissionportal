package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "filmmaker_profiles",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
    }
)
public class FilmmakerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 2000)
    private String bio;

    @ElementCollection
    @CollectionTable(
        name = "filmmaker_genre_tags",
        joinColumns = @JoinColumn(name = "filmmaker_id")
    )
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    private List<FilmEntry> filmEntries = new ArrayList<>();

    public FilmmakerProfile() {
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<FilmEntry> getFilmEntries() {
        return filmEntries;
    }

    public void setFilmEntries(List<FilmEntry> filmEntries) {
        this.filmEntries = filmEntries;
    }
}