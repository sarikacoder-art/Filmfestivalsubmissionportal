package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public class FilmEntryReplaceRequest {

    private String title;
    private String synopsis;
    private List<String> tags;

    public FilmEntryReplaceRequest() {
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
}