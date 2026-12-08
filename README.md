# XML to JSON Batch Processor

A Spring Batch application that reads large XML files, converts RECORDING elements to JSON with configurable field mapping, and transforms text values to uppercase — without loading the entire file into memory.

## Tech Stack

- Java 17
- Spring Boot 3.3
- Spring Batch
- StAX (Streaming API for XML)
- Jackson (JSON)
- H2 (in-memory DB for batch metadata)
- SpringDoc OpenAPI (Swagger UI)

## Features

- Streams large XML files one record at a time (StAX)
- Processes records in chunks (Spring Batch)
- Converts Title and Artist values to uppercase
- Configurable XML → JSON field mapping via `application.properties`
- Parameterized input and output file paths
- Swagger UI for easy testing

## Project Structure

```
src/main/java/com/vishnupriya/xml_to_json_batch/
├── model/
│   ├── Recording.java           # Request object (mapped from XML)
│   ├── RecordingResponse.java   # Response object (written to JSON)
│   └── ArtistResponse.java      # Nested artist object
├── batch/
│   ├── XmlRecordingReader.java  # StAX streaming XML reader
│   ├── RecordingProcessor.java  # Uppercase + field mapping
│   └── JsonRecordingWriter.java # Streaming JSON writer
├── config/
│   ├── MappingConfig.java       # Configurable field mapping
│   ├── BatchJobConfig.java      # Spring Batch job wiring
│   └── OpenApiConfig.java       # Swagger configuration
└── controller/
    └── BatchController.java     # REST endpoints
```

## XML to JSON Mapping

| XML Element | JSON Field |
|---|---|
| `RECORDING-TITLE-COLLECTING-SOCIETY` | `Title` |
| `MAIN-ARTIST-NAME-COLLECTING-SOCIETY` | `Artist` |

Mapping is configurable in `application.properties`:
```properties
batch.mapping.title-xml=RECORDING-TITLE-COLLECTING-SOCIETY
batch.mapping.title-json=Title
batch.mapping.artist-xml=MAIN-ARTIST-NAME-COLLECTING-SOCIETY
batch.mapping.artist-json=Artist
```

## Input / Output Example

**Input** `input/recordings.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<SDEG-PLAYED-RECORDINGS>
    <RECORDINGS>
        <RECORDING>
            <RECORDING-TITLE-COLLECTING-SOCIETY>Zovi me na pice 2019</RECORDING-TITLE-COLLECTING-SOCIETY>
            <MAIN-ARTISTS>
                <MAIN-ARTIST>
                    <MAIN-ARTIST-NAME-COLLECTING-SOCIETY>Jana</MAIN-ARTIST-NAME-COLLECTING-SOCIETY>
                </MAIN-ARTIST>
            </MAIN-ARTISTS>
        </RECORDING>
    </RECORDINGS>
</SDEG-PLAYED-RECORDINGS>
```

**Output** `output/recordings-output.json`:
```json
{
  "Recordings": [
    {
      "Title": "ZOVI ME NA PICE 2019",
      "MainArtists": [
        { "Artist": "JANA" }
      ]
    }
  ]
}
```

## How to Run

### Option 1 — Command Line
```bash
mvn clean package -DskipTests
java -jar target/xml-to-json-batch-0.0.1-SNAPSHOT.jar inputFile=input/recordings.xml outputFile=output/recordings-output.json
```

### Option 2 — Swagger UI
1. Run the application:
```bash
mvn spring-boot:run
```
2. Open Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

3. Call `POST /api/batch/run`:
```
POST http://localhost:8080/api/batch/run?inputFile=input/recordings.xml&outputFile=output/recordings-output.json
```

Response:
```json
{
  "jobId": 1,
  "status": "COMPLETED",
  "inputFile": "input/recordings.xml",
  "outputFile": "output/recordings-output.json"
}
```

4. Call `GET /api/batch/result` to see the converted JSON:
```
GET http://localhost:8080/api/batch/result?inputFile=input/recordings.xml&outputFile=output/recordings-output.json
```

Response:
```json
{
  "Recordings": [
    {
      "Title": "ZOVI ME NA PICE 2019",
      "MainArtists": [{ "Artist": "JANA" }]
    },
    {
      "Title": "PRAVI 2017",
      "MainArtists": [{ "Artist": "JANA" }]
    }
  ]
}
```

## Constraints Addressed

| Constraint | Solution |
|---|---|
| Read big files without loading into memory | StAX streaming — reads one `<RECORDING>` at a time |
| Use Spring Batch | Full Job → Step → Reader → Processor → Writer |
| Parameterized input/output filenames | Passed as `inputFile` and `outputFile` params |
| Configurable XML → JSON mapping | `MappingConfig.java` reads from `application.properties` |
