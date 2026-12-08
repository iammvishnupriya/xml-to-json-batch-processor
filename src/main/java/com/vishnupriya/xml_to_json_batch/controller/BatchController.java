package com.vishnupriya.xml_to_json_batch.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
@Tag(name = "Batch Job", description = "Trigger the XML to JSON batch conversion job")
public class BatchController {

    private final JobLauncher jobLauncher;
    private final Job xmlToJsonJob;

    @Value("${batch.input.file}")
    private String defaultInput;

    @Value("${batch.output.file}")
    private String defaultOutput;

    public BatchController(JobLauncher jobLauncher, Job xmlToJsonJob) {
        this.jobLauncher = jobLauncher;
        this.xmlToJsonJob = xmlToJsonJob;
    }

    @GetMapping("/result")
    @Operation(
        summary = "Get converted JSON output",
        description = "Runs the batch job and returns the actual converted JSON content from the output file."
    )
    public ResponseEntity<JsonNode> getResult(
            @Parameter(description = "Input XML file path", example = "input/recordings.xml")
            @RequestParam(required = false) String inputFile,
            @Parameter(description = "Output JSON file path", example = "output/recordings-output.json")
            @RequestParam(required = false) String outputFile) {

        String resolvedInput  = inputFile  != null ? inputFile  : defaultInput;
        String resolvedOutput = outputFile != null ? outputFile : defaultOutput;

        try {
            JobParameters params = new JobParametersBuilder()
                    .addString("inputFile",  resolvedInput)
                    .addString("outputFile", resolvedOutput)
                    .addString("runAt", LocalDateTime.now().toString())
                    .toJobParameters();

            jobLauncher.run(xmlToJsonJob, params);

            JsonNode json = new ObjectMapper().readTree(new File(resolvedOutput));
            return ResponseEntity.ok(json);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/run")
    @Operation(
        summary = "Run XML to JSON batch job",
        description = "Pass inputFile and outputFile as query params, or leave blank to use defaults from application.properties."
    )
    public ResponseEntity<Map<String, Object>> runJob(
            @Parameter(description = "Input XML file path", example = "input/recordings.xml")
            @RequestParam(required = false) String inputFile,
            @Parameter(description = "Output JSON file path", example = "output/recordings-output.json")
            @RequestParam(required = false) String outputFile) {

        String resolvedInput  = inputFile  != null ? inputFile  : defaultInput;
        String resolvedOutput = outputFile != null ? outputFile : defaultOutput;

        try {
            JobParameters params = new JobParametersBuilder()
                    .addString("inputFile",  resolvedInput)
                    .addString("outputFile", resolvedOutput)
                    .addString("runAt", LocalDateTime.now().toString()) // ensures unique run
                    .toJobParameters();

            JobExecution execution = jobLauncher.run(xmlToJsonJob, params);

            return ResponseEntity.ok(Map.of(
                    "jobId",      execution.getJobId(),
                    "status",     execution.getStatus().toString(),
                    "inputFile",  resolvedInput,
                    "outputFile", resolvedOutput
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "error",      e.getMessage(),
                    "inputFile",  resolvedInput,
                    "outputFile", resolvedOutput
            ));
        }
    }
}
