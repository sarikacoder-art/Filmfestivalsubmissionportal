package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.stream.Collectors;

public class FilmmakerProfilePatchRequest {

    private boolean nameProvided;
    private boolean emailProvided;
    private boolean bioProvided;
    private boolean tagsProvided;

    @Size(min = 2, max = 100,
          message = "Name must contain 2 to 100 characters")
    private String name;

    @Email(message = "Enter a valid email address")
    @Size(max = 254,
          message = "Email cannot exceed 254 characters")
    private String email;

    @Size(min = 5, max = 1000,
          message = "Bio must contain 5 to 1000 characters")
    private String bio;

    @Size(max = 10,
          message = "You can provide at most 10 tags")
    private List<
            @NotBlank(message = "Tags cannot be blank")
            @Size(min = 1, max = 40,
                  message = "Each tag must contain 1 to 40 characters")
            String> tags;

    public FilmmakerProfilePatchRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.nameProvided = true;
        this.name = name == null ? null : name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.emailProvided = true;
        this.email = email == null ? null : email.trim();
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bioProvided = true;
        this.bio = bio == null ? null : bio.trim();
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tagsProvided = true;

        this.tags = tags == null ? null :
                tags.stream()
                    .map(tag -> tag == null ? null : tag.trim())
                    .collect(Collectors.toList());
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }
}