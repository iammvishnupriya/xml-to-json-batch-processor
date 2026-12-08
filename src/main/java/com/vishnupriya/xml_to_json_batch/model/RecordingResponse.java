package com.vishnupriya.xml_to_json_batch.model;

import java.util.List;

// Response object — written as JSON
public class RecordingResponse {

    private String title;
    private List<ArtistResponse> mainArtists;

    public RecordingResponse() {}

    public RecordingResponse(String title, List<ArtistResponse> mainArtists) {
        this.title = title;
        this.mainArtists = mainArtists;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<ArtistResponse> getMainArtists() { return mainArtists; }
    public void setMainArtists(List<ArtistResponse> mainArtists) { this.mainArtists = mainArtists; }
}
