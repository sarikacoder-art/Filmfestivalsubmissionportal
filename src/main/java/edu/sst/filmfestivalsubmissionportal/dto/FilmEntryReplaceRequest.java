package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.stream.Collectors;

public class FilmEntryReplaceRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 100, message = "Title must contain 2 to 100 characters")
    private String title;

    @NotBlank(message = "Synopsis is required")
    @Size(min = 5, max = 1000, message = "Synopsis must contain 5 to 1000 characters")
    private String synopsis;

    @NotNull(message = "Tags are required")
    @Size(max = 10, message = "You can provide at most 10 tags")
    private List<
            @NotBlank(message = "Tag cannot be blank")
            @Size(min = 1, max = 40, message = "Each tag must contain 1 to 40 characters")
            String> tags;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be a positive number")
    private Long ownerId;

    public FilmEntryReplaceRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? null : title.trim();
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis == null ? null : synopsis.trim();
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags == null ? null :
                tags.stream()
                        .map(tag -> tag == null ? null : tag.trim())
                        .collect(Collectors.toList());
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}