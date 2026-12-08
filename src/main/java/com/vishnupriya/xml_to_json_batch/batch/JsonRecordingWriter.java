package com.vishnupriya.xml_to_json_batch.batch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishnupriya.xml_to_json_batch.config.MappingConfig;
import com.vishnupriya.xml_to_json_batch.model.ArtistResponse;
import com.vishnupriya.xml_to_json_batch.model.RecordingResponse;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import java.io.*;
import java.nio.file.*;

// Streams RecordingResponse objects directly to JSON file — nothing held in memory
public class JsonRecordingWriter implements ItemWriter<RecordingResponse>, AutoCloseable {

    private final MappingConfig mappingConfig;
    private final JsonGenerator generator;

    public JsonRecordingWriter(String outputPath, MappingConfig mappingConfig) throws IOException {
        this.mappingConfig = mappingConfig;
        Path parent = Paths.get(outputPath).getParent();
        if (parent != null) Files.createDirectories(parent);

        generator = new ObjectMapper().getFactory()
                .createGenerator(new FileWriter(outputPath))
                .useDefaultPrettyPrinter();

        // Open root: { "Recordings": [
        generator.writeStartObject();
        generator.writeArrayFieldStart("Recordings");
    }

    @Override
    public void write(Chunk<? extends RecordingResponse> chunk) throws Exception {
        for (RecordingResponse recording : chunk) {

            generator.writeStartObject();
            // "Title": "ZOVI ME NA PICE 2019"
            generator.writeStringField(mappingConfig.getTitleJson(), recording.getTitle());

            // "MainArtists": [ { "Artist": "JANA" } ]
            generator.writeArrayFieldStart("MainArtists");
            if (recording.getMainArtists() != null) {
                for (ArtistResponse artist : recording.getMainArtists()) {
                    generator.writeStartObject();
                    generator.writeStringField(mappingConfig.getArtistJson(), artist.getArtist());
                    generator.writeEndObject();
                }
            }
            generator.writeEndArray();
            generator.writeEndObject();

            generator.flush(); // flush each chunk to disk immediately
        }
    }

    @Override
    public void close() throws IOException {
        generator.writeEndArray();   // close Recordings array ]
        generator.writeEndObject();  // close root object }
        generator.close();
    }
}
