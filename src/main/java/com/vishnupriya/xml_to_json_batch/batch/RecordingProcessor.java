package com.vishnupriya.xml_to_json_batch.batch;

import com.vishnupriya.xml_to_json_batch.model.ArtistResponse;
import com.vishnupriya.xml_to_json_batch.model.Recording;
import com.vishnupriya.xml_to_json_batch.model.RecordingResponse;
import org.springframework.batch.item.ItemProcessor;

import java.util.List;
import java.util.stream.Collectors;

// Transformation: Recording (XML) → RecordingResponse (JSON) with UPPERCASE values
public class RecordingProcessor implements ItemProcessor<Recording, RecordingResponse> {

    @Override
    public RecordingResponse process(Recording item) {

        // Convert Title to UPPERCASE
        String upperTitle = item.getRecordingTitleCollectingSociety() != null
                ? item.getRecordingTitleCollectingSociety().toUpperCase()
                : null;

        // Convert each Artist name to UPPERCASE
        List<ArtistResponse> artists = item.getMainArtistNames() == null ? List.of() :
                item.getMainArtistNames().stream()
                        .map(name -> new ArtistResponse(name != null ? name.toUpperCase() : null))
                        .collect(Collectors.toList());

        return new RecordingResponse(upperTitle, artists);
    }
}
