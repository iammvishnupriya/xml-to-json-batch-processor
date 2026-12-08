package com.vishnupriya.xml_to_json_batch.config;

import com.vishnupriya.xml_to_json_batch.batch.JsonRecordingWriter;
import com.vishnupriya.xml_to_json_batch.batch.RecordingProcessor;
import com.vishnupriya.xml_to_json_batch.batch.XmlRecordingReader;
import com.vishnupriya.xml_to_json_batch.model.Recording;
import com.vishnupriya.xml_to_json_batch.model.RecordingResponse;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchJobConfig {

    @Value("${batch.chunk-size:10}")
    private int chunkSize;

    @Value("${batch.input.file}")
    private String defaultInput;

    @Value("${batch.output.file}")
    private String defaultOutput;

    @Bean
    public Job xmlToJsonJob(JobRepository jobRepository, Step xmlToJsonStep) {
        return new JobBuilder("xmlToJsonJob", jobRepository)
                .start(xmlToJsonStep)
                .build();
    }

    @Bean
    public Step xmlToJsonStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               MappingConfig mappingConfig) {
        return new StepBuilder("xmlToJsonStep", jobRepository)
                .<Recording, RecordingResponse>chunk(chunkSize, transactionManager)
                .reader(new XmlReaderDelegate(mappingConfig, defaultInput))
                .processor(new RecordingProcessor())
                .writer(new JsonWriterDelegate(mappingConfig, defaultOutput))
                .build();
    }

    // ── Reader: ItemReader + ItemStream for open/close lifecycle ─────────────

    public static class XmlReaderDelegate implements ItemReader<Recording>, ItemStream {

        private final MappingConfig mappingConfig;
        private final String defaultInput;
        private XmlRecordingReader delegate;

        public XmlReaderDelegate(MappingConfig mappingConfig, String defaultInput) {
            this.mappingConfig = mappingConfig;
            this.defaultInput = defaultInput;
        }

        @Override
        public void open(ExecutionContext ctx) {
            String inputFile = resolveParam("inputFile", defaultInput);
            try {
                delegate = new XmlRecordingReader(inputFile, mappingConfig);
            } catch (Exception e) {
                throw new RuntimeException("Cannot open input file: " + inputFile, e);
            }
        }

        @Override
        public Recording read() throws Exception {
            return delegate.read();
        }

        @Override
        public void close() {
            try { if (delegate != null) delegate.close(); }
            catch (Exception e) { throw new RuntimeException(e); }
        }
    }

    // ── Writer: ItemWriter + ItemStream for open/close lifecycle ─────────────

    public static class JsonWriterDelegate implements ItemWriter<RecordingResponse>, ItemStream {

        private final MappingConfig mappingConfig;
        private final String defaultOutput;
        private JsonRecordingWriter delegate;

        public JsonWriterDelegate(MappingConfig mappingConfig, String defaultOutput) {
            this.mappingConfig = mappingConfig;
            this.defaultOutput = defaultOutput;
        }

        @Override
        public void open(ExecutionContext ctx) {
            String outputFile = resolveParam("outputFile", defaultOutput);
            try {
                delegate = new JsonRecordingWriter(outputFile, mappingConfig);
            } catch (Exception e) {
                throw new RuntimeException("Cannot open output file: " + outputFile, e);
            }
        }

        @Override
        public void write(Chunk<? extends RecordingResponse> chunk) throws Exception {
            delegate.write(chunk);
        }

        @Override
        public void close() {
            try { if (delegate != null) delegate.close(); }
            catch (Exception e) { throw new RuntimeException(e); }
        }
    }

    // ── Resolve inputFile/outputFile from JobParameters, fallback to default ─

    private static String resolveParam(String key, String defaultValue) {
        try {
            var ctx = StepSynchronizationManager.getContext();
            if (ctx != null) {
                String value = ctx.getStepExecution().getJobParameters().getString(key);
                if (value != null && !value.isBlank()) return value;
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }
}
