package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.stream.Collectors;

public class FilmEntryPatchRequest {

    private boolean titleProvided;
    private boolean synopsisProvided;
    private boolean tagsProvided;

    @Size(min = 2, max = 100,
          message = "Title must contain 2 to 100 characters")
    private String title;

    @Size(min = 5, max = 1000,
          message = "Synopsis must contain 5 to 1000 characters")
    private String synopsis;

    @Size(max = 10,
          message = "You can provide at most 10 tags")
    private List<
            @NotBlank(message = "Tags cannot be blank")
            @Size(min = 1, max = 40,
                  message = "Each tag must contain 1 to 40 characters")
            String> tags;

    public FilmEntryPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.titleProvided = true;
        this.title = title == null ? null : title.trim();
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsisProvided = true;
        this.synopsis = synopsis == null ? null : synopsis.trim();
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

    public boolean isTitleProvided() {
        return titleProvided;
    }

    public boolean isSynopsisProvided() {
        return synopsisProvided;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }
}