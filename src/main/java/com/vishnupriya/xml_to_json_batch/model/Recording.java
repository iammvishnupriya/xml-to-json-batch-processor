package com.vishnupriya.xml_to_json_batch.model;

import java.util.List;

// Request object — mapped from XML RECORDING element
public class Recording {

    private String recordingTitleCollectingSociety;   // from RECORDING-TITLE-COLLECTING-SOCIETY
    private List<String> mainArtistNames;             // from MAIN-ARTIST-NAME-COLLECTING-SOCIETY

    public Recording() {}

    public Recording(String recordingTitleCollectingSociety, List<String> mainArtistNames) {
        this.recordingTitleCollectingSociety = recordingTitleCollectingSociety;
        this.mainArtistNames = mainArtistNames;
    }

    public String getRecordingTitleCollectingSociety() { return recordingTitleCollectingSociety; }
    public void setRecordingTitleCollectingSociety(String v) { this.recordingTitleCollectingSociety = v; }

    public List<String> getMainArtistNames() { return mainArtistNames; }
    public void setMainArtistNames(List<String> mainArtistNames) { this.mainArtistNames = mainArtistNames; }
}
