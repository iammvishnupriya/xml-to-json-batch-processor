package com.vishnupriya.xml_to_json_batch.model;

// Nested response object inside MainArtists array
public class ArtistResponse {

    private String artist;

    public ArtistResponse() {}

    public ArtistResponse(String artist) {
        this.artist = artist;
    }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }
}
